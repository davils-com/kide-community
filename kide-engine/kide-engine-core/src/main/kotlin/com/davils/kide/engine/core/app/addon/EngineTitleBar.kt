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

import com.davils.kide.engine.core.app.addon.project.EngineWindows
import com.davils.kide.engine.core.presentation.composable.SettingsButton
import com.davils.kide.engine.core.presentation.window.project.composable.MenuToggle
import com.davils.kide.engine.core.presentation.window.project.composable.ProjectMenu
import com.davils.kide.engine.core.presentation.window.project.composable.ReturnButton
import com.davils.kide.engine.core.presentation.window.project.composable.notice.NoticeBell
import com.davils.kide.engine.core.presentation.window.project.composable.palette.PaletteButton
import com.davils.kide.engine.core.presentation.window.project.controller.ProjectController
import com.davils.kide.sdk.core.Menus
import com.davils.kiro.application.addon.navigation.ui.DesktopSession
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.workspace.area.ViewActions
import com.davils.kiro.application.addon.navigation.workspace.part
import com.davils.kiro.ui.window.titlebar.WindowTitle
import com.davils.kiro.ui.window.titlebar.WindowTitleBarScope

internal class EngineTitleBar(
    private val windows: EngineWindows,
    private val onSettings: suspend DesktopSession.() -> Unit,
) {
    fun fill(bar: WindowTitleBarScope, session: DesktopSession, window: WindowHandle, title: String) {
        val controller = windows.controllerOf(window)
        val name = controller?.run { state.value.project?.name }
        if (title != name) bar.center { WindowTitle(title) }
        if (controller == null) return
        val part = window.part ?: return bar.fillProject(session, window, controller)
        bar.start {
            ReturnButton(onReturn = { val _ = window.workspace?.change { layout -> layout.attach(part) } })
        }
        bar.end { ViewActions(window) }
    }

    private fun WindowTitleBarScope.fillProject(
        session: DesktopSession,
        window: WindowHandle,
        controller: ProjectController,
    ) {
        start {
            session.router.menuOf(window = window, key = Menus.Main)?.let { menu ->
                MenuToggle(menu = menu, controller = controller)
            }
            ProjectMenu(
                controller = controller,
                onShow = { session.launch { windows.showStart() } },
                onClose = { session.launch { windows.close(window) } },
            )
        }
        end {
            PaletteButton(onClick = { controller.showPalette(isShown = true) })
            NoticeBell(controller)
            SettingsButton(onClick = { session.launch(onSettings) })
        }
    }
}
