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

package com.davils.kide.engine.core.presentation.window.settings.composable.plugin

import androidx.compose.runtime.Composable
import com.davils.kide.engine.core.domain.model.plugin.InstalledPlugin
import com.davils.kide.engine.core.presentation.composable.PluginImage
import com.davils.kide.engine.core.presentation.window.settings.controller.plugin.PluginsController
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.ui.components.alertdialog.AlertDialog
import com.davils.kiro.ui.components.alertdialog.AlertDialogAction
import com.davils.kiro.ui.components.alertdialog.AlertDialogCancel
import com.davils.kiro.ui.components.alertdialog.AlertDialogDescription
import com.davils.kiro.ui.components.alertdialog.AlertDialogFooter
import com.davils.kiro.ui.components.alertdialog.AlertDialogHeader
import com.davils.kiro.ui.components.alertdialog.AlertDialogTitle
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.translation.text

@Composable
internal fun RemoveDialog(plugin: InstalledPlugin?, controller: PluginsController) {
    val texts = EngineTexts.settings.plugins
    AlertDialog(open = plugin != null, onOpenChange = { controller.dismiss() }) {
        plugin?.let { (val name, val icon) ->
            AlertDialogHeader(media = { PluginImage(icon) }) {
                AlertDialogTitle(texts.leaving.title(name).text())
                AlertDialogDescription(texts.leaving.description.text())
            }
        }
        AlertDialogFooter {
            AlertDialogCancel(onClick = controller::dismiss) { Text(EngineTexts.settings.cancel.text()) }
            AlertDialogAction(
                onClick = { controller.uninstall(isErasing = true) },
                variant = ButtonVariant.Destructive,
            ) { Text(texts.leaving.erase.text()) }
            AlertDialogAction(onClick = { controller.uninstall(isErasing = false) }) { Text(texts.leaving.keep.text()) }
        }
    }
}
