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

package com.davils.kide.plugin.terminal

import com.davils.katalog.core.FileSystem
import com.davils.kide.plugin.terminal.link.DesktopOpener
import com.davils.kide.plugin.terminal.link.PathOpener
import com.davils.kiro.platform.terminal.process.ProcessStarter
import com.davils.kiro.platform.terminal.process.host.HostFacts
import com.davils.kiro.platform.terminal.process.host.HostFiles
import com.davils.kiro.platform.terminal.process.host.hostFacts
import com.davils.kiro.platform.terminal.process.host.hostFiles
import com.davils.kiro.platform.terminal.process.processStarter

internal class TerminalHost(
    val facts: HostFacts = hostFacts(),
    val starter: ProcessStarter = processStarter(facts.system),
    val files: (disk: FileSystem) -> HostFiles = { disk -> hostFiles(files = disk, system = facts.system) },
    val opener: PathOpener = DesktopOpener(),
)
