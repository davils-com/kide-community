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
import com.davils.kide.engine.core.domain.model.plugin.Refusal
import com.davils.kide.engine.core.domain.model.plugin.RefusalReason
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.translation.core.message.Message
import com.davils.kiro.ui.core.translation.text

@Composable
internal fun textOf(refusal: Refusal): String = messageOf(refusal).text()

internal fun messageOf(refusal: Refusal): Message {
    val texts = EngineTexts.settings.plugins.refusal
    val plugins = refusal.plugins.joinToString()
    val messages = mapOf(
        RefusalReason.Unreadable to texts.unreadable,
        RefusalReason.TooLarge to texts.tooLarge,
        RefusalReason.NoPlugin to texts.noPlugin,
        RefusalReason.Unsigned to texts.unsigned,
        RefusalReason.Altered to texts.altered,
        RefusalReason.Untrusted to texts.untrusted,
        RefusalReason.Blocked to texts.blocked,
        RefusalReason.Expired to texts.expired,
        RefusalReason.Incompatible to texts.incompatible,
        RefusalReason.Conflict to texts.conflict(plugins),
        RefusalReason.MissingPlugin to texts.missingPlugin(plugins),
        RefusalReason.StillNeeded to texts.stillNeeded(plugins),
        RefusalReason.Failed to texts.failed,
        RefusalReason.Crashed to texts.crashed,
        RefusalReason.NotSaved to texts.notSaved,
    )
    return messages.getValue(refusal.reason)
}
