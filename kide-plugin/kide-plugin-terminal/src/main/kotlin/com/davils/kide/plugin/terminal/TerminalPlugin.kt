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

import com.davils.kide.plugin.terminal.texts.TerminalTexts
import com.davils.kide.sdk.core.ToolWindowPlace
import com.davils.kide.sdk.core.plugin.Plugin
import com.davils.kiro.application.addon.navigation.menu.IconKey

internal class TerminalPlugin : Plugin<Unit>({
    start {}
    val _ = toolWindow(
        route = TerminalRoute,
        id = "shell",
        title = TerminalTexts.title,
        icon = IconKey("terminal"),
        place = ToolWindowPlace.BottomOnly,
    ) { TerminalView() }
})
