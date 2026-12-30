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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import com.davils.kide.engine.core.presentation.window.start.controller.project.ProjectsController
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.ui.components.alertdialog.AlertDialog
import com.davils.kiro.ui.components.alertdialog.AlertDialogAction
import com.davils.kiro.ui.components.alertdialog.AlertDialogCancel
import com.davils.kiro.ui.components.alertdialog.AlertDialogDescription
import com.davils.kiro.ui.components.alertdialog.AlertDialogFooter
import com.davils.kiro.ui.components.alertdialog.AlertDialogHeader
import com.davils.kiro.ui.components.alertdialog.AlertDialogTitle
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.input.Input
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.translation.text

@Composable
internal fun PathDialog(path: String?, controller: ProjectsController) {
    val texts = EngineTexts.start.projects
    AlertDialog(open = path != null, onOpenChange = { controller.dismiss() }) {
        AlertDialogHeader {
            AlertDialogTitle(texts.path.title.text())
            AlertDialogDescription(texts.path.description.text())
        }
        PathField(path = path.orEmpty(), controller = controller)
        AlertDialogFooter {
            AlertDialogCancel(onClick = controller::dismiss) { Text(EngineTexts.settings.cancel.text()) }
            AlertDialogAction(onClick = { controller.open(path.orEmpty()) }) { Text(texts.open.text()) }
        }
    }
}

@Composable
private fun PathField(path: String, controller: ProjectsController) {
    val focus = remember { FocusRequester() }
    val label = EngineTexts.start.projects.path.label
    LaunchedEffect(focus) { val _ = focus.requestFocus() }
    Field {
        FieldLabel(label.text())
        Input(
            value = path,
            onValueChange = controller::type,
            modifier = Modifier.focusRequester(focus).onSubmit { controller.open(path) },
        )
    }
}
