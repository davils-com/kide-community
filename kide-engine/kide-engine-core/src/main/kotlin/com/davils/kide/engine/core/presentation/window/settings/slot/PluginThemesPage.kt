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

package com.davils.kide.engine.core.presentation.window.settings.slot

import com.davils.kide.engine.core.domain.model.appearance.theme.Theme
import com.davils.kide.engine.core.domain.model.appearance.theme.choiceOf
import com.davils.kide.engine.core.presentation.composable.slot.PageLink
import com.davils.kide.engine.core.presentation.window.settings.controller.theme.ThemesController
import com.davils.kide.engine.core.presentation.window.settings.controller.theme.ThemesState
import com.davils.kide.sdk.core.page.PageAccess
import com.davils.kide.sdk.core.page.theme.PageTheme
import com.davils.kide.sdk.core.page.theme.ThemesPage
import com.davils.kide.sdk.core.page.theme.ThemesPageState
import com.davils.kiro.ui.core.scheme.ColorScheme
import kotlinx.coroutines.flow.StateFlow

internal class PluginThemesPage(
    private val link: PageLink<ThemesPageState>,
    private val access: PageAccess,
    private val controller: ThemesController,
) : ThemesPage {
    override val state: StateFlow<ThemesPageState> get() = link.state

    override fun choose(id: String) {
        link.change(access) {
            val overview = controller.state.value.overview
            val theme = overview.themes.find { found -> found.id == id }
            theme?.takeUnless { found -> overview.choiceOf(found.isDark).isEnforced }?.let(controller::choose)
        }
    }

    override fun create(scheme: ColorScheme) {
        link.change(access) {
            val overview = controller.state.value.overview
            if (overview.areOwnAllowed) controller.create(scheme)
        }
    }

    override fun change(id: String, scheme: ColorScheme) {
        link.change(access) { ownOf(id)?.let { theme -> controller.change(theme.copy(scheme = scheme)) } }
    }

    override fun remove(id: String) {
        link.change(access) { ownOf(id)?.let(controller::remove) }
    }

    private fun ownOf(id: String): Theme? {
        val overview = controller.state.value.overview
        return overview.themes.find { theme -> theme.id == id && theme.isOwn }
    }
}

internal fun sharedOf(state: ThemesState): ThemesPageState {
    val overview = state.overview
    val themes = overview.themes.map { theme -> PageTheme(id = theme.id, scheme = theme.scheme, isOwn = theme.isOwn) }
    return ThemesPageState(
        themes = themes,
        lightTheme = overview.light.shared { id -> id },
        darkTheme = overview.dark.shared { id -> id },
        areOwnThemesAllowed = overview.areOwnAllowed,
    )
}
