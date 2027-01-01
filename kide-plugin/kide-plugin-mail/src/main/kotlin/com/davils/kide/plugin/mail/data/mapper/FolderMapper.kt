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

package com.davils.kide.plugin.mail.data.mapper

import com.davils.kide.plugin.mail.data.dto.mail.FolderRecord
import com.davils.kide.plugin.mail.domain.model.mail.Folder
import com.davils.kide.plugin.mail.domain.model.mail.FolderNames
import com.davils.kide.plugin.mail.domain.model.mail.FolderRole
import com.davils.kiro.application.core.data.ToDomainMapper
import com.davils.kourier.imap.mailbox.ImapSpecialUse

internal class FolderMapper(private val account: String) : ToDomainMapper<FolderRecord, Folder> {
    override fun toDomain(dto: FolderRecord): Folder {
        val name = dto.info.name.value
        val parts = partsOf(dto)
        return Folder(
            account = account,
            name = name,
            label = parts.last(),
            depth = parts.size - 1,
            role = roleOf(dto),
            unread = dto.unread,
            delimiter = dto.info.delimiter?.toString(),
        )
    }

    fun toFolders(records: List<FolderRecord>): List<Folder> {
        val ranked = records.sortedWith(compareBy(::rankOf, { record -> partsOf(record).size }))
        val first = ranked.filter { record -> roleOf(record) != null }.distinctBy(::roleOf)
        val owners = first.map { record -> record.info.name.value }
        val folders = records.map(::toDomain)
        return folders.map { folder -> folder.takeIf { found -> found.name in owners } ?: folder.copy(role = null) }
    }

    private fun roleOf(record: FolderRecord): FolderRole? {
        val parts = partsOf(record)
        if (parts.size == 1 && isInbox(parts.first())) return FolderRole.Inbox
        val isNested = parts.size == 2 && isInbox(parts.first())
        val isMain = parts.size == 1 || isNested
        return ROLES[record.info.specialUse] ?: FolderNames.roleOf(parts.last()).takeIf { isMain }
    }

    private fun rankOf(record: FolderRecord): Int = when (record.info.specialUse) {
        null, ImapSpecialUse.Flagged -> BY_NAME

        ImapSpecialUse.All -> BY_LABEL

        ImapSpecialUse.Archive,
        ImapSpecialUse.Drafts,
        ImapSpecialUse.Junk,
        ImapSpecialUse.Sent,
        ImapSpecialUse.Trash,
        -> 0
    }

    private fun partsOf(record: FolderRecord): List<String> {
        val name = record.info.name.value
        return record.info.delimiter?.let { delimiter -> name.split(delimiter) } ?: listOf(name)
    }

    private fun isInbox(name: String): Boolean = name.equals(INBOX, ignoreCase = true)

    private companion object {
        const val INBOX: String = "INBOX"
        const val BY_LABEL: Int = 1
        const val BY_NAME: Int = 2
        val ROLES: Map<ImapSpecialUse?, FolderRole> = mapOf(
            ImapSpecialUse.All to FolderRole.Archive,
            ImapSpecialUse.Archive to FolderRole.Archive,
            ImapSpecialUse.Drafts to FolderRole.Drafts,
            ImapSpecialUse.Junk to FolderRole.Junk,
            ImapSpecialUse.Sent to FolderRole.Sent,
            ImapSpecialUse.Trash to FolderRole.Trash,
        )
    }
}
