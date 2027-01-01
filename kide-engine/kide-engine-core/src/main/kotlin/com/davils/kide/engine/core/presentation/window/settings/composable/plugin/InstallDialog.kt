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
import com.davils.kide.engine.core.domain.model.plugin.PluginCandidate
import com.davils.kide.engine.core.presentation.composable.PluginImage
import com.davils.kide.engine.core.presentation.window.settings.controller.plugin.PluginOffer
import com.davils.kide.engine.core.presentation.window.settings.controller.plugin.PluginsController
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kide.sdk.core.Capabilities
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.alert.Alert
import com.davils.kiro.ui.components.alert.AlertDescription
import com.davils.kiro.ui.components.alert.AlertVariant
import com.davils.kiro.ui.components.alertdialog.AlertDialog
import com.davils.kiro.ui.components.alertdialog.AlertDialogAction
import com.davils.kiro.ui.components.alertdialog.AlertDialogCancel
import com.davils.kiro.ui.components.alertdialog.AlertDialogDescription
import com.davils.kiro.ui.components.alertdialog.AlertDialogFooter
import com.davils.kiro.ui.components.alertdialog.AlertDialogHeader
import com.davils.kiro.ui.components.alertdialog.AlertDialogTitle
import com.davils.kiro.ui.components.field.Field
import com.davils.kiro.ui.components.field.FieldDescription
import com.davils.kiro.ui.components.field.FieldLabel
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.lucide.Info
import com.davils.kiro.ui.icons.lucide.Lucide

@Composable
internal fun InstallDialog(offer: PluginOffer?, controller: PluginsController) {
    AlertDialog(open = offer != null, onOpenChange = { controller.dismiss() }) {
        offer?.let { found -> Candidate(found.candidate) }
        AlertDialogFooter {
            val texts = EngineTexts.settings.plugins.offer
            val cancel = EngineTexts.settings.cancel
            val isTrusted = offer == null || offer.candidate.isTrusted
            val label = texts.install.takeIf { isTrusted } ?: texts.trust
            AlertDialogCancel(onClick = controller::dismiss) { Text(cancel.text()) }
            AlertDialogAction(onClick = controller::install) { Text(label.text()) }
        }
    }
}

@Composable
private fun Candidate(candidate: PluginCandidate) {
    val texts = EngineTexts.settings.plugins.offer
    AlertDialogHeader(media = { PluginImage(candidate.icon) }) {
        AlertDialogTitle(titleOf(candidate))
        AlertDialogDescription(candidate.description ?: texts.rights.text())
    }
    warningOf(candidate)?.let { warning ->
        Alert(variant = AlertVariant.Warning, icon = Lucide.Info) { AlertDescription(warning.text()) }
    }
    candidate.publisher?.let { (val name, val fingerprint) ->
        Detail(label = texts.publisher, hint = texts.fingerprint(fingerprint)) {
            Text(name)
        }
    }
    if (candidate.capabilities.isNotEmpty()) {
        Detail(label = texts.capabilities, hint = texts.rights) {
            candidate.capabilities.forEach { capability -> Text(nameOf(capability)) }
        }
    }
}

@Composable
private fun Detail(label: Message, hint: Message, content: @Composable () -> Unit) {
    Field {
        FieldLabel(label.text())
        content()
        FieldDescription(hint.text())
    }
}

@Composable
private fun titleOf(candidate: PluginCandidate): String {
    val texts = EngineTexts.settings.plugins.offer
    val message = candidate.installedVersion?.let { installed ->
        texts.replace(installed = installed, plugin = candidate.name, version = candidate.version)
    }
    val title = message ?: texts.title(plugin = candidate.name, version = candidate.version)
    return title.text()
}

private fun warningOf(candidate: PluginCandidate): Message? {
    val texts = EngineTexts.settings.plugins.offer
    val warnings = listOf(
        texts.withoutPublisher to (candidate.publisher == null),
        texts.otherPublisher to candidate.isOtherPublisher,
        texts.unknownPublisher to !candidate.isTrusted,
    )
    val found = warnings.firstOrNull { (_, isShown) -> isShown }
    return found?.first
}

@Composable
private fun nameOf(capability: String): String {
    val texts = EngineTexts.settings.plugins.capability
    val names = mapOf(
        Capabilities.FILES.name to texts.files,
        Capabilities.NETWORK.name to texts.network,
        Capabilities.PAGES.name to texts.pages,
        Capabilities.PROJECTS.name to texts.projects,
        Capabilities.SECRETS.name to texts.secrets,
    )
    return names[capability]?.text() ?: capability
}
