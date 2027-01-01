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

import com.davils.kide.plugin.terminal.fixture.BASH
import com.davils.kide.plugin.terminal.fixture.WORK
import com.davils.kide.plugin.terminal.fixture.ZSH
import com.davils.kiro.platform.terminal.process.ProcessCommand
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeSameInstanceAs

private const val PLACE: String = "/data/it's"

private const val NAME: String = "NAME"

private const val FISH: String = "/bin/fish"

private const val DATA: String = "XDG_DATA_DIRS"

private fun commandOf(
    program: String,
    variables: Map<String, String> = emptyMap(),
    arguments: List<String> = emptyList(),
    isLogin: Boolean = false,
): ProcessCommand = ProcessCommand(
    program = program,
    arguments = arguments,
    folder = WORK,
    environment = variables + (NAME to "me"),
    isLogin = isLogin,
)

private suspend fun integrated(command: ProcessCommand): ProcessCommand = ShellIntegration { PLACE }.into(command)

class ShellIntegrationTest : FunSpec({
    context("the integration") {
        test("lets zsh read its files first and tells where those of the user are") {
            val plain = integrated(commandOf(ZSH, isLogin = true))
            plain.environment shouldBe mapOf(NAME to "me", "ZDOTDIR" to "$PLACE/zsh")
            plain.isLogin shouldBe true
            plain.folder shouldBe WORK
            val own = integrated(commandOf(ZSH, variables = mapOf("ZDOTDIR" to "/own")))
            own.environment["KIDE_ZDOTDIR"] shouldBe "/own"
        }

        test("starts bash with its file and lets that file act as a login") {
            val plain = integrated(commandOf(BASH))
            plain.arguments shouldBe listOf("--rcfile", "$PLACE/bash/kide.bash")
            plain.environment shouldBe mapOf(NAME to "me")
            val login = integrated(commandOf(BASH, isLogin = true))
            login.isLogin shouldBe false
            login.environment["KIDE_LOGIN"] shouldBe "1"
        }

        test("adds its folder to those fish reads") {
            integrated(commandOf(FISH)).environment[DATA] shouldBe "$PLACE:/usr/local/share:/usr/share"
            val own = integrated(commandOf(FISH, variables = mapOf(DATA to "/own")))
            own.environment[DATA] shouldBe "$PLACE:/own"
            own.environment["KIDE_DATA_DIRS"] shouldBe "/own"
        }

        test("keeps the arguments of PowerShell and quotes the path") {
            val shell = integrated(commandOf("/bin/pwsh", arguments = listOf("-Login")))
            val script = "try { . '/data/it''s/powershell/kide.ps1' } catch { }"
            shell.arguments shouldBe listOf("-Login", "-NoExit", "-Command", script)
        }

        test("gives Elvish its file and cmd a prompt with marks") {
            integrated(commandOf("/bin/elvish")).arguments shouldBe listOf("-rc", "$PLACE/elvish/kide.elv")
            val prompt = integrated(commandOf("cmd.exe", variables = mapOf("PROMPT" to "me> "))).environment["PROMPT"]
            prompt shouldBe $$"""$e]9;9;$P$e\$e]133;A$e\me> $e]133;B$e\"""
        }

        test("leaves every other shell and a shell without the files as they are") {
            val other = commandOf("/bin/nu")
            integrated(other) shouldBeSameInstanceAs other
            val zsh = commandOf(ZSH)
            ShellIntegration { null }.into(zsh) shouldBeSameInstanceAs zsh
        }
    }
})
