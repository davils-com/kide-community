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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kide.engine.core.domain.model.project.RecentProject
import com.davils.kide.engine.core.presentation.composable.ageOf
import com.davils.kide.engine.core.presentation.composable.slot.ActionSlot
import com.davils.kide.engine.core.presentation.window.start.controller.project.ProjectColumn
import com.davils.kide.engine.core.presentation.window.start.controller.project.ProjectsController
import com.davils.kide.engine.core.presentation.window.start.controller.project.ProjectsState
import com.davils.kide.engine.core.presentation.window.start.slot.sharedOf
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kide.sdk.core.page.PageAccess
import com.davils.kide.sdk.core.page.project.ProjectsPage
import com.davils.kide.sdk.core.slot.ProjectRowScope
import com.davils.kide.sdk.core.slot.Slots
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonSize
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.table.Table
import com.davils.kiro.ui.components.table.TableScope
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.content.LocalTextStyle
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Folder
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.X
import kotlin.time.Instant

private const val LOW: Float = 7f

private val WIDEST: Dp = 420.dp

private val titles: Map<ProjectColumn, Message> = mapOf(
    ProjectColumn.Name to EngineTexts.start.projects.column.name,
    ProjectColumn.Place to EngineTexts.start.projects.column.place,
    ProjectColumn.Opened to EngineTexts.start.projects.column.opened,
)

@Composable
internal fun ProjectTable(
    state: ProjectsState,
    now: Instant,
    controller: ProjectsController,
    pageOf: (PageAccess) -> ProjectsPage,
) {
    Table {
        header {
            titles.forEach { [column, title] ->
                cell(key = column) {
                    ColumnHeading(
                        title = title,
                        isDescending = state.order.isDescending.takeIf { state.order.column == column },
                        onSort = { controller.sort(column) },
                    )
                }
            }
            cell { }
        }
        state.shown.forEach { project ->
            project(project = project, now = now, state = state, controller = controller, pageOf = pageOf)
        }
    }
}

private fun TableScope.project(
    project: RecentProject,
    now: Instant,
    state: ProjectsState,
    controller: ProjectsController,
    pageOf: (PageAccess) -> ProjectsPage,
) {
    val open = { controller.open(project.path) }
    row(key = project.path, onClick = open.takeIf { !state.isBusy && !project.isMissing }) {
        cell { ProjectName(project) }
        cell { Subtle(text = project.place, modifier = Modifier.widthIn(max = WIDEST)) }
        cell { Subtle(whenOf(project = project, now = now)) }
        cell(alignment = Alignment.End) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(Theme.current.spacing(steps = 2f)),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ActionSlot(slot = Slots.Projects.Row, height = Theme.current.spacing(steps = LOW)) { access ->
                    ProjectRowScope(page = pageOf(access), project = sharedOf(project))
                }
                ForgetButton(project = project, onForget = { controller.forget(project) })
            }
        }
    }
}

@Composable
private fun whenOf(project: RecentProject, now: Instant): String {
    val missing = EngineTexts.start.projects.missing
    return missing.text().takeIf { project.isMissing } ?: ageOf(opened = project.opened, now = now)
}

@Composable
private fun ProjectName(project: RecentProject) {
    val colors = Theme.current.colors.content
    Row(
        horizontalArrangement = Arrangement.spacedBy(Theme.current.spacing(steps = 2f)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon = Lucide.Folder, contentDescription = null)
        Text(
            text = project.name,
            modifier = Modifier.widthIn(max = WIDEST),
            color = colors.subtle.takeIf { project.isMissing } ?: colors.strong,
            style = LocalTextStyle.current.copy(fontWeight = FontWeight.Medium),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun Subtle(text: String, modifier: Modifier = Modifier) {
    val color = Theme.current.colors.content.subtle
    Text(text = text, modifier = modifier, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

@Composable
private fun ForgetButton(project: RecentProject, onForget: () -> Unit) {
    val label = EngineTexts.start.projects.remove(project.name)
    Button(onClick = onForget, variant = ButtonVariant.Ghost, size = ButtonSize.IconSm) {
        Icon(icon = Lucide.X, contentDescription = label.text())
    }
}
