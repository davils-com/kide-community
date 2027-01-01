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

import com.davils.kide.plugin.mail.domain.model.mail.MailKey
import com.davils.kide.plugin.mail.domain.model.mail.MailMark
import com.davils.kide.plugin.mail.domain.model.mail.MailSummary

internal fun MailState.marked(keys: Set<MailKey>, mark: MailMark, isSet: Boolean): MailState {
    val changed = mails.map { mail -> mail.takeUnless { found -> found.key in keys } ?: mail.marked(mark, isSet) }
    return copy(mails = changed)
}

private fun MailSummary.marked(mark: MailMark, isSet: Boolean): MailSummary = when (mark) {
    MailMark.Read -> copy(isRead = isSet)
    MailMark.Flagged -> copy(isFlagged = isSet)
    MailMark.Answered -> copy(isAnswered = isSet)
}
