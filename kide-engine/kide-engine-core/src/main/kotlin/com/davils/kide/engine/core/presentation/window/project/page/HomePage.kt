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

package com.davils.kide.engine.core.presentation.window.project.page

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import com.davils.kide.engine.core.domain.model.project.Project
import com.davils.kide.engine.core.presentation.composable.frame.PageColumn
import com.davils.kide.engine.core.presentation.composable.slot.ActionSlot
import com.davils.kide.engine.core.presentation.composable.slot.SectionArea
import com.davils.kide.engine.core.presentation.composable.slot.rememberPageLink
import com.davils.kide.engine.core.presentation.window.project.composable.LocalHasPages
import com.davils.kide.engine.core.presentation.window.project.controller.home.HomeController
import com.davils.kide.engine.core.presentation.window.project.slot.PluginHomePage
import com.davils.kide.engine.core.presentation.window.project.slot.sharedOf
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kide.sdk.core.page.PageAccess
import com.davils.kide.sdk.core.slot.PageScope
import com.davils.kide.sdk.core.slot.Slots
import com.davils.kiro.ui.components.empty.Empty
import com.davils.kiro.ui.components.empty.EmptyDescription
import com.davils.kiro.ui.components.empty.EmptyHeader
import com.davils.kiro.ui.components.empty.EmptyMedia
import com.davils.kiro.ui.components.empty.EmptyMediaVariant
import com.davils.kiro.ui.components.empty.EmptyTitle
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.lucide.Folder
import com.davils.kiro.ui.icons.lucide.Lucide

@Composable
internal fun HomePage(controller: HomeController) {
    val state by controller.state.collectAsState()
    state.project?.let { project -> Home(project = project, controller = controller) }
}

@Composable
private fun Home(project: Project, controller: HomeController) {
    val link = rememberPageLink(controller) { state -> sharedOf(state.project ?: project) }
    val pageOf = { access: PageAccess -> PluginHomePage(link = link, access = access, controller = controller) }
    PageColumn(modifier = Modifier.fillMaxSize(), alignment = Alignment.End) {
        ActionSlot(Slots.Home.Toolbar) { access -> PageScope(pageOf(access)) }
        Greeting(project = project, modifier = Modifier.weight(1f).fillMaxWidth())
        SectionArea(Slots.Home.Section) { access -> PageScope(pageOf(access)) }
    }
}

@Composable
private fun Greeting(project: Project, modifier: Modifier = Modifier) {
    val texts = EngineTexts.project
    val hint = texts.choose.takeIf { LocalHasPages.current } ?: texts.hint
    (val name, val path) = project
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Empty {
            EmptyHeader {
                EmptyMedia(variant = EmptyMediaVariant.Icon) { Icon(icon = Lucide.Folder, contentDescription = null) }
                EmptyTitle(name)
                EmptyDescription(path)
                EmptyDescription(hint.text())
            }
        }
    }
}
