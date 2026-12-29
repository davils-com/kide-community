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

package com.davils.kide.engine.core.presentation.settings.controller.search

import com.davils.kide.engine.core.domain.model.Heading
import com.davils.kide.engine.core.domain.usecase.WatchHeadings
import com.davils.kiro.application.core.controller.StatefulController
import com.davils.kiro.application.core.domain.invoke

internal class SettingsSearchController(private val watchHeadings: WatchHeadings) :
    StatefulController<SettingsSearchState>(initial = SettingsSearchState(watchHeadings().current())) {
    override suspend fun onStart() {
        observe(watchHeadings().changes) { state, headings -> state.copy(headings = headings) }
    }

    fun search(query: String) {
        update { state -> state.copy(query = query, target = null) }
    }

    fun choose(heading: Heading) {
        update { state -> state.copy(target = heading) }
    }

    fun arrive() {
        update { state -> state.copy(target = null) }
    }
}
