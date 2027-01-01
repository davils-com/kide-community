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
import com.davils.kide.plugin.mail.data.dto.account.ReadingRecord
import com.davils.kide.plugin.mail.domain.model.account.Account
import com.davils.kide.plugin.mail.domain.model.account.ReadMoment
import com.davils.kide.plugin.mail.domain.model.draft.DraftKind
import com.davils.kide.plugin.mail.domain.model.mail.MailSummary
import com.davils.kide.plugin.mail.domain.model.mail.Person
import com.davils.kide.plugin.mail.domain.model.mail.SHARED_INBOX
import com.davils.kide.plugin.mail.domain.model.mail.isShared
import com.davils.kide.plugin.mail.fixture.ADA
import com.davils.kide.plugin.mail.fixture.MemoryServers
import com.davils.kide.plugin.mail.fixture.await
import com.davils.kide.plugin.mail.fixture.controllerOf
import com.davils.kide.plugin.mail.fixture.prefer
import com.davils.kide.plugin.mail.fixture.press
import com.davils.kide.plugin.mail.fixture.showing
import com.davils.kide.plugin.mail.fixture.started
import com.davils.kide.plugin.mail.fixture.withMail
import com.davils.kide.plugin.mail.presentation.account.AccountActions
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first
import kotlin.time.Duration.Companion.seconds

private const val MANY: Int = 60
private const val TRASH: String = "Trash"
private const val FIRST: String = "For Ada"
private const val SECOND: String = "For Eve"

private val EVE: Account = ADA.copy(id = "eve", person = Person("eve@example.com"))
private val BOTH: List<Account> = listOf(ADA, EVE)

private suspend fun serversOf(eve: MemoryServers): MemoryServers {
    val servers = MemoryServers(others = mapOf(EVE.id to eve))
    servers.deliver { subject = FIRST }
    eve.deliver {
        subject = SECOND
        messageId = "eve@example.com"
    }
    return servers
}

private suspend fun MailController.both(): MailState =
    state.first { found -> found.mails.size == 2 && found.folders.size == 2 && !found.isLoading }

@OptIn(ExperimentalTestApi::class)
class SharedInboxTest : FunSpec({
    context("the inbox of all accounts") {
        test("opens first, marks and deletes at the account of each mail") {
            val eve = MemoryServers()
            val servers = serversOf(eve)
            withMail(servers = servers, accounts = BOTH) {
                val controller = controllerOf(state)
                started(controller) {
                    val shown = controller.both()
                    shown.folder shouldBe SHARED_INBOX
                    shown.mails.map(MailSummary::subject).toSet() shouldBe setOf(FIRST, SECOND)
                    controller.picks.all()
                    val picked = controller.state.first { found -> found.pick.keys.size == 2 }
                    picked.targets shouldBe emptyList()
                    controller.commands.flag(true)
                    controller.state.first { found -> found.mails.all(MailSummary::isFlagged) }
                    controller.commands.delete()
                    controller.state.first { found -> found.mails.isEmpty() }
                    servers.count(TRASH) shouldBe 1
                    eve.count(TRASH) shouldBe 1
                }
            }
        }

        test("loads every mail of every account once") {
            val eve = MemoryServers()
            repeat(MANY) { eve.deliver() }
            withMail(servers = serversOf(eve), accounts = BOTH) {
                val controller = controllerOf(state)
                started(controller) {
                    controller.state.first { found -> found.mails.isNotEmpty() && !found.isLoading }
                    val states = controller.state
                    eventually(10.seconds) {
                        controller.loadMore()
                        states.value.mails.size shouldBe MANY + 2
                    }
                }
            }
        }

        test("gives way to the first inbox when the person does not want it") {
            withMail(servers = serversOf(MemoryServers()), accounts = BOTH) {
                val controller = controllerOf(state)
                started(controller) {
                    controller.both()
                    prefer(state) { settings -> settings.copy(isUnified = false) }
                    val own = controller.state.first { found -> found.folder?.isShared == false }
                    own.folder.shouldNotBeNull().account shouldBe ADA.id
                }
            }
        }

        test("follows when an account goes, and writes from the default one") {
            withMail(servers = serversOf(MemoryServers()), accounts = BOTH) {
                val accounts = state.find<AccountActions>()
                accounts.prefer(EVE.id) shouldBe null
                val controller = controllerOf(state)
                started(controller) {
                    controller.both().accounts.first() shouldBe EVE
                    controller.write()
                    eventually(5.seconds) {
                        val composer = controller.letters.current.shouldNotBeNull()
                        composer.state.value.draft.account shouldBe EVE.id
                    }
                    accounts.remove(EVE.id) shouldBe null
                    controller.state.first { found -> found.folder?.account == ADA.id }
                }
            }
        }

        test("stands above the accounts and names the account of a mail") {
            withMail(servers = serversOf(MemoryServers()), accounts = BOTH) {
                val controller = controllerOf(state)
                started(controller) {
                    controller.both()
                    showing(page = { MailPage(controller) }) {
                        press("All inboxes")
                        await(SECOND)
                        await(EVE.label)
                    }
                }
            }
        }
    }

    context("the preferences") {
        test("leave a mail unread, show no next one, and keep quote and signature out of an answer") {
            val servers = MemoryServers()
            repeat(2) { servers.deliver() }
            withMail(servers = servers, accounts = listOf(ADA.copy(signature = "Ada L."))) {
                prefer(state) { settings ->
                    settings.copy(
                        reading = ReadingRecord.Never,
                        isAdvancing = false,
                        isQuoting = false,
                        isSigning = false,
                    )
                }
                val controller = controllerOf(state)
                started(controller) {
                    val shown = controller.state.first { found -> found.mails.size == 2 && !found.isLoading }
                    shown.preferences.reading shouldBe ReadMoment.Never
                    controller.picks.open(shown.mails.first())
                    val open = controller.state.first { found -> found.content != null }
                    open.summary?.isRead shouldBe false
                    controller.answer(DraftKind.Reply)
                    eventually(5.seconds) {
                        val composer = controller.letters.current.shouldNotBeNull()
                        composer.state.value.draft.text shouldBe ""
                    }
                    controller.commands.archive()
                    val left = controller.state.first { found -> found.mails.size == 1 }
                    left.pick.keys shouldBe emptySet()
                }
            }
        }

        test("mark a mail as read after a while") {
            val servers = MemoryServers()
            servers.deliver()
            withMail(servers) {
                prefer(state) { settings -> settings.copy(reading = ReadingRecord.Delayed) }
                val controller = controllerOf(state)
                started(controller) {
                    val shown = controller.state.first { found -> found.mails.size == 1 && !found.isLoading }
                    controller.picks.open(shown.mails.first())
                    val open = controller.state.first { found -> found.content != null }
                    open.summary?.isRead shouldBe false
                    controller.state.first { found -> found.summary?.isRead == true }
                }
            }
        }
    }
})
