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

package com.davils.kide.plugin.mail.domain.model.draft

import com.davils.kide.plugin.mail.domain.model.mail.Attachment
import com.davils.kide.plugin.mail.domain.model.mail.MailKey
import com.davils.kide.plugin.mail.domain.model.mail.Person
import com.davils.kiro.application.core.domain.DomainModel

internal data class Draft(
    val account: String,
    val to: List<Person> = emptyList(),
    val cc: List<Person> = emptyList(),
    val bcc: List<Person> = emptyList(),
    val subject: String = "",
    val text: String = "",
    val attachments: List<Attachment> = emptyList(),
    val messageId: String? = null,
    val answered: MailKey? = null,
    val replyTo: String? = null,
    val references: List<String> = emptyList(),
    val stored: MailKey? = null,
) : DomainModel {
    val recipients: List<Person> get() = to + cc + bcc

    override fun toString(): String = "Draft(recipients=${recipients.size})"
}

internal fun Draft.addressed(): Draft = copy(
    to = to.filter(Person::isValid),
    cc = cc.filter(Person::isValid),
    bcc = bcc.filter(Person::isValid),
)
