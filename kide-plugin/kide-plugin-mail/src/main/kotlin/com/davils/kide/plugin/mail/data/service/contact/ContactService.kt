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

package com.davils.kide.plugin.mail.data.service.contact

import com.davils.kide.plugin.mail.data.dto.account.ContactRecord
import com.davils.kide.plugin.mail.data.dto.account.MailSettings
import com.davils.kide.plugin.mail.data.dto.mail.MailFault
import com.davils.kide.plugin.mail.data.source.ContactSource
import com.davils.kide.plugin.mail.infrastructure.isSaved
import com.davils.kiro.application.core.data.Service
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.asLiveValue
import com.davils.kiro.application.core.domain.map
import com.davils.konfig.store.Config

internal class ContactService(private val config: Config<MailSettings>) : Service, ContactSource {
    override val contacts: LiveValue<List<ContactRecord>> =
        config.value.asLiveValue().map { settings -> settings.contacts }

    override suspend fun change(edit: (List<ContactRecord>) -> List<ContactRecord>): MailFault? {
        val result = config.update { settings -> settings.copy(contacts = edit(settings.contacts)) }
        return MailFault.Unsaved.takeUnless { result.isSaved }
    }
}
