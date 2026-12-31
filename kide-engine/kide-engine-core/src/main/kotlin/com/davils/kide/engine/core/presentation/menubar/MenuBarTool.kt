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

package com.davils.kide.engine.core.presentation.menubar

import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceState
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceView
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.asLiveValue
import com.davils.kiro.application.core.domain.map
import com.davils.kiro.translation.core.message.Message
import kotlinx.coroutines.flow.MutableStateFlow

private val NO_TOOLS: LiveValue<List<MenuBarTool>> = MutableStateFlow(emptyList<MenuBarTool>()).asLiveValue()

private val CLOSED: LiveValue<Boolean> = MutableStateFlow(false).asLiveValue()

private fun toolOf(view: WorkspaceView): MenuBarTool? {
    val tool = view.tool ?: return null
    return MenuBarTool(view = view.id, title = view.title.value, icon = tool.icon)
}

private fun WorkspaceState.isShown(view: String): Boolean = view in layout.shown

internal data class MenuBarTool(val view: String, val title: Message, val icon: IconKey?) {
    companion object {
        fun allOf(window: WindowHandle): LiveValue<List<MenuBarTool>> {
            val workspace = window.workspace ?: return NO_TOOLS
            val state = workspace.state.asLiveValue()
            return state.map { shown -> shown.views.mapNotNull(::toolOf) }
        }
    }
}

internal fun MenuBarTool.isOpenIn(window: WindowHandle): LiveValue<Boolean> {
    val workspace = window.workspace ?: return CLOSED
    val state = workspace.state.asLiveValue()
    return state.map { shown -> shown.isShown(view) }
}

internal fun MenuBarTool.show(window: WindowHandle, isOpen: Boolean) {
    val workspace = window.workspace ?: return
    val _ = workspace.change { layout -> layout.open(view).takeIf { isOpen } ?: layout.close(view) }
    if (isOpen) workspace.dock.focus(view)
}
