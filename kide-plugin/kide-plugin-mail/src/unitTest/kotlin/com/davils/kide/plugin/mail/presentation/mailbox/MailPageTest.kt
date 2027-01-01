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

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import com.davils.kide.plugin.mail.domain.model.mail.MailFilter
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kide.plugin.mail.fixture.MemoryServers
import com.davils.kide.plugin.mail.fixture.MissingEngine
import com.davils.kide.plugin.mail.fixture.OpenedAddresses
import com.davils.kide.plugin.mail.fixture.await
import com.davils.kide.plugin.mail.fixture.controllerOf
import com.davils.kide.plugin.mail.fixture.isShown
import com.davils.kide.plugin.mail.fixture.press
import com.davils.kide.plugin.mail.fixture.pressIcon
import com.davils.kide.plugin.mail.fixture.showing
import com.davils.kide.plugin.mail.fixture.started
import com.davils.kide.plugin.mail.fixture.withMail
import com.davils.kiro.ui.transfer.testing.FilePickerMock
import com.davils.kourier.imap.mailbox.ImapMailboxName
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first
import kotlinx.io.bytestring.encodeToByteString
import java.util.concurrent.atomic.AtomicInteger

private const val MANY: Int = 51
private const val ANSWERS: Int = 4
private const val LINK: String = "https://example.com/plan"
private const val WORK: String = "Work"
private const val TRASH: String = "Trash"
private const val REMOVE: String = "Delete"
private const val WITH_FILE: String = "Files"

private val LETTER: List<String> = listOf(
    "From: Bob <bob@example.com>",
    "To: ada@example.com",
    "Date: Fri, 01 Jan 2027 10:00:00 +0000",
    "Subject: $WITH_FILE",
    "MIME-Version: 1.0",
    """Content-Type: multipart/mixed; boundary="b"""",
    "",
    "--b",
    "Content-Type: text/plain",
    "",
    "Take it",
    "--b",
    "Content-Type: text/plain",
    """Content-Disposition: attachment; filename="a.txt"""",
    "",
    "content",
    "--b--",
)

@OptIn(ExperimentalTestApi::class)
class MailPageTest : FunSpec({
    context("the page with the mails") {
        test("reads, marks, saves a file, and moves a mail") {
            val servers = MemoryServers()
            val letter = LETTER.joinToString("\r\n").encodeToByteString()
            val _ = servers.reader.mailbox(ImapMailboxName.INBOX).append(letter)
            val picker = FilePickerMock()
            withMail(servers) {
                val controller = controllerOf(state)
                val states = controller.state
                started(controller) {
                    showing(page = { MailPage(controller) }, picker = picker) {
                        press(WITH_FILE)
                        await("Mark as unread")
                        press("a.txt")
                        waitUntil { picker.saved.isNotEmpty() }
                        val saved = picker.saved["a.txt"].shouldNotBeNull()
                        saved.decodeToString().trim() shouldBe "content"
                        press("Flag")
                        waitUntil { states.value.summary?.isFlagged == true }
                        press("Remove flag")
                        press("Mark as unread")
                        await("Mark as read")
                        listOf("Reply", "Reply all", "Forward", "New mail").forEach { action ->
                            press(action)
                            controller.letters.show(null)
                            waitForIdle()
                        }
                        val letters = controller.letters.state
                        waitUntil { letters.value.open.size == ANSWERS }
                        pressIcon("More actions")
                        press("Edit account")
                        press("Move")
                        val entries = onAllNodesWithText(WORK)
                        waitUntil { entries.fetchSemanticsNodes().size == 2 }
                        val _ = entries.onLast().performClick()
                        await("No mails")
                    }
                }
                servers.count(WORK) shouldBe 1
            }
        }

        test("asks before a mail is gone for good") {
            val servers = MemoryServers()
            servers.deliver(folder = TRASH) { subject = "Old" }
            withMail(servers) {
                val controller = controllerOf(state)
                val states = controller.state
                started(controller) {
                    showing(page = { MailPage(controller) }) {
                        press(TRASH)
                        press("Old")
                        press(REMOVE)
                        press("Cancel")
                        states.value.isErasing shouldBe false
                        press(REMOVE)
                        press("Delete for good")
                        await("No mails")
                    }
                }
                servers.count(TRASH) shouldBe 0
            }
        }

        test("searches with Enter, loads more, and filters") {
            val servers = MemoryServers()
            repeat(MANY) { index -> servers.deliver { subject = "Mail $index" } }
            withMail(servers) {
                val controller = controllerOf(state)
                val states = controller.state
                started(controller) {
                    showing(page = { MailPage(controller) }) {
                        await("Mail ${MANY - 1}")
                        controller.loadMore()
                        controller.state.first { found -> found.mails.size == MANY }
                        val search = onNode(hasSetTextAction())
                        search.performTextInput("Mail 7")
                        search.performKeyInput { pressKey(Key.Enter) }
                        controller.state.first { found -> found.mails.size == 1 }
                        press("Filter")
                        press("Unread")
                        controller.state.first { found -> found.filter == MailFilter.Unread }
                        press("Group conversations")
                        waitUntil { !states.value.preferences.isThreaded }
                        controller.filter(MailFilter.Attached)
                        pressIcon("Refresh")
                    }
                }
            }
        }

        test("says what went wrong") {
            val servers = MemoryServers()
            servers.deliver { subject = "Gone" }
            withMail(servers) {
                val controller = controllerOf(state)
                started(controller) {
                    val shown = controller.state.first { found -> found.mails.isNotEmpty() && !found.isLoading }
                    val lost = shown.mails.first()
                    controller.picks.open(lost.copy(key = lost.key.copy(uid = MANY.toLong())))
                    controller.state.first { found -> found.problem == Problem.Gone }.isReading shouldBe false
                    showing(page = { MailPage(controller) }) { await("This is no longer there.") }
                    val nowhere = lost.key.copy(folder = "Nowhere")
                    controller.picks.toggle(lost.copy(key = nowhere))
                    controller.commands.flag(true)
                    controller.choose(shown.folder.shouldNotBeNull().copy(name = "Nowhere"))
                    controller.state.first { found -> found.problem != null && found.mails.isEmpty() }
                }
            }
        }

        test("asks for an account while there is none") {
            withMail(servers = MemoryServers(), accounts = emptyList()) {
                val controller = controllerOf(state)
                started(controller) { showing(page = { MailPage(controller) }) { press("Add account") } }
            }
        }
    }

    context("the page of a mail") {
        test("shows its text without an engine, and covers it for a question") {
            val servers = MemoryServers()
            servers.deliver {
                text = "Plain"
                html = "<p>Styled</p>"
            }
            withMail(servers) {
                val controller = controllerOf(state)
                started(controller) {
                    val shown = controller.state.first { found -> found.mails.isNotEmpty() }
                    controller.picks.open(shown.mails.first())
                    val open = controller.state.first { found -> found.content != null }
                    val content = open.content.shouldNotBeNull()
                    content.html.shouldNotBeNull()
                    showing(page = { MailBody(content = content, isCovered = false, engine = MissingEngine) }) {
                        waitUntil { isShown(content.readable) }
                    }
                }
            }
        }

        test("opens a link only after a yes") {
            val browser = OpenedAddresses()
            val closed = AtomicInteger()
            showing(page = { LinkDialog(LINK) { val _ = closed.incrementAndGet() } }, browser = browser) {
                await(LINK)
                press("Cancel")
                browser.addresses shouldBe emptyList()
                press("Open")
                browser.addresses shouldBe listOf(LINK)
                closed.get() shouldBe 2
            }
        }
    }
})
