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

import com.davils.kide.plugin.terminal.fixture.BASH
import com.davils.kide.plugin.terminal.fixture.FakeAdditions
import com.davils.kide.plugin.terminal.fixture.FakeFiles
import com.davils.kide.plugin.terminal.fixture.HOME
import com.davils.kide.plugin.terminal.fixture.WORK
import com.davils.kide.plugin.terminal.fixture.ZSH
import com.davils.kide.plugin.terminal.fixture.factsOf
import com.davils.kide.plugin.terminal.integration.ShellIntegration
import com.davils.kide.plugin.terminal.look.LookChoice
import com.davils.kide.plugin.terminal.settings.TerminalOptions
import com.davils.kide.sdk.core.terminal.TerminalAddition
import com.davils.kide.sdk.core.terminal.TerminalAdditions
import com.davils.kiro.platform.terminal.process.host.TerminalSystem
import com.davils.kiro.platform.terminal.process.shell.Shell
import com.davils.kiro.platform.terminal.process.shell.ShellEnvironment
import com.davils.kiro.platform.terminal.process.shell.ShellSearch
import com.davils.kiro.platform.terminal.process.shell.ShellSource
import com.davils.kiro.translation.core.message.Message
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow

private const val OTHER_BASH: String = "/opt/bin/bash"

private const val NU: String = "/opt/bin/nu"

private const val PLAIN: String = "plain"

private const val ZDOTDIR: String = "ZDOTDIR"

private const val SCRIPTS: String = "/data/shell"

private val PROJECT = TerminalProfile(
    id = "project",
    name = "Project",
    shell = "~/bin/fish",
    arguments = listOf("--private"),
    folder = "~/work",
    variables = mapOf("STAGE" to "test"),
)

private fun profilesOf(
    options: TerminalOptions = TerminalOptions(),
    programs: List<String> = listOf(ZSH, BASH, OTHER_BASH),
    system: TerminalSystem = TerminalSystem.Linux,
    additions: TerminalAdditions = FakeAdditions(),
): Profiles {
    val facts = factsOf(system)
    val files = FakeFiles(programs = programs.toSet() + "$HOME/bin/fish", folders = setOf(HOME, WORK))
    val source = ShellSource { programs.map { program -> Shell(program) } }
    val scope = CoroutineScope(Job())
    return Profiles(
        facts = facts,
        files = files,
        search = ShellSearch(sources = listOf(source), files = files, scope = scope),
        environment = ShellEnvironment(facts = facts, name = "Kide", version = "1"),
        integration = ShellIntegration { SCRIPTS },
        options = MutableStateFlow(options),
        additions = additions,
    )
}

class ProfilesTest : FunSpec({
    context("the choices") {
        test("are the profiles of the user and the shells of the computer") {
            val options = TerminalOptions(profiles = listOf(PROJECT, TerminalProfile(id = PLAIN)))
            val choices = profilesOf(options).choices()
            choices.map(ProfileChoice::name) shouldBe
                listOf("Project", PLAIN, "Zsh", "Bash ($BASH)", "Bash ($OTHER_BASH)")
        }

        test("start with the shell of the login until the user chooses another") {
            profilesOf().standard()?.id shouldBe ZSH
            profilesOf(TerminalOptions(defaultProfile = BASH)).standard()?.id shouldBe BASH
            profilesOf(TerminalOptions(defaultProfile = "Zsh")).standard()?.id shouldBe ZSH
            profilesOf(TerminalOptions(defaultProfile = "gone")).standard()?.id shouldBe ZSH
            val own = TerminalOptions(profiles = listOf(PROJECT))
            profilesOf(own, programs = emptyList()).standard()?.id shouldBe PROJECT.id
            profilesOf(programs = emptyList()).standard() shouldBe null
        }

        test("do not show where a shell lies") {
            "${ProfileChoice(id = ZSH, name = "Zsh")} $PROJECT" shouldBe
                "ProfileChoice(length=8) TerminalProfile(project)"
        }
    }

    context("the look") {
        test("changes in the folders and on the computers of a profile") {
            val here = PROJECT.copy(look = LookChoice.Kitty, folders = listOf("~/work/"))
            val there = PROJECT.copy(id = PLAIN, look = LookChoice.Ghostty, hosts = listOf("ada"))
            val profiles = profilesOf(TerminalOptions(profiles = listOf(here, there)))
            profiles.lookIn(folder = WORK, host = null) shouldBe LookChoice.Kitty
            profiles.lookIn(folder = "$WORK/src", host = null) shouldBe LookChoice.Kitty
            profiles.lookIn(folder = "${WORK}shop", host = null) shouldBe null
            profiles.lookIn(folder = WORK, host = "ada") shouldBe LookChoice.Ghostty
            profiles.lookIn(folder = null, host = null) shouldBe null
        }
    }

    context("the command") {
        test("of a shell starts it in the first folder that is there") {
            val profiles = profilesOf()
            val command = profiles.commandOf(ZSH, listOf(null, "/gone", WORK)).shouldNotBeNull()
            command.program shouldBe ZSH
            command.folder shouldBe WORK
            command.isLogin shouldBe false
            command.environment["TERM_PROGRAM"] shouldBe "Kide"
            profilesOf().commandOf(ZSH, emptyList())?.folder shouldBe HOME
        }

        test("of a profile has its shell, arguments, folder and variables") {
            val profiles = profilesOf(TerminalOptions(profiles = listOf(PROJECT)))
            val command = profiles.commandOf(PROJECT.id, listOf(HOME)).shouldNotBeNull()
            command.program shouldBe "$HOME/bin/fish"
            command.arguments shouldBe PROJECT.arguments
            command.folder shouldBe WORK
            command.environment["STAGE"] shouldBe "test"
        }

        test("falls back to the first shell when its own is gone") {
            profilesOf().commandOf("/gone/fish", emptyList())?.program shouldBe ZSH
            profilesOf(programs = emptyList()).commandOf(ZSH, emptyList()) shouldBe null
        }

        test("works together with the shell unless the user gave arguments or wants none of it") {
            val plain = TerminalProfile(id = PLAIN, shell = ZSH)
            val own = plain.copy(id = "own", arguments = listOf("-f"))
            val options = TerminalOptions(profiles = listOf(plain, own))
            val profiles = profilesOf(options)
            listOf(ZSH, plain.id, own.id).map { id ->
                val command = profiles.commandOf(id, emptyList())
                command?.run { environment[ZDOTDIR] }
            } shouldBe listOf("$SCRIPTS/zsh", "$SCRIPTS/zsh", null)
            val without = profilesOf(options.copy(isIntegrated = false)).commandOf(ZSH, emptyList())
            without?.run { environment[ZDOTDIR] } shouldBe null
        }

        test("of a profile of a plugin runs its program, and nothing else when that is gone") {
            val title = Message.of("Database")
            val database = TerminalAddition.Profile(
                id = "a.db",
                title = title,
                program = BASH,
                arguments = listOf("-q"),
                folder = WORK,
            )
            val gone = TerminalAddition.Profile(
                id = "a.gone",
                title = title,
                program = "/gone/psql",
                arguments = emptyList(),
                folder = null,
            )
            val profiles = profilesOf(additions = FakeAdditions(database, gone))
            val choice = profiles.choices().single { choice -> choice.id == database.id }
            choice.title shouldBe title
            choice.name shouldBe "bash"
            val command = profiles.commandOf(database.id, listOf(HOME)).shouldNotBeNull()
            command.program shouldBe BASH
            command.arguments shouldBe listOf("-q")
            command.folder shouldBe WORK
            profiles.commandOf(gone.id, listOf(HOME)) shouldBe null
        }

        test("never starts a shell the administrator does not allow") {
            val options = TerminalOptions(
                profiles = listOf(PROJECT),
                allowedShells = listOf("zsh", OTHER_BASH),
            )
            val profiles = profilesOf(options)
            profiles.choices().map(ProfileChoice::id) shouldBe listOf(PROJECT.id, ZSH, OTHER_BASH)
            profiles.commandOf(PROJECT.id, emptyList()) shouldBe null
            profiles.commandOf(BASH, emptyList()) shouldBe null
            profiles.commandOf(OTHER_BASH, emptyList())?.program shouldBe OTHER_BASH
        }

        test("on a Mac is one of a login") {
            val profiles = profilesOf(programs = listOf(ZSH, NU), system = TerminalSystem.MacOs)
            val zsh = profiles.commandOf(ZSH, emptyList()).shouldNotBeNull()
            zsh.isLogin shouldBe true
            zsh.arguments shouldBe emptyList()
            profiles.commandOf(NU, emptyList())?.arguments shouldBe listOf("--login")
        }
    }
})
