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

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performMouseInput
import com.davils.kide.plugin.mail.domain.model.account.Preferences
import com.davils.kide.plugin.mail.domain.model.list.Period
import com.davils.kide.plugin.mail.domain.model.mail.Folder
import com.davils.kide.plugin.mail.domain.model.mail.FolderRole
import com.davils.kide.plugin.mail.domain.model.mail.MailFilter
import com.davils.kide.plugin.mail.domain.model.mail.MailSummary
import com.davils.kide.plugin.mail.fixture.ADA
import com.davils.kide.plugin.mail.fixture.MemoryServers
import com.davils.kide.plugin.mail.fixture.askMenu
import com.davils.kide.plugin.mail.fixture.await
import com.davils.kide.plugin.mail.fixture.controllerOf
import com.davils.kide.plugin.mail.fixture.isShown
import com.davils.kide.plugin.mail.fixture.press
import com.davils.kide.plugin.mail.fixture.pressIcon
import com.davils.kide.plugin.mail.fixture.showing
import com.davils.kide.plugin.mail.fixture.started
import com.davils.kide.plugin.mail.fixture.summaryOf
import com.davils.kide.plugin.mail.fixture.withMail
import com.davils.kide.plugin.mail.presentation.mailbox.list.GroupHeader
import com.davils.kide.plugin.mail.presentation.mailbox.list.ListLine
import com.davils.kide.plugin.mail.presentation.mailbox.list.MailList
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days

private const val HELLO: String = "Hello"
private const val SECOND: String = "Second"
private const val TODAY: String = "Today"
private const val NARROW: Int = 640
private const val MEDIUM: Int = 1_000
private const val LONG: Int = 70

private fun threadOf(): List<MailSummary> {
    val now = Clock.System.now()
    val first = summaryOf(uid = 1, sentAt = now).copy(subject = "First", isRead = true, isFlagged = true)
    val second = summaryOf(uid = 2, sentAt = now, replyTo = "1").copy(subject = SECOND, isAnswered = true)
    val old = summaryOf(uid = 3, sentAt = now - LONG.days).copy(subject = "", hasAttachments = true)
    return listOf(first, second, old)
}

private val SENT: Folder = Folder(account = ADA.id, name = "Sent", label = "Sent", role = FolderRole.Sent)

@OptIn(ExperimentalTestApi::class)
class MailLooksTest : FunSpec({
    context("the list") {
        test("folds groups and conversations, and names the recipients in Sent") {
            withMail(MemoryServers()) {
                val controller = controllerOf(state)
                val states = controller.state
                val shown = MailState(accounts = listOf(ADA), folder = SENT, mails = threadOf(), total = 4)
                showing(page = { MailList(shown, controller) }) {
                    await(TODAY)
                    await("Ada (2)")
                    await("(No subject)")
                    pressIcon("Show conversation")
                    states.value.expanded.size shouldBe 1
                    press(TODAY)
                    states.value.collapsed shouldBe setOf(TODAY)
                }
                val open = shown.copy(expanded = setOf("1"))
                showing(page = { MailList(open, controller) }) {
                    await("First")
                    await(SECOND)
                    pressIcon("Hide conversation")
                }
                showing(page = { MailList(shown.copy(collapsed = setOf(TODAY)), controller) }) {
                    await("2")
                    isShown(SECOND) shouldBe false
                }
                val attached = shown.copy(filter = MailFilter.Attached, preferences = Preferences(isThreaded = false))
                showing(page = { MailList(attached, controller) }) {
                    await("Only mails loaded so far are searched for attachments.")
                    isShown(SECOND) shouldBe false
                }
            }
        }

        test("names every period") {
            val periods = mapOf(
                Period.Today to TODAY,
                Period.Yesterday to "Yesterday",
                Period.ThisWeek to "This week",
                Period.LastWeek to "Last week",
            )
            periods.forEach { (period, name) ->
                val header = ListLine.Header(period = period, count = 1, isCollapsed = false)
                showing(page = { GroupHeader(header) { } }) { await(name) }
            }
        }

        test("offers the same commands at a mail as above the list, at any width") {
            val servers = MemoryServers()
            servers.deliver { subject = HELLO }
            withMail(servers) {
                val controller = controllerOf(state)
                val states = controller.state
                started(controller) {
                    showing(page = { MailPage(controller) }, width = NARROW) {
                        press(HELLO)
                        waitUntil { states.value.content != null }
                        askMenu(HELLO)
                        press("Flag")
                        waitUntil { states.value.summary?.isFlagged == true }
                    }
                    showing(page = { MailPage(controller) }, width = MEDIUM) {
                        val row = onAllNodesWithText(HELLO).onFirst()
                        val _ = row.performMouseInput { moveTo(center) }
                        waitForIdle()
                        pressIcon("Remove flag")
                        waitUntil { states.value.summary?.isFlagged == false }
                        pressIcon("Reply all")
                        waitUntil { controller.letters.current != null }
                    }
                }
            }
        }
    }
})
