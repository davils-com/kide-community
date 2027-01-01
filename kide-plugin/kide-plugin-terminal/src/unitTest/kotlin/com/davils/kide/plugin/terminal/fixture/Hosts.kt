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

package com.davils.kide.plugin.terminal.fixture

import com.davils.kide.plugin.terminal.TerminalHost
import com.davils.kiro.platform.terminal.process.ProcessStarter
import com.davils.kiro.platform.terminal.process.host.HostFacts
import com.davils.kiro.platform.terminal.process.host.TerminalSystem

internal const val ZSH: String = "/bin/zsh"

internal const val BASH: String = "/bin/bash"

internal const val HOME: String = "/home/me"

internal const val WORK: String = "/home/me/work"

internal const val COMPUTER: String = "ada.example"

internal fun factsOf(system: TerminalSystem = TerminalSystem.Linux): HostFacts = HostFacts(
    system = system,
    environment = mapOf("SHELL" to ZSH, "PATH" to "/bin"),
    home = HOME,
    language = "en_US",
    hostName = COMPUTER,
)

internal fun hostOf(starter: ProcessStarter, system: TerminalSystem = TerminalSystem.Linux): TerminalHost =
    TerminalHost(
        facts = factsOf(system),
        starter = starter,
        files = { _ -> FakeFiles(programs = setOf(ZSH, BASH), folders = setOf(HOME, WORK)) },
    )
