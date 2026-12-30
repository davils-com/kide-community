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

package com.davils.kide.engine.core.fixture.project

import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceView
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceViewState
import io.kotest.matchers.nulls.shouldNotBeNull

private val WindowHandle.views: List<WorkspaceView>
    get() {
        val shown = workspace.shouldNotBeNull()
        return shown.state.value.views
    }

internal fun WindowHandle.links(): List<String> {
    val links = views.flatMap { view -> view.links }
    return links.map { link -> link.text }
}

internal fun WindowHandle.viewOf(link: String): WorkspaceView {
    val found = views.find { view -> view.links.any { found -> found.text == link } }
    return found.shouldNotBeNull()
}

internal fun WindowHandle.stateOf(link: String): WorkspaceViewState = viewOf(link).state.value
