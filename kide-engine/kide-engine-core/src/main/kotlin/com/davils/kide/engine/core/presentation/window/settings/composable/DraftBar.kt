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

package com.davils.kide.engine.core.presentation.window.settings.composable

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.davils.kide.engine.core.presentation.window.settings.SettingsWindowState
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.ui.components.actionbar.ActionBar
import com.davils.kiro.ui.components.actionbar.actionBarStyle
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.button.ButtonVariant
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.translation.text

@Composable
internal fun DraftBar(
    state: SettingsWindowState,
    onApply: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val texts = EngineTexts.settings.draft
    val failure = EngineTexts.settings.failure.title
    val message = failure.takeIf { state.draft.isFailed } ?: texts.changed
    val said = message.text()
    val isReady = !state.isApplying
    ActionBar(
        open = state.draft.isChanged,
        onClose = {},
        modifier = modifier,
        style = actionBarStyle().copy(label = said),
    ) {
        content { Notice(said) }
        action(enabled = isReady) {
            Button(onClick = onReset, variant = ButtonVariant.Outline, enabled = isReady) { Text(texts.reset.text()) }
        }
        action(enabled = isReady) {
            Button(onClick = onApply, enabled = isReady) { Text(texts.apply.text()) }
        }
    }
}

@Composable
private fun Notice(text: String) {
    val spacing = Theme.current.spacing
    Text(
        text = text,
        modifier = Modifier
            .padding(horizontal = spacing(steps = 2f))
            .semantics { liveRegion = LiveRegionMode.Polite },
    )
}
