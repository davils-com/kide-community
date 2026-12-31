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

package com.davils.kide.engine.core.app.addon

import androidx.compose.runtime.Composable
import com.davils.kaddon.core.HostBuilder
import com.davils.kide.engine.core.app.EngineShell
import com.davils.kide.engine.core.app.addon.menubar.EngineMenu
import com.davils.kide.engine.core.app.addon.menubar.productFacts
import com.davils.kide.engine.core.app.addon.plugin.PluginPages
import com.davils.kide.engine.core.app.addon.project.EngineWindows
import com.davils.kide.engine.core.app.addon.settings.SettingsAddon
import com.davils.kide.engine.core.domain.model.product.Product
import com.davils.kide.engine.core.presentation.menubar.EngineMenuBar
import com.davils.kide.engine.core.presentation.menubar.WindowCommands
import com.davils.kide.engine.core.presentation.window.engineWindowOptions
import com.davils.kide.engine.core.presentation.window.project.rememberProjectWindowState
import com.davils.kide.engine.core.presentation.window.settings.SETTINGS_WINDOW
import com.davils.kide.engine.core.presentation.window.settings.composable.DiscardDialog
import com.davils.kide.engine.core.presentation.window.settings.rememberSettingsWindowState
import com.davils.kide.engine.core.presentation.window.start.START_WINDOW
import com.davils.kide.engine.core.presentation.window.start.rememberStartWindowState
import com.davils.kide.engine.core.presentation.window.start.startMenu
import com.davils.kide.sdk.core.Menus
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.menu.MenuOrder
import com.davils.kiro.application.addon.navigation.ui.DesktopSession
import com.davils.kiro.application.addon.navigation.ui.desktop
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.workspace.part
import com.davils.kiro.ui.components.menubar.DesktopPlatform
import com.davils.kiro.ui.window.ChromeWindowState

private const val MOST_REBUILDS: Int = 16

private val isNative: Boolean = DesktopPlatform.current() == DesktopPlatform.MacOs

internal fun HostBuilder.navigation(
    settings: SettingsAddon,
    windows: EngineWindows,
    plugins: PluginPages,
    menu: EngineMenu,
) {
    val bars = EngineTitleBar(windows = windows, onSettings = { openSettings(settings) })
    val commands = WindowCommands(source = menu, details = productFacts(), isNative = isNative)
    val bar = EngineMenuBar(source = menu, isNative = isNative)
    install(Navigation) {
        windows(windows.start, windows.project)
        windows.pages.run { destinations(projects, onboarding, creation, home) }
        menus(startMenu(windows.pages.projects), bar.describe())
        menuOrder = MenuOrder.ById
        ui {
            shell(EngineShell(commands) { plugins.contributions })
            leaveDialog { request, confirmation -> DiscardDialog(request = request, confirmation = confirmation) }
            desktop {
                name = Product.NAME
                options { _ -> engineWindowOptions() }
                state { window -> rememberStateOf(window) }
                titleBar { session, window, title ->
                    bars.fill(bar = this, session = session, window = window, title = title)
                }
                menuBar(key = Menus.Bar) { window -> windows.hasMenuBar(window) }
                about { frontOf(this)?.let(commands.about::show) }
                settings { openSettings(settings) }
                failure(rebuilds = MOST_REBUILDS) { window, failure ->
                    plugins.recover(window = window, failure = failure)
                }
            }
        }
    }
}

internal suspend fun DesktopSession.openSettings(settings: SettingsAddon) {
    val addons = application.host.addons
    addons.find(settings)?.open()
}

private fun frontOf(session: DesktopSession): WindowHandle? {
    val windows = session.router.windows
    return windows.focused.value ?: windows.windows.value.firstOrNull()
}

@Composable
private fun rememberStateOf(window: WindowHandle): ChromeWindowState {
    val id = window.kind.id
    if (id == SETTINGS_WINDOW) return rememberSettingsWindowState()
    return rememberMainWindowStateOf(id = id, isPopped = window.part != null)
}

@Composable
private fun rememberMainWindowStateOf(id: String, isPopped: Boolean): ChromeWindowState {
    if (id == START_WINDOW) return rememberStartWindowState()
    return rememberProjectWindowState(isPopped)
}
