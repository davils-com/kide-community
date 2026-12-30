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

package com.davils.kide.engine.core.presentation.window.settings

import com.davils.kide.engine.core.domain.model.Heading
import com.davils.kide.engine.core.domain.usecase.WatchHeadings
import com.davils.kide.engine.core.domain.usecase.draft.ApplyDraft
import com.davils.kide.engine.core.domain.usecase.draft.DiscardDraft
import com.davils.kide.engine.core.domain.usecase.draft.WatchDraft
import com.davils.kide.engine.core.presentation.window.settings.controller.search.SettingsSearchState
import com.davils.kiro.application.core.controller.StatefulController
import com.davils.kiro.application.core.domain.invoke

internal class SettingsWindowController(
    private val watchHeadings: WatchHeadings,
    private val watchDraft: WatchDraft,
    private val applyDraft: ApplyDraft,
    private val discardDraft: DiscardDraft,
) : StatefulController<SettingsWindowState>(
    initial = SettingsWindowState(
        search = SettingsSearchState(watchHeadings().current()),
        draft = watchDraft().current(),
    ),
) {
    override suspend fun onStart() {
        observe(watchHeadings().changes) { state, headings ->
            state.copy(search = state.search.copy(headings = headings))
        }
        observe(watchDraft().changes) { state, draft -> state.copy(draft = draft) }
    }

    fun search(query: String) {
        update { state -> state.copy(search = state.search.copy(query = query, target = null)) }
    }

    fun choose(heading: Heading) {
        update { state -> state.copy(search = state.search.copy(target = heading)) }
    }

    fun arrive() {
        update { state -> state.copy(search = state.search.copy(target = null)) }
    }

    fun apply() {
        val isBegun = updateIf({ state -> !state.isApplying }) { state -> state.copy(isApplying = true) }
        if (isBegun) launch { finish() }
    }

    fun discard() {
        launch { discardDraft() }
    }

    private suspend fun finish() {
        try {
            val _ = applyDraft()
        } finally {
            update { state -> state.copy(isApplying = false) }
        }
    }
}
