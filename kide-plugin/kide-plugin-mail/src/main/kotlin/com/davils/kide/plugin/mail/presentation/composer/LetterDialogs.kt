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

package com.davils.kide.plugin.mail.presentation.composer

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import com.davils.kide.plugin.mail.presentation.composable.AskDialog
import com.davils.kide.plugin.mail.presentation.composable.Question
import com.davils.kide.plugin.mail.texts.MailTexts
import com.davils.kiro.ui.core.translation.text

@Composable
internal fun LetterDialogs(letters: Letters) {
    val state by letters.state.collectAsState()
    val texts = MailTexts.composer
    val discarding = Question(
        title = texts.discard.title,
        detail = texts.discard.detail.text(),
        confirm = texts.discard.confirm,
        isDestructive = true,
    )
    AskDialog(
        question = discarding,
        isOpen = state.discarding != null,
        onCancel = letters::keep,
        onConfirm = { state.discarding?.let(letters::discard) },
    )
    val closing = Question(
        title = texts.unsaved.title,
        detail = texts.unsaved.detail.text(),
        confirm = texts.close,
        isDestructive = true,
    )
    AskDialog(
        question = closing,
        isOpen = state.closing != null,
        onCancel = letters::keep,
        onConfirm = { state.closing?.let(letters::drop) },
    )
}

@Composable
internal fun isAnyUnsaved(letters: Letters): Boolean {
    val state by letters.state.collectAsState()
    val unsaved = state.open.map { composer ->
        key(composer.id) {
            val letter by composer.state.collectAsState()
            letter.isUnsaved
        }
    }
    return true in unsaved
}
