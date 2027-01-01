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

import com.davils.kide.plugin.mail.domain.usecase.account.WatchAccounts
import com.davils.kide.plugin.mail.domain.usecase.contact.WatchContacts
import com.davils.kide.plugin.mail.domain.usecase.draft.DiscardDraft
import com.davils.kide.plugin.mail.domain.usecase.draft.FindDraft
import com.davils.kide.plugin.mail.domain.usecase.draft.SaveDraft
import com.davils.kide.plugin.mail.domain.usecase.draft.SendMail
import com.davils.kide.plugin.mail.domain.usecase.mail.EraseMail

internal class ComposerActions(
    val accounts: WatchAccounts,
    val contacts: WatchContacts,
    val find: FindDraft,
    val discard: DiscardDraft,
    val save: SaveDraft,
    val erase: EraseMail,
    val send: SendMail,
)
