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
import com.davils.kide.engine.core.app.addon.plugin.PluginPages
import com.davils.kide.engine.core.app.addon.project.EngineWindows
import com.davils.kide.engine.core.app.addon.settings.SettingsAddon
import com.davils.kide.engine.core.domain.model.product.Product
import com.davils.kide.engine.core.presentation.composable.SettingsButton
import com.davils.kide.engine.core.presentation.window.engineWindowOptions
import com.davils.kide.engine.core.presentation.window.project.composable.ProjectMenu
import com.davils.kide.engine.core.presentation.window.project.rememberProjectWindowState
import com.davils.kide.engine.core.presentation.window.settings.SETTINGS_WINDOW
import com.davils.kide.engine.core.presentation.window.settings.composable.DiscardDialog
import com.davils.kide.engine.core.presentation.window.settings.rememberSettingsWindowState
import com.davils.kide.engine.core.presentation.window.start.START_WINDOW
import com.davils.kide.engine.core.presentation.window.start.rememberStartWindowState
import com.davils.kide.engine.core.presentation.window.start.startMenu
import com.davils.kiro.application.addon.navigation.Navigation
import com.davils.kiro.application.addon.navigation.ui.DesktopSession
import com.davils.kiro.application.addon.navigation.ui.desktop
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.ui.window.ChromeWindowState
import com.davils.kiro.ui.window.titlebar.WindowTitle

internal fun HostBuilder.navigation(settings: SettingsAddon, windows: EngineWindows, plugins: PluginPages) {
    install(Navigation) {
        windows(windows.start, windows.project)
        windows.pages.run { destinations(projects, onboarding, creation, home) }
        menus(startMenu(windows.pages.projects))
        ui {
            shell(EngineShell { plugins.contributions })
            leaveDialog { request, confirmation -> DiscardDialog(request = request, confirmation = confirmation) }
            desktop {
                name = Product.NAME
                options { _ -> engineWindowOptions() }
                state { window -> rememberStateOf(window) }
                titleBar { session, window, title ->
                    val project = windows.controllerOf(window)
                    val name = project?.run { state.value.project?.name }
                    project?.let { controller ->
                        start {
                            ProjectMenu(
                                controller = controller,
                                onShow = { session.launch { windows.showStart() } },
                                onClose = { session.launch { windows.close(window) } },
                            )
                        }
                    }
                    if (title != name) center { WindowTitle(title) }
                    if (project != null) {
                        end { SettingsButton(onClick = { session.launch { openSettings(settings) } }) }
                    }
                }
                settings { openSettings(settings) }
                failure { _, failure -> plugins.recover(failure) }
            }
        }
    }
}

internal suspend fun DesktopSession.openSettings(settings: SettingsAddon) {
    val addons = application.host.addons
    addons.find(settings)?.open()
}

@Composable
private fun rememberStateOf(window: WindowHandle): ChromeWindowState {
    val id = window.kind.id
    if (id == SETTINGS_WINDOW) return rememberSettingsWindowState()
    return rememberMainWindowStateOf(id)
}

@Composable
private fun rememberMainWindowStateOf(id: String): ChromeWindowState {
    if (id == START_WINDOW) return rememberStartWindowState()
    return rememberProjectWindowState()
}
