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

package com.davils.kide.engine.core.presentation.window.settings.composable.form

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.LocalBringIntoViewSpec
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kide.engine.core.presentation.window.settings.composable.search.rememberArrival
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.components.alert.Alert
import com.davils.kiro.ui.components.alert.AlertDescription
import com.davils.kiro.ui.components.alert.AlertTitle
import com.davils.kiro.ui.components.alert.AlertVariant
import com.davils.kiro.ui.components.field.FieldGroup
import com.davils.kiro.ui.components.field.fieldStyle
import com.davils.kiro.ui.components.scrollarea.ScrollArea
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.icons.lucide.Info
import com.davils.kiro.ui.icons.lucide.Lucide

private val WIDEST: Dp = 560.dp

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun SettingsForm(
    title: Message,
    isFailed: Boolean,
    modifier: Modifier = Modifier,
    image: @Composable () -> Unit = {},
    content: @Composable () -> Unit,
) {
    val theme = Theme.current
    val size = theme.typography.scale.xl2
    val legend = fieldStyle().legendStyle
    val heading = legend.copy(fontSize = size.fontSize, lineHeight = size.lineHeight)
    val inset = LocalPageInset.current
    val spec = ClearOfInset(with(LocalDensity.current) { inset.toPx() })
    CompositionLocalProvider(LocalBringIntoViewSpec provides spec) {
        ScrollArea(modifier = modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .padding(theme.spacing(steps = 8f))
                    .padding(bottom = inset)
                    .widthIn(max = WIDEST),
                verticalArrangement = Arrangement.spacedBy(theme.spacing(steps = 6f)),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(theme.spacing(steps = 3f)),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    image()
                    Text(text = title.text(), modifier = Modifier.semantics { heading() }, style = heading)
                }
                if (isFailed) FailureAlert()
                FieldGroup(modifier = rememberArrival(title)) { content() }
            }
        }
    }
}

@Composable
private fun FailureAlert() {
    val texts = EngineTexts.settings.failure
    Alert(variant = AlertVariant.Destructive, icon = Lucide.Info) {
        AlertTitle(texts.title.text())
        AlertDescription(texts.description.text())
    }
}
