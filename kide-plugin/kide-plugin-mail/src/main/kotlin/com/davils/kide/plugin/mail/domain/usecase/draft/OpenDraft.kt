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

package com.davils.kide.plugin.mail.domain.usecase.draft

import com.davils.kide.plugin.mail.data.repository.OutboxRepository
import com.davils.kide.plugin.mail.domain.model.draft.Draft
import com.davils.kide.plugin.mail.domain.model.mail.MailContent
import com.davils.kiro.application.core.domain.UseCase

internal class OpenDraft(private val outbox: OutboxRepository) : UseCase<MailContent, String> {
    override suspend fun invoke(input: MailContent): String = outbox.keep(
        Draft(
            account = input.key.account,
            to = input.to,
            cc = input.cc,
            bcc = input.bcc,
            subject = input.subject,
            text = input.readable,
            attachments = input.attachments,
            replyTo = input.inReplyTo,
            references = input.references,
            stored = input.key.takeIf { input.html == null },
        ),
    )
}
