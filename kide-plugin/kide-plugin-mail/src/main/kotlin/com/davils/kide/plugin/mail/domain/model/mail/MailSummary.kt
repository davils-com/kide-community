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

package com.davils.kide.plugin.mail.domain.model.mail

import com.davils.kiro.application.core.domain.DomainModel
import kotlin.time.Instant

internal data class MailSummary(
    val key: MailKey,
    val subject: String,
    val from: Person?,
    val to: List<Person>,
    val sentAt: Instant,
    val isRead: Boolean,
    val isFlagged: Boolean,
    val isAnswered: Boolean,
    val hasAttachments: Boolean,
    val messageId: String? = null,
    val inReplyTo: String? = null,
) : DomainModel {
    override fun toString(): String = "MailSummary($key)"
}
