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

package com.davils.kide.plugin.mail.presentation.mailbox.list

import com.davils.kide.plugin.mail.domain.model.list.MailThread
import com.davils.kide.plugin.mail.domain.model.list.Period
import com.davils.kide.plugin.mail.domain.model.mail.MailSummary

internal sealed interface ListLine {
    val id: String

    class Header(val period: Period, val count: Int, val isCollapsed: Boolean) : ListLine {
        override val id: String get() = period.id
    }

    class Row(
        val mail: MailSummary,
        val thread: MailThread? = null,
        val isExpanded: Boolean = false,
        val isNested: Boolean = false,
    ) : ListLine {
        override val id: String get() = mail.key.id
    }
}
