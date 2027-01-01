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

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private fun contentOf(text: String?, html: String?): MailContent = MailContent(
    key = MailKey(account = "ada", folder = "INBOX", validity = 1, uid = 2),
    subject = "Secret",
    from = null,
    to = emptyList(),
    cc = emptyList(),
    bcc = emptyList(),
    replyTo = emptyList(),
    sentAt = null,
    text = text,
    html = html,
    attachments = emptyList(),
    messageId = null,
    inReplyTo = null,
    references = emptyList(),
)

class MailContentTest : FunSpec({
    context("the readable text of a mail") {
        test("is its text part") {
            contentOf(text = "Hello", html = "<p>Other</p>").readable shouldBe "Hello"
        }

        test("is taken from the page when there is no text part") {
            val html = "<head><title>x</title></head><style>p{}</style><p>Hi &amp; bye</p><p>&lt;b&gt;</p>"
            contentOf(text = null, html = html).readable shouldBe "Hi & bye\n<b>"
        }

        test("is empty for an empty mail, and nothing of a mail stands in a log") {
            val content = contentOf(text = null, html = null)
            content.readable shouldBe ""
            "$content" shouldBe "MailContent(MailKey(2))"
        }
    }
})
