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

import com.davils.kide.plugin.mail.domain.usecase.account.WatchAccounts
import com.davils.kide.plugin.mail.domain.usecase.folder.LoadFolders
import com.davils.kide.plugin.mail.domain.usecase.mail.ArchiveMail
import com.davils.kide.plugin.mail.domain.usecase.mail.EraseMail
import com.davils.kide.plugin.mail.domain.usecase.mail.LoadMails
import com.davils.kide.plugin.mail.domain.usecase.mail.MarkMail
import com.davils.kide.plugin.mail.domain.usecase.mail.MoveMail
import com.davils.kide.plugin.mail.domain.usecase.mail.ReadMail
import com.davils.kide.plugin.mail.domain.usecase.mail.WatchActivity

internal class MailActions(
    val accounts: WatchAccounts,
    val activity: WatchActivity,
    val folders: LoadFolders,
    val mails: LoadMails,
    val read: ReadMail,
    val mark: MarkMail,
    val move: MoveMail,
    val archive: ArchiveMail,
    val erase: EraseMail,
    val drafts: DraftActions,
)
