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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.semantics.contentDescription
import com.davils.kide.engine.core.presentation.composable.frame.PageHeading
import com.davils.kide.engine.core.presentation.composable.frame.pageFrame
import com.davils.kide.engine.core.presentation.composable.slot.SectionSlot
import com.davils.kide.engine.core.presentation.composable.slot.rememberPageLink
import com.davils.kide.engine.core.presentation.window.start.composable.project.ProblemAlert
import com.davils.kide.engine.core.presentation.window.start.composable.project.messageOf
import com.davils.kide.engine.core.presentation.window.start.composable.project.onSubmit
import com.davils.kide.engine.core.presentation.window.start.composable.project.rememberDirectoryChoice
import com.davils.kide.engine.core.presentation.window.start.controller.project.NewProjectController
import com.davils.kide.engine.core.presentation.window.start.controller.project.NewProjectState
import com.davils.kide.engine.core.presentation.window.start.slot.PluginNewProjectPage
import com.davils.kide.engine.core.presentation.window.start.slot.sharedOf
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kide.sdk.core.slot.PageScope
import com.davils.kide.sdk.core.slot.Slots
import com.davils.kiro.application.addon.navigation.widget.IconResolver
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldDescription
import com.davils.kiro.ui.components.field.FieldError
import com.davils.kiro.ui.components.field.FieldGroup
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.inputgroup.InputGroup
import com.davils.kiro.ui.components.inputgroup.InputGroupAlign
import com.davils.kiro.ui.components.inputgroup.InputGroupButton
import com.davils.kiro.ui.components.radiogroup.RadioGroup
import com.davils.kiro.ui.components.radiogroup.RadioGroupCard
import com.davils.kiro.ui.components.radiogroup.RadioGroupScope
import com.davils.kiro.ui.components.scrollarea.ScrollArea
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.Icon
import com.davils.kiro.ui.icons.IconGraphic
import com.davils.kiro.ui.icons.lucide.Folder
import com.davils.kiro.ui.icons.lucide.FolderOpen
import com.davils.kiro.ui.icons.lucide.Lucide

private const val EMPTY: String = ""

@Composable
internal fun NewProjectPage(controller: NewProjectController) {
    val create = EngineTexts.start.creation.create
    val state by controller.state.collectAsState()
    val link = rememberPageLink(controller, ::sharedOf)
    val spacing = Theme.current.spacing
    Column(
        modifier = Modifier.fillMaxSize().padding(vertical = spacing(steps = 8f)),
        verticalArrangement = Arrangement.spacedBy(spacing(steps = 5f)),
    ) {
        PageHeading(title = EngineTexts.start.creation.title, modifier = pageFrame())
        ScrollArea(modifier = Modifier.weight(1f).fillMaxWidth()) {
            FieldGroup(modifier = pageFrame().padding(vertical = spacing(steps = 1f))) {
                state.failure?.let { problem -> ProblemAlert(problem) }
                NameField(state = state, controller = controller)
                LocationField(state = state, controller = controller)
                KindField(state = state, onChoose = controller::choose)
                SectionSlot(Slots.NewProject.Section) { access ->
                    PageScope(PluginNewProjectPage(link = link, access = access, controller = controller))
                }
            }
        }
        Row(
            modifier = pageFrame(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Button(onClick = controller::leave, variant = ButtonVariant.Ghost, enabled = !state.isBusy) {
                Text(EngineTexts.settings.cancel.text())
            }
            Button(onClick = controller::create, enabled = !state.isBusy) {
                Text(create.text())
            }
        }
    }
}

@Composable
private fun NameField(state: NewProjectState, controller: NewProjectController) {
    val focus = remember { FocusRequester() }
    val problem = state.nameProblem
    val texts = EngineTexts.start.creation
    LaunchedEffect(focus) { val _ = focus.requestFocus() }
    Field(isInvalid = problem != null, isDisabled = state.isBusy) {
        FieldLabel(texts.name.text())
        Input(
            value = state.project.name,
            onValueChange = controller::rename,
            modifier = Modifier.focusRequester(focus).onSubmit(controller::create),
        )
        problem?.let { found -> FieldError(listOf(messageOf(found).text())) }
    }
}

@Composable
private fun LocationField(state: NewProjectState, controller: NewProjectController) {
    val texts = EngineTexts.start.creation
    val problem = state.locationProblem
    val label = texts.location.text()
    val title = texts.choose.text()
    val choose = rememberDirectoryChoice(
        title = title,
        start = state.project.location,
        onChoose = controller::relocate,
        onUnavailable = {},
    )
    Field(isInvalid = problem != null, isDisabled = state.isBusy) {
        FieldLabel(label)
        InputGroup(
            modifier = Modifier.onSubmit(controller::create),
            enabled = !state.isBusy,
            isInvalid = problem != null,
        ) {
            input(value = state.project.location, onValueChange = controller::relocate)
            addon(align = InputGroupAlign.InlineEnd) {
                InputGroupButton(onClick = choose, enabled = !state.isBusy) {
                    Icon(icon = Lucide.FolderOpen, contentDescription = title)
                }
            }
        }
        problem?.let { found -> FieldError(listOf(messageOf(found).text())) }
        state.plan.path?.let { path -> FieldDescription(texts.place(path).text()) }
    }
}

@Composable
private fun KindField(state: NewProjectState, onChoose: (String?) -> Unit) {
    val texts = EngineTexts.start.creation.kind
    Field(isDisabled = state.isBusy) {
        FieldLabel(texts.label.text())
        RadioGroup(
            selected = state.kind?.id ?: EMPTY,
            onSelectedChange = { id -> onChoose(id.ifEmpty { null }) },
            enabled = !state.isBusy,
        ) {
            KindCard(id = EMPTY, title = texts.empty, description = texts.emptyHint, icon = Lucide.Folder)
            state.kinds.forEach { kind ->
                key(kind.id) {
                    KindCard(
                        id = kind.id,
                        title = kind.title,
                        description = kind.description,
                        icon = IconResolver.Lucide.resolve(kind.icon) ?: Lucide.Folder,
                    )
                }
            }
        }
    }
}

@Composable
private fun RadioGroupScope<String>.KindCard(id: String, title: Message, description: Message?, icon: IconGraphic) {
    RadioGroupCard(
        value = id,
        title = title.text(),
        modifier = Modifier.fillMaxWidth(),
        description = description?.text(),
        orientation = Orientation.Horizontal,
        media = { Icon(icon = icon, contentDescription = null) },
    )
}
