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

import com.davils.kide.plugin.mail.domain.model.draft.DraftKind
import com.davils.kide.plugin.mail.domain.model.mail.FolderRole
import com.davils.kide.plugin.mail.domain.model.mail.MailFilter
import com.davils.kide.plugin.mail.fixture.ADA
import com.davils.kide.plugin.mail.fixture.MemoryServers
import com.davils.kide.plugin.mail.fixture.controllerOf
import com.davils.kide.plugin.mail.fixture.started
import com.davils.kide.plugin.mail.fixture.withMail
import com.davils.kide.plugin.mail.presentation.account.AccountRoute
import com.davils.kide.plugin.mail.presentation.mailbox.list.MailListing
import com.davils.kiro.application.addon.navigation.route.Route
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.time.Duration.Companion.seconds

private const val MANY: Int = 60
private const val PEARS: String = "Pears"
private const val SOME: Int = 4
private const val ARCHIVE: String = "Archive"
private const val DRAFTS: String = "Drafts"
private const val TRASH: String = "Trash"

class MailControllerTest : FunSpec({
    context("the page with the mails") {
        test("opens the inbox, loads more, and reads a mail") {
            val servers = MemoryServers()
            repeat(MANY) { index -> servers.deliver { subject = "Mail $index" } }
            withMail(servers) {
                val controller = controllerOf(state)
                started(controller) {
                    val shown = controller.state.first { found -> found.mails.isNotEmpty() && !found.isLoading }
                    shown.folder.shouldNotBeNull().role shouldBe FolderRole.Inbox
                    shown.hasMore shouldBe true
                    controller.loadMore()
                    controller.state.first { found -> found.mails.size == MANY }.hasMore shouldBe false
                    controller.picks.open(shown.mails.first())
                    val open = controller.state.first { found ->
                        found.content != null && found.summary?.isRead == true
                    }
                    open.content.shouldNotBeNull().subject shouldBe "Mail ${MANY - 1}"
                    controller.commands.markRead(false)
                    controller.commands.flag(true)
                    controller.state.first { found ->
                        found.summary?.isRead == false && found.summary?.isFlagged == true
                    }
                }
            }
        }

        test("searches and shows only what is unread") {
            val servers = MemoryServers()
            listOf("Apples", PEARS).forEach { name -> servers.deliver { subject = name } }
            withMail(servers) {
                val controller = controllerOf(state)
                started(controller) {
                    controller.state.first { found -> found.mails.size == 2 }
                    controller.search(PEARS)
                    controller.refresh()
                    controller.state.first { found -> found.mails.map { mail -> mail.subject } == listOf(PEARS) }
                    controller.search("")
                    controller.filter(MailFilter.Unread)
                    controller.state.first { found -> found.filter == MailFilter.Unread && found.mails.size == 2 }
                }
            }
        }

        test("moves a deleted mail to the trash, and asks before it is gone for good") {
            val servers = MemoryServers()
            servers.deliver()
            withMail(servers) {
                val controller = controllerOf(state)
                val states = controller.state
                started(controller) {
                    val inbox = controller.state.first { found -> found.mails.size == 1 }
                    val folders = inbox.folders.getValue(ADA.id)
                    controller.picks.open(inbox.mails.first())
                    controller.commands.delete()
                    controller.state.first { found -> found.mails.isEmpty() && found.pick.keys.isEmpty() }
                    servers.count(TRASH) shouldBe 1
                    controller.choose(folders.first { folder -> folder.role == FolderRole.Trash })
                    val trash = controller.state.first { found -> found.mails.size == 1 }
                    controller.picks.open(trash.mails.first())
                    controller.commands.delete()
                    states.value.isErasing shouldBe true
                    controller.commands.keep()
                    states.value.isErasing shouldBe false
                    servers.count(TRASH) shouldBe 1
                    controller.commands.delete()
                    controller.commands.erase()
                    controller.state.first { found -> found.mails.isEmpty() && found.total == 0 }
                    servers.count(TRASH) shouldBe 0
                }
            }
        }

        test("does nothing that needs a mail or an account while there is none") {
            withMail(servers = MemoryServers(), accounts = emptyList()) {
                val opened = CopyOnWriteArrayList<Route>()
                val controller = controllerOf(state) { route -> opened += route }
                started(controller) {
                    controller.write()
                    controller.picks.step(1)
                    controller.picks.resume()
                    controller.picks.all()
                    controller.commands.archive()
                    controller.commands.delete()
                    controller.commands.erase()
                    controller.commands.markRead(true)
                    controller.answer(DraftKind.Reply)
                    controller.loadMore()
                    controller.edit()
                    eventually(5.seconds) { opened.toList() shouldBe listOf(AccountRoute()) }
                    controller.edit(ADA.id)
                    eventually(5.seconds) { opened.last() shouldBe AccountRoute(ADA.id) }
                    controller.letters.state.value.open shouldBe emptyList()
                    controller.state.value shouldBe MailState()
                }
            }
        }

        test("picks several mails, acts on them together, and goes on to the next") {
            val servers = MemoryServers()
            repeat(SOME) { index -> servers.deliver { subject = "Mail $index" } }
            withMail(servers) {
                val controller = controllerOf(state)
                val states = controller.state
                started(controller) {
                    val shown = controller.state.first { found -> found.mails.size == SOME && !found.isLoading }
                    val order = MailListing.of(shown).order
                    val mails = order.mapNotNull(MailListing.of(shown)::mail)
                    val [_, _, third, last] = order
                    controller.picks.toggle(mails[0])
                    controller.state.first { found -> found.content != null }
                    controller.picks.extend(mails[1])
                    controller.picks.only(mails[1])
                    states.value.pick.keys shouldBe order.take(2).toSet()
                    states.value.content shouldBe null
                    controller.commands.markRead(true)
                    controller.state.first { found -> found.picked.all { mail -> mail.isRead } }
                    controller.commands.archive()
                    val left = controller.state.first { found -> found.mails.size == SOME - 2 }
                    left.total shouldBe SOME - 2
                    controller.state.first { found -> found.pick.single == third }
                    servers.count(ARCHIVE) shouldBe 2
                    controller.picks.step(1)
                    controller.state.first { found -> found.pick.single == last }
                    controller.picks.step(1)
                    states.value.pick.single shouldBe last
                    controller.picks.step(-1)
                    controller.picks.all()
                    states.value.pick.keys.size shouldBe 2
                    controller.picks.toggle(mails[2])
                    controller.state.first { found -> found.content?.key == last }
                    controller.commands.archive()
                    controller.state.first { found -> found.pick.single == third }
                }
            }
        }

        test("goes on with a draft from the server, and shows a sent mail in Sent at once") {
            val servers = MemoryServers(setOf("INBOX", DRAFTS, "Sent"))
            servers.deliver(folder = DRAFTS) {
                to = listOf("bob@example.com")
                subject = PEARS
            }
            withMail(servers) {
                val controller = controllerOf(state)
                started(controller) {
                    val loaded = controller.state.first { found -> found.folder != null }
                    val folders = loaded.folders.getValue(ADA.id)
                    controller.choose(folders.first { folder -> folder.role == FolderRole.Drafts })
                    val drafts = controller.state.first { found -> found.mails.size == 1 }
                    drafts.isWritten shouldBe true
                    controller.picks.open(drafts.mails.first())
                    val letters = controller.letters
                    val open = letters.state.first { found -> found.open.size == 1 }
                    val composer = open.current.shouldNotBeNull()
                    composer.state.first { found -> found.draft.subject == PEARS }
                    controller.picks.open(drafts.mails.first())
                    controller.picks.resume()
                    letters.state.value.open.size shouldBe 1
                    controller.choose(folders.first { folder -> folder.role == FolderRole.Sent })
                    letters.show(composer.id)
                    composer.send()
                    controller.state.first { found -> found.folder?.role == FolderRole.Sent && found.mails.size == 1 }
                    letters.state.first { found -> found.open.isEmpty() }
                    servers.count(DRAFTS) shouldBe 0
                }
            }
        }
    }
})
