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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.davils.kide.engine.core.domain.model.product.ProductDetails
import com.davils.kide.engine.core.presentation.composable.AboutDialog
import com.davils.kide.engine.core.presentation.composable.rememberDirectoryChoice
import com.davils.kide.engine.core.presentation.window.settings.LogRoute
import com.davils.kide.engine.core.presentation.window.settings.PluginsRoute
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.shortcut.dispatch.ShortcutHandler
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.ui.core.translation.text

@Composable
private fun <T> LiveValue<T>.collectAsState(): State<T> = changes.collectAsState(initial = current())

internal class WindowCommands(
    private val details: ProductDetails,
    private val isNative: Boolean,
    find: () -> MenuBarSource,
) {
    private val source: MenuBarSource by lazy(find)

    val about: AboutState = AboutState()

    @Composable
    fun Content(window: WindowHandle) {
        Commands(window)
        AboutDialog(isShown = about.isShownIn(window), details = details, onClose = about::hide)
    }

    override fun toString(): String = "WindowCommands(native=$isNative)"

    @Composable
    private fun Commands(window: WindowHandle) {
        val isReady by source.ready.collectAsState()
        val location by source.location.collectAsState()
        val project by remember(window) { source.projectOf(window) }.collectAsState()
        val path = EngineTexts.start.projects.path
        val choose = rememberDirectoryChoice(
            title = path.title.text(),
            start = location,
            onChoose = source::open,
            onUnavailable = source::type,
        )
        ShortcutHandler(EngineActions.NewProject, isEnabled = isReady) { source.create() }
        ShortcutHandler(EngineActions.OpenProject, isEnabled = isReady) { choose() }
        ShortcutHandler(EngineActions.ShowProjects, isEnabled = isReady) { source.showProjects() }
        ShortcutHandler(EngineActions.CloseProject, isEnabled = project != null) { source.close(window) }
        ShortcutHandler(EngineActions.ShowSettings, isEnabled = isReady) { source.settings() }
        ShortcutHandler(EngineActions.ShowPlugins, isEnabled = isReady) { source.settings(PluginsRoute) }
        ShortcutHandler(EngineActions.ShowLog, isEnabled = isReady) { source.settings(LogRoute) }
        ShortcutHandler(EngineActions.ShowAbout) { about.show(window) }
        ShortcutHandler(EngineActions.Quit, isEnabled = !isNative) { source.quit() }
    }
}
