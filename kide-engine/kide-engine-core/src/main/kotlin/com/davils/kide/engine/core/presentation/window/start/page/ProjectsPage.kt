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

package com.davils.kide.engine.core.presentation.window.start.page

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kide.engine.core.presentation.composable.frame.PageColumn
import com.davils.kide.engine.core.presentation.composable.frame.PageHeading
import com.davils.kide.engine.core.presentation.composable.slot.ActionSlot
import com.davils.kide.engine.core.presentation.composable.slot.SectionArea
import com.davils.kide.engine.core.presentation.composable.slot.rememberPageLink
import com.davils.kide.engine.core.presentation.window.start.composable.project.PathDialog
import com.davils.kide.engine.core.presentation.window.start.composable.project.ProblemAlert
import com.davils.kide.engine.core.presentation.window.start.composable.project.ProjectTable
import com.davils.kide.engine.core.presentation.window.start.composable.project.rememberDirectoryChoice
import com.davils.kide.engine.core.presentation.window.start.composable.project.rememberNow
import com.davils.kide.engine.core.presentation.window.start.controller.project.ProjectsController
import com.davils.kide.engine.core.presentation.window.start.controller.project.ProjectsState
import com.davils.kide.engine.core.presentation.window.start.slot.PluginProjectsPage
import com.davils.kide.engine.core.presentation.window.start.slot.sharedOf
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kide.sdk.core.page.PageAccess
import com.davils.kide.sdk.core.page.project.ProjectsPage
import com.davils.kide.sdk.core.slot.PageScope
import com.davils.kide.sdk.core.slot.Slots
import com.davils.kiro.ui.components.IconPlacement
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.empty.Empty
import com.davils.kiro.ui.components.empty.EmptyDescription
import com.davils.kiro.ui.components.empty.EmptyHeader
import com.davils.kiro.ui.components.empty.EmptyMedia
import com.davils.kiro.ui.components.empty.EmptyMediaVariant
import com.davils.kiro.ui.components.empty.EmptyTitle
import com.davils.kiro.ui.components.inputgroup.InputGroup
import com.davils.kiro.ui.components.scrollarea.ScrollArea
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.FolderOpen
import com.davils.kiro.ui.icons.lucide.Lucide
import com.davils.kiro.ui.icons.lucide.Plus
import com.davils.kiro.ui.icons.lucide.Search

private val WIDEST: Dp = 360.dp

@Composable
internal fun ProjectsPage(controller: ProjectsController) {
    val state by controller.state.collectAsState()
    val link = rememberPageLink(controller, ::sharedOf)
    val pageOf = { access: PageAccess -> PluginProjectsPage(link = link, access = access, controller = controller) }
    val isFocused = LocalWindowInfo.current.isWindowFocused
    LaunchedEffect(isFocused) { if (isFocused) controller.refresh() }
    PageColumn(modifier = Modifier.fillMaxSize()) {
        Toolbar(state = state, controller = controller) {
            ActionSlot(Slots.Projects.Toolbar) { access -> PageScope(pageOf(access)) }
        }
        state.problem?.let { problem -> ProblemAlert(problem) }
        Projects(state = state, controller = controller, pageOf = pageOf, modifier = Modifier.weight(1f))
        SectionArea(Slots.Projects.Section) { access -> PageScope(pageOf(access)) }
    }
    PathDialog(path = state.typed, controller = controller)
}

@Composable
private fun Toolbar(state: ProjectsState, controller: ProjectsController, added: @Composable () -> Unit) {
    val texts = EngineTexts.start.projects
    val spacing = Theme.current.spacing
    val label = texts.search.text()
    val choose = rememberDirectoryChoice(
        title = texts.path.title.text(),
        start = state.recent.location,
        onChoose = controller::open,
        onUnavailable = { controller.type(state.recent.location) },
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(spacing(steps = 2f)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PageHeading(title = texts.title, modifier = Modifier.weight(1f), maxLines = 1)
        InputGroup(modifier = Modifier.widthIn(max = WIDEST).weight(1f).semantics { contentDescription = label }) {
            addon { Icon(icon = Lucide.Search, contentDescription = null) }
            input(value = state.query, onValueChange = controller::search, placeholder = label)
        }
        Button(onClick = choose, variant = ButtonVariant.Outline, enabled = !state.isBusy) {
            Icon(icon = Lucide.FolderOpen, placement = IconPlacement.Leading)
            Text(texts.open.text())
        }
        Button(onClick = controller::create, enabled = !state.isBusy) {
            Icon(icon = Lucide.Plus, placement = IconPlacement.Leading)
            Text(texts.new.text())
        }
        added()
    }
}

@Composable
private fun Projects(
    state: ProjectsState,
    controller: ProjectsController,
    pageOf: (PageAccess) -> ProjectsPage,
    modifier: Modifier = Modifier,
) {
    if (state.recent.projects.isEmpty()) return NoProjects(modifier)
    val now = rememberNow()
    val nothing = EngineTexts.start.projects.nothing
    val cell = Theme.current.spacing(steps = 2f)
    ScrollArea(modifier = modifier.fillMaxWidth()) {
        Column {
            ProjectTable(state = state, now = now, controller = controller, pageOf = pageOf)
            if (state.shown.isEmpty()) {
                Text(text = nothing.text(), modifier = Modifier.align(Alignment.CenterHorizontally).padding(cell))
            }
        }
    }
}

@Composable
private fun NoProjects(modifier: Modifier = Modifier) {
    val texts = EngineTexts.start.projects.none
    Empty(modifier = modifier) {
        EmptyHeader {
            EmptyMedia(variant = EmptyMediaVariant.Icon) { Icon(icon = Lucide.FolderOpen, contentDescription = null) }
            EmptyTitle(texts.title.text())
            EmptyDescription(texts.description.text())
        }
    }
}
