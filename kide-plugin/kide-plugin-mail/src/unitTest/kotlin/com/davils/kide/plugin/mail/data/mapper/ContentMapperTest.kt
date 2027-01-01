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

import com.davils.kide.plugin.mail.domain.model.mail.Folder
import com.davils.kide.plugin.mail.domain.usecase.mail.LoadMailsInput
import com.davils.kide.plugin.mail.fixture.ADA
import com.davils.kide.plugin.mail.fixture.MemoryServers
import com.davils.kide.plugin.mail.fixture.withMail
import com.davils.kide.plugin.mail.presentation.mailbox.MailActions
import com.davils.kore.core.outcome.Outcome
import com.davils.kourier.imap.mailbox.ImapMailboxName
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import kotlinx.io.bytestring.encodeToByteString

private val PAGE: List<String> = listOf(
    "From: bob@example.com",
    "To: ada@example.com",
    "Date: Fri, 01 Jan 2027 10:00:00 +0000",
    "Message-ID: <one@example.com>",
    "References: <zero@example.com> <half@example.com>",
    "Subject: Picture",
    "MIME-Version: 1.0",
    """Content-Type: multipart/related; boundary="b"""",
    "",
    "--b",
    "Content-Type: text/html; charset=utf-8",
    "",
    """<p>Look</p><img src="cid:pic@example.com">""",
    "--b",
    "Content-Type: image/png",
    "Content-ID: <pic@example.com>",
    "Content-Disposition: inline",
    "Content-Transfer-Encoding: base64",
    "",
    "AAEC",
    "--b--",
)

class ContentMapperTest : FunSpec({
    context("a page with a picture of its own") {
        test("shows it without a request, and keeps the thread") {
            val servers = MemoryServers()
            val content = PAGE.joinToString("\r\n").encodeToByteString()
            val _ = servers.reader.mailbox(ImapMailboxName.INBOX).append(content)
            withMail(servers) {
                val actions = state.find<MailActions>()
                val inbox = Folder(account = ADA.id, name = "INBOX", label = "Inbox")
                val page = (actions.mails(LoadMailsInput(inbox)) as? Outcome.Success).shouldNotBeNull().value
                val mail = (actions.read(page.mails.first().key) as? Outcome.Success).shouldNotBeNull().value
                val html = mail.html.shouldNotBeNull()
                html shouldContain "data:image/png;base64,AAEC"
                html shouldNotContain "cid:"
                mail.references shouldBe listOf("zero@example.com", "half@example.com")
                mail.messageId shouldBe "one@example.com"
            }
        }
    }
})
