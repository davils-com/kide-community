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

package com.davils.kide.plugin.mail.presentation.mailbox

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import com.davils.kide.plugin.mail.domain.model.draft.DraftKind

private val SEND_KEY: MailKeyPress = MailKeyPress(key = Key.Enter, isPrimary = true)

private val PAGE_KEYS: List<Pair<MailKeyPress, (MailController) -> Unit>> = listOf(
    MailKeyPress(key = Key.N, isPrimary = true) to MailController::write,
    MailKeyPress(key = Key.R, isPrimary = true) to { controller -> controller.answer(DraftKind.Reply) },
    MailKeyPress(key = Key.R, isPrimary = true, isShift = true) to { controller ->
        controller.answer(DraftKind.ReplyAll)
    },
    MailKeyPress(key = Key.F, isPrimary = true) to { controller -> controller.answer(DraftKind.Forward) },
    MailKeyPress(key = Key.U, isPrimary = true) to { controller -> controller.commands.markRead(false) },
)

private val LIST_KEYS: List<Pair<MailKeyPress, (MailController) -> Unit>> = listOf(
    MailKeyPress(Key.DirectionDown) to { controller -> controller.picks.step(1) },
    MailKeyPress(Key.DirectionUp) to { controller -> controller.picks.step(-1) },
    MailKeyPress(Key.Delete) to { controller -> controller.commands.delete() },
    MailKeyPress(Key.Backspace) to { controller -> controller.commands.archive() },
    MailKeyPress(Key.Insert) to { controller ->
        controller.commands.toggleFlag()
    },
    MailKeyPress(Key.Q) to { controller -> controller.commands.markRead(true) },
    MailKeyPress(Key.U) to { controller -> controller.commands.markRead(false) },
    MailKeyPress(Key.Enter) to { controller ->
        controller.picks.edit()
    },
    MailKeyPress(key = Key.A, isPrimary = true) to { controller -> controller.picks.all() },
)

internal fun sendKey(event: KeyEvent, controller: MailController): Boolean {
    val composer = controller.letters.current ?: return false
    val isSending = SEND_KEY.matches(event)
    if (isSending) composer.send()
    return isSending
}

internal fun pageKey(event: KeyEvent, controller: MailController): Boolean {
    val isWriting = controller.letters.current != null
    return run(event, controller, PAGE_KEYS.take(1).takeIf { isWriting } ?: PAGE_KEYS)
}

internal fun listKey(event: KeyEvent, controller: MailController): Boolean = run(event, controller, LIST_KEYS)

private fun run(
    event: KeyEvent,
    controller: MailController,
    keys: List<Pair<MailKeyPress, (MailController) -> Unit>>,
): Boolean {
    val (_, action) = keys.firstOrNull { (press, _) -> press.matches(event) } ?: return false
    action(controller)
    return true
}
