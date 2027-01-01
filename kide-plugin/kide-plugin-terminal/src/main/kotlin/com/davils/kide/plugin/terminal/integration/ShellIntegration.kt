/*
 * Copyright 2026 Davils
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.davils.kide.plugin.terminal.integration

import com.davils.kiro.platform.terminal.process.ProcessCommand
import com.davils.kiro.platform.terminal.process.shell.ShellKind

private const val USUAL_DATA: String = "/usr/local/share:/usr/share"

private const val USUAL_PROMPT: String = "\$P\$G"

private const val MARK: String = "\$e]"

private const val END: String = "\$e\\"

internal class ShellIntegration(private val scripts: suspend () -> String?) {
    suspend fun into(command: ProcessCommand): ProcessCommand {
        val change = CHANGES[ShellKind.of(command.program)]
        val folder = change?.run { scripts() } ?: return command
        return change(command, folder)
    }

    private companion object {
        val CHANGES: Map<ShellKind, (ProcessCommand, String) -> ProcessCommand> = mapOf(
            ShellKind.Zsh to ::zsh,
            ShellKind.Bash to ::bash,
            ShellKind.Fish to ::fish,
            ShellKind.PowerShell to ::powerShell,
            ShellKind.Elvish to ::elvish,
            ShellKind.Cmd to { command, _ -> cmd(command) },
        )

        fun zsh(command: ProcessCommand, folder: String): ProcessCommand {
            val own = command.environment["ZDOTDIR"]?.let { place -> mapOf("KIDE_ZDOTDIR" to place) }.orEmpty()
            return command.changed(added = own + ("ZDOTDIR" to "$folder/zsh"))
        }

        fun bash(command: ProcessCommand, folder: String): ProcessCommand = command.changed(
            arguments = listOf("--rcfile", "$folder/bash/kide.bash"),
            added = mapOf("KIDE_LOGIN" to "1").filterKeys { command.isLogin },
            isLogin = false,
        )

        fun fish(command: ProcessCommand, folder: String): ProcessCommand {
            val own = command.environment["XDG_DATA_DIRS"].orEmpty()
            val places = own.ifEmpty { USUAL_DATA }
            return command.changed(added = mapOf("KIDE_DATA_DIRS" to own, "XDG_DATA_DIRS" to "$folder:$places"))
        }

        fun powerShell(command: ProcessCommand, folder: String): ProcessCommand {
            val script = "$folder/powershell/kide.ps1".replace(oldValue = "'", newValue = "''")
            return command.changed(arguments = listOf("-NoExit", "-Command", "try { . '$script' } catch { }"))
        }

        fun elvish(command: ProcessCommand, folder: String): ProcessCommand =
            command.changed(arguments = listOf("-rc", "$folder/elvish/kide.elv"))

        fun cmd(command: ProcessCommand): ProcessCommand {
            val own = command.environment["PROMPT"] ?: USUAL_PROMPT
            val prompt = "${MARK}9;9;\$P$END${MARK}133;A$END$own${MARK}133;B$END"
            return command.changed(added = mapOf("PROMPT" to prompt))
        }

        fun ProcessCommand.changed(
            arguments: List<String> = emptyList(),
            added: Map<String, String> = emptyMap(),
            isLogin: Boolean = this.isLogin,
        ): ProcessCommand = ProcessCommand(
            program = program,
            arguments = this.arguments + arguments,
            folder = folder,
            environment = environment + added,
            isLogin = isLogin,
        )
    }
}
