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
import com.davils.kide.plugin.mail.domain.model.mail.FolderRole
import com.davils.kourier.imap.mailbox.ImapMailboxInfo
import com.davils.kourier.imap.mailbox.ImapMailboxName
import com.davils.kourier.imap.mailbox.ImapSpecialUse
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private fun folderOf(name: String, use: ImapSpecialUse? = null, delimiter: Char? = '/'): Folder {
    val info = ImapMailboxInfo(
        name = ImapMailboxName(name),
        delimiter = delimiter,
        specialUse = use,
        isSelectable = true,
        hasChildren = null,
    )
    return FolderMapper("ada").toDomain(FolderRecord(info = info, unread = 0))
}

class FolderMapperTest : FunSpec({
    context("a folder of a server") {
        test("stands below its parent under its own name") {
            val folder = folderOf("Work/Plans/May")
            folder.label shouldBe "May"
            folder.depth shouldBe 2
            folderOf(name = "Work/Plans", delimiter = null).depth shouldBe 0
        }

        test("has the role the server names, or the one its name tells") {
            folderOf("inbox").role shouldBe FolderRole.Inbox
            folderOf(name = "Gesendet", use = ImapSpecialUse.Sent).role shouldBe FolderRole.Sent
            folderOf("Trash").role shouldBe FolderRole.Trash
            folderOf("Work").role shouldBe null
        }
    }
})
