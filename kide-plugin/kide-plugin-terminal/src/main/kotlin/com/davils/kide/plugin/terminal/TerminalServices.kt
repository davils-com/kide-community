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

import com.davils.kide.plugin.terminal.board.TerminalBoard
import com.davils.kide.plugin.terminal.board.record.BoardRecord
import com.davils.kide.plugin.terminal.integration.ShellIntegration
import com.davils.kide.plugin.terminal.integration.ShellScripts
import com.davils.kide.plugin.terminal.link.LinkTargets
import com.davils.kide.plugin.terminal.look.LookFiles
import com.davils.kide.plugin.terminal.look.Looks
import com.davils.kide.plugin.terminal.pane.PaneOptions
import com.davils.kide.plugin.terminal.pane.TerminalPane
import com.davils.kide.plugin.terminal.profile.Profiles
import com.davils.kide.plugin.terminal.session.TerminalSession
import com.davils.kide.plugin.terminal.settings.OptionsStore
import com.davils.kide.plugin.terminal.settings.TerminalOptions
import com.davils.kide.plugin.terminal.watch.NewsTeller
import com.davils.kide.sdk.core.plugin.PluginSettings
import com.davils.kide.sdk.core.project.Project
import com.davils.kide.sdk.core.project.Projects
import com.davils.kide.sdk.core.service.HostSystem
import com.davils.kide.sdk.core.service.ServiceScope
import com.davils.kide.sdk.core.service.Services
import com.davils.kide.sdk.core.service.ServicesBuilder
import com.davils.kide.sdk.core.service.allServices
import com.davils.kide.sdk.core.service.service
import com.davils.kide.sdk.core.state.ProjectState
import com.davils.kide.sdk.core.terminal.TerminalAddition
import com.davils.kide.sdk.core.terminal.TerminalAdditions
import com.davils.kiro.platform.terminal.color.TerminalPalette
import com.davils.kiro.platform.terminal.process.ProcessStarter
import com.davils.kiro.platform.terminal.process.host.HostFacts
import com.davils.kiro.platform.terminal.process.host.HostFiles
import com.davils.kiro.platform.terminal.process.host.TerminalSystem
import com.davils.kiro.platform.terminal.process.shell.LoginShells
import com.davils.kiro.platform.terminal.process.shell.PathShells
import com.davils.kiro.platform.terminal.process.shell.ShellEnvironment
import com.davils.kiro.platform.terminal.process.shell.ShellSearch
import com.davils.kiro.platform.terminal.process.shell.ShellSource
import com.davils.kiro.platform.terminal.process.shell.WindowsShells

private const val NAME: String = "Kide"

private const val VERSION: String = "1.0.0"

internal fun ServicesBuilder.terminalServices(
    host: TerminalHost,
    settings: PluginSettings<TerminalOptions>,
    memory: ProjectState<BoardRecord>,
) {
    single<HostFacts> { host.facts }
    single<ProcessStarter> { host.starter }
    single<HostFiles>(close = HostFiles::close) { host.files(service()) }
    early<OptionsStore> { OptionsStore(settings.get()) }
    single<ShellSource>(name = "login") { LoginShells(facts = service(), files = service()) }
    single<ShellSource>(name = "path") { PathShells(facts = service()) }
    on(HostSystem.Windows) { single<ShellSource>(name = "windows") { WindowsShells(service()) } }
    single { ShellSearch(sources = allServices(), files = service(), scope = scope) }
    single { LinkTargets(facts = service(), files = service(), opener = host.opener, additions = service()) }
    single { NewsTeller(service()) }
    single { Looks(LookFiles(facts = service(), files = service())) }
    single { ShellScripts(files = service(), data = service(), log = service()) }
    single { ShellIntegration(service<ShellScripts>()::folder) }
    single {
        Profiles(
            facts = service(),
            files = service(),
            search = service(),
            environment = ShellEnvironment(facts = service(), name = NAME, version = VERSION),
            integration = service(),
            options = service<OptionsStore>().options,
            additions = service(),
        )
    }
    perProject(close = TerminalBoard::finish) { boardOf(memory) }
}

private fun ServiceScope.boardOf(memory: ProjectState<BoardRecord>): TerminalBoard {
    val project = service<Project>()
    return TerminalBoard(
        project = project,
        folder = service<Projects>().folderOf(project),
        profiles = service(),
        memory = memory,
        scope = scope,
        create = { paneOf(this) },
        tell = service<NewsTeller>()::tell,
    )
}

private fun ServiceScope.paneOf(services: Services): TerminalPane {
    val store = services.service<OptionsStore>()
    val isMac = services.service<HostFacts>().system == TerminalSystem.MacOs
    val session = TerminalSession(
        starter = services.service(),
        facts = services.service(),
        settings = store.options.value.toSettings(),
        palette = TerminalPalette.Dark,
        log = services.service(),
        scope = scope,
    )
    return TerminalPane(session) {
        val options = store.options.value
        PaneOptions(
            isMac = isMac,
            isOptionAlt = options.isOptionAlt,
            isCopiedOnSelect = options.isCopiedOnSelect,
            areLinksOpened = options.areLinksOpened,
            patience = options.patience,
            links = services.service<TerminalAdditions>().links,
        )
    }
}

private val TerminalAdditions.links: List<Regex>
    get() = all.value.filterIsInstance<TerminalAddition.Link>().map(TerminalAddition.Link::pattern)
