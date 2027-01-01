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

package com.davils.kide.plugin.terminal.profile

import com.davils.kide.plugin.terminal.integration.ShellIntegration
import com.davils.kide.plugin.terminal.look.LookChoice
import com.davils.kide.plugin.terminal.settings.TerminalOptions
import com.davils.kide.sdk.core.terminal.TerminalAddition
import com.davils.kide.sdk.core.terminal.TerminalAdditions
import com.davils.kiro.platform.terminal.process.ProcessCommand
import com.davils.kiro.platform.terminal.process.host.HostFacts
import com.davils.kiro.platform.terminal.process.host.HostFiles
import com.davils.kiro.platform.terminal.process.host.TerminalSystem
import com.davils.kiro.platform.terminal.process.shell.Shell
import com.davils.kiro.platform.terminal.process.shell.ShellEnvironment
import com.davils.kiro.platform.terminal.process.shell.ShellKind
import com.davils.kiro.platform.terminal.process.shell.ShellSearch
import kotlinx.coroutines.flow.StateFlow

internal class Profiles(
    private val facts: HostFacts,
    private val files: HostFiles,
    private val search: ShellSearch,
    private val environment: ShellEnvironment,
    private val integration: ShellIntegration,
    private val options: StateFlow<TerminalOptions>,
    private val additions: TerminalAdditions,
) {
    private val added: List<TerminalAddition.Profile>
        get() = additions.all.value.filterIsInstance<TerminalAddition.Profile>()

    suspend fun choices(): List<ProfileChoice> {
        val own = options.value.profiles.map { profile ->
            ProfileChoice(id = profile.id, name = profile.shownName, look = profile.look)
        }
        val shells = search.shells().filter { shell -> isAllowed(shell.program) }
        val counts = shells.groupingBy(Shell::name).eachCount()
        val found = shells.map { shell ->
            val isAlone = counts[shell.name] == 1
            val name = shell.name.takeIf { isAlone } ?: "${shell.name} (${shell.program})"
            ProfileChoice(id = shell.program, name = name)
        }
        val others = added.filter { profile -> isAllowed(profile.program) }.map { profile ->
            ProfileChoice(id = profile.id, name = nameOf(profile.program), title = profile.title)
        }
        return own + found + others
    }

    suspend fun standard(): ProfileChoice? {
        val all = choices()
        val wanted = options.value.defaultProfile
        return all.firstOrNull { choice -> wanted == choice.id || wanted == choice.name } ?: firstShell(all)
    }

    fun lookIn(folder: String?, host: String?): LookChoice? {
        val fitting = options.value.profiles.firstOrNull { profile ->
            val isBelow = host == null && folder != null && profile.folders.any { wanted -> isIn(folder, wanted) }
            isBelow || profile.hosts.any { known -> known == host }
        }
        return fitting?.look
    }

    suspend fun commandOf(id: String, folders: List<String?>): ProcessCommand? {
        val other = added.firstOrNull { profile -> profile.id == id }
        val own = other?.toProfile() ?: options.value.profiles.firstOrNull { profile -> profile.id == id }
        val program = programOf(profile = own, id = id, isStrict = other != null) ?: return null
        val wanted = own?.folder?.takeIf(String::isNotBlank)?.let(::expanded)
        val folder = (listOf(wanted) + folders).firstOrNull { folder -> folder != null && files.isFolder(folder) }
        val added = own?.arguments.orEmpty()
        val command = ProcessCommand(
            program = program,
            arguments = argumentsOf(program) + added,
            folder = folder ?: facts.home,
            environment = environment.of(program, own?.variables.orEmpty()),
            isLogin = facts.system == TerminalSystem.MacOs,
        )
        val isIntegrated = options.value.isIntegrated && added.isEmpty()
        return command.takeUnless { isIntegrated } ?: integration.into(command)
    }

    private suspend fun firstShell(all: List<ProfileChoice>): ProfileChoice? {
        val shells = search.shells()
        val shell = shells.firstOrNull { shell -> isAllowed(shell.program) } ?: return all.firstOrNull()
        return all.firstOrNull { choice -> choice.id == shell.program }
    }

    private suspend fun programOf(profile: TerminalProfile?, id: String, isStrict: Boolean): String? {
        val named = profile?.shell?.takeIf(String::isNotBlank)?.let(::expanded)
        val wanted = named ?: id.takeIf { profile == null }
        val isThere = wanted != null && files.isProgram(wanted)
        if (isStrict && !isThere) return null
        val first = search.shells().firstOrNull { shell -> isAllowed(shell.program) }
        val program = wanted.takeIf { isThere } ?: first?.program
        return program?.takeIf(::isAllowed)
    }

    private fun isAllowed(program: String): Boolean {
        val allowed = options.value.allowedShells
        return allowed.isEmpty() || program in allowed || nameOf(program) in allowed
    }

    private fun nameOf(program: String): String {
        val file = program.split('/', '\\').last()
        return file.removeSuffix(".exe")
    }

    private fun isIn(folder: String, wanted: String): Boolean {
        val base = expanded(wanted).trimEnd('/')
        return base.isNotEmpty() && (folder == base || folder.startsWith("$base/"))
    }

    private fun argumentsOf(program: String): List<String> {
        if (facts.system != TerminalSystem.MacOs) return emptyList()
        return LOGIN[ShellKind.of(program)].orEmpty()
    }

    private fun expanded(path: String): String {
        val isHome = path == "~" || path.startsWith("~/")
        return path.takeUnless { isHome } ?: "${facts.home}${path.drop(1)}"
    }

    private companion object {
        val LOGIN: Map<ShellKind, List<String>> = mapOf(
            ShellKind.Nushell to listOf("--login"),
            ShellKind.PowerShell to listOf("-Login"),
        )
    }
}

private val TerminalProfile.shownName: String get() = name.ifBlank { id }

private fun TerminalAddition.Profile.toProfile(): TerminalProfile =
    TerminalProfile(id = id, shell = program, arguments = arguments, folder = folder.orEmpty())
