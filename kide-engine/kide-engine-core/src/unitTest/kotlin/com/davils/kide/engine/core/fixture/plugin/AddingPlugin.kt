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

package com.davils.kide.engine.core.fixture.plugin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import com.davils.kide.sdk.core.plugin.Plugin
import com.davils.kide.sdk.core.slot.Slots
import com.davils.kore.kheck.LogLevel

@Composable
private fun Action(text: String, onClick: () -> Unit) {
    BasicText(text = text, modifier = Modifier.clickable(onClick = onClick))
}

internal class AddingPlugin : Plugin<String>({
    start { "Nori" }
    inject(Slots.Projects.Toolbar) { name -> Action("Find") { page.search(name) } }
    inject(Slots.Projects.Row) { Action("Open ${project.name}") { page.open(project) } }
    inject(Slots.Projects.Section) {
        val state = page.state.collectAsState().value
        BasicText("${state.shown.size} of ${state.projects.size}")
    }
    inject(Slots.NewProject.Section) { name -> Action("Name it") { page.rename(name) } }
    inject(Slots.Home.Toolbar) { Action("Leave") { page.close() } }
    inject(Slots.Home.Section) {
        val state = page.state.collectAsState().value
        BasicText("About ${state.project.name}")
    }
    inject(Slots.Appearance.Section) { Action("Larger") { page.resize(points = 20) } }
    inject(Slots.Themes.Section) { Action("Night") { page.choose(id = "night") } }
    inject(Slots.Language.Section) { Action("German") { page.speak(tag = "de") } }
    inject(Slots.Log.Section) { Action("Everything") { page.record(LogLevel.Trace) } }
})
