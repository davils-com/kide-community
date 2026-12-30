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

package com.davils.kide.engine.core.presentation.window.settings.controller.search

import com.davils.kide.engine.core.domain.model.Heading
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.core.controller.ControllerState
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.translation.core.search.TextSearch

internal data class SettingsSearchState(
    val headings: List<Heading>,
    val query: String = "",
    val target: Heading? = null,
) : ControllerState {
    private val search: TextSearch = TextSearch(query)

    val isSearching: Boolean = !search.isEmpty

    val hits: List<Heading> = search.rank(headings) { heading -> listOf(heading.text) }
}

internal fun SettingsSearchState.shownOn(route: Route?): Set<Message>? {
    val found = hits.filter { heading -> heading.route == route }
    val isWhole = !isSearching || found.any { heading -> heading.isTitle }
    if (isWhole) return null
    return found.map { heading -> heading.label }.toSet()
}

internal fun SettingsSearchState.betterThan(route: Route?): Route? {
    val isKept = !isSearching || hits.any { heading -> heading.route == route }
    val best = hits.firstOrNull()
    return best?.route.takeUnless { isKept }
}

internal fun SettingsSearchState.targetOn(route: Route?): Message? {
    val aimed = target.takeIf { heading -> heading?.route == route }
    return aimed?.label
}
