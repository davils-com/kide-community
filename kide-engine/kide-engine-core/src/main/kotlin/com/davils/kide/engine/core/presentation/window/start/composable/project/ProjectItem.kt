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

package com.davils.kide.engine.core.presentation.window.start.composable.project

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import com.davils.kide.engine.core.domain.model.project.RecentProject
import com.davils.kide.engine.core.presentation.window.start.controller.project.ProjectsController
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.item.Item
import com.davils.kiro.ui.components.item.ItemActions
import com.davils.kiro.ui.components.item.ItemContent
import com.davils.kiro.ui.components.item.ItemDescription
import com.davils.kiro.ui.components.item.ItemMedia
import com.davils.kiro.ui.components.item.ItemTitle
import com.davils.kiro.ui.components.item.ItemVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Folder
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.X
import kotlin.time.Instant

@Composable
internal fun ProjectItem(project: RecentProject, now: Instant, controller: ProjectsController, isEnabled: Boolean) {
    val texts = EngineTexts.start.projects
    val age = texts.missing.text().takeIf { project.isMissing } ?: ageOf(opened = project.opened, now = now)
    val open = { controller.open(project.path) }.takeIf { isEnabled && !project.isMissing }
    Item(modifier = Modifier.fillMaxWidth(), variant = ItemVariant.Outline, onClick = open) {
        ItemMedia { Icon(icon = Lucide.Folder, contentDescription = null) }
        ItemContent {
            ItemTitle(project.name)
            ItemDescription(project.place)
        }
        ItemActions {
            Text(text = age, color = Theme.current.colors.content.subtle)
            Button(
                onClick = { controller.forget(project) },
                variant = ButtonVariant.Ghost,
                size = ButtonSize.IconSm,
            ) { Icon(icon = Lucide.X, contentDescription = texts.remove(project.name).text()) }
        }
    }
}
