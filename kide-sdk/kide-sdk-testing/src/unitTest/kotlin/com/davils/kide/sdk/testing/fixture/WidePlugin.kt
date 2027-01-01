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

package com.davils.kide.sdk.testing.fixture

import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.davils.kide.sdk.core.page.project.ProjectColumn
import com.davils.kide.sdk.core.plugin.Plugin
import com.davils.kide.sdk.core.slot.Slots
import com.davils.kiro.application.addon.navigation.appearance.ColorMode
import com.davils.kore.kheck.LogLevel

internal const val ACT: String = "Act"

internal const val DAYS: Int = 7

internal const val MEBIBYTES: Int = 10

@Composable
private fun Act(onClick: () -> Unit) {
    BasicText(text = ACT, modifier = Modifier.clickable(onClick = onClick))
}

internal class WidePlugin : Plugin<Unit>({
    start {}
    inject(Slots.Projects.Toolbar) {
        Act {
            page.search("nori")
            page.sort(ProjectColumn.Name)
            page.create()
        }
    }
    inject(Slots.Projects.Row) {
        BasicText(
            text = project.name,
            modifier = Modifier.clickable {
                page.open(project)
                page.forget(project)
            },
        )
    }
    inject(Slots.NewProject.Section) {
        Act {
            page.rename("Nori")
            page.relocate("/work")
            page.choose(null)
            page.create()
            page.cancel()
        }
    }
    inject(Slots.Home.Section) { Act(page::close) }
    inject(Slots.Appearance.Section) {
        Act {
            page.recolor(ColorMode.Dark)
            val state = page.state.value
            page.resize(points = state.fontSizes.last)
            page.rescale(percent = state.interfaceScales.last())
        }
    }
    inject(Slots.Themes.Section) {
        Act {
            page.choose(THEME)
            page.create(Night)
            page.change(id = THEME, scheme = Night)
            page.remove(THEME)
        }
    }
    inject(Slots.Language.Section) {
        Act {
            val languages = page.state.value.languages
            page.speak(languages.first().tag)
        }
    }
    inject(Slots.Log.Section) {
        Act {
            page.record(LogLevel.Debug)
            page.keepFor(days = DAYS)
            page.keepAtMost(mebibytes = MEBIBYTES)
        }
    }
})
