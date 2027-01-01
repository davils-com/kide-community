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

import com.davils.kide.plugin.mail.domain.model.account.Account
import com.davils.kide.plugin.mail.domain.model.account.Preferences
import com.davils.kide.plugin.mail.domain.model.mail.Folder
import com.davils.kide.plugin.mail.domain.model.mail.FolderRole
import com.davils.kide.plugin.mail.domain.model.mail.MailContent
import com.davils.kide.plugin.mail.domain.model.mail.MailFilter
import com.davils.kide.plugin.mail.domain.model.mail.MailSummary
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kide.plugin.mail.domain.model.mail.isShared
import com.davils.kiro.application.core.controller.ControllerState

internal data class MailState(
    val accounts: List<Account> = emptyList(),
    val folders: Map<String, List<Folder>> = emptyMap(),
    val folder: Folder? = null,
    val mails: List<MailSummary> = emptyList(),
    val total: Int = 0,
    val query: String = "",
    val filter: MailFilter = MailFilter.All,
    val preferences: Preferences = Preferences(),
    val collapsed: Set<String> = emptySet(),
    val expanded: Set<String> = emptySet(),
    val pick: MailPick = MailPick(),
    val content: MailContent? = null,
    val problem: Problem? = null,
    val isLoading: Boolean = false,
    val isReading: Boolean = false,
    val isErasing: Boolean = false,
    val isShowingContacts: Boolean = false,
) : ControllerState {
    val hasMore: Boolean get() = mails.size < total
    val picked: List<MailSummary> get() = mails.filter { mail -> mail.key in pick.keys }
    val summary: MailSummary? get() = picked.singleOrNull()
    val isUnified: Boolean get() = accounts.size > 1 && preferences.isUnified
    val owner: String?
        get() {
            val owners = pick.keys.map { key -> key.account }.distinct()
            return folder?.takeUnless(Folder::isShared)?.account ?: owners.singleOrNull()
        }
    val targets: List<Folder> get() = folders[owner].orEmpty().filter { found -> found.name != folder?.name }
    val isWritten: Boolean get() = folder?.role == FolderRole.Drafts || folder?.role == FolderRole.Sent

    override fun toString(): String = "MailState(mails=${mails.size}, problem=${problem ?: "none"})"
}
