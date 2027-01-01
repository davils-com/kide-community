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

package com.davils.kide.plugin.mail.presentation.contact

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.performTextInput
import com.davils.kide.plugin.mail.domain.model.mail.Person
import com.davils.kide.plugin.mail.fixture.MemoryServers
import com.davils.kide.plugin.mail.fixture.await
import com.davils.kide.plugin.mail.fixture.controllerOf
import com.davils.kide.plugin.mail.fixture.entry
import com.davils.kide.plugin.mail.fixture.press
import com.davils.kide.plugin.mail.fixture.pressIcon
import com.davils.kide.plugin.mail.fixture.showing
import com.davils.kide.plugin.mail.fixture.started
import com.davils.kide.plugin.mail.fixture.withMail
import com.davils.kide.plugin.mail.presentation.mailbox.MailPage
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain

private const val BOB: String = "bob@example.com"
private const val EDIT: String = "Edit"

@OptIn(ExperimentalTestApi::class)
class ContactsPageTest : FunSpec({
    context("the page with the contacts") {
        test("adds, finds, changes and removes one") {
            withMail(MemoryServers()) {
                val contacts = controllerOf(state)
                started(contacts) {
                    showing(page = { ContactsPage(contacts.contacts) { } }) {
                        entry(0).performTextInput("Bob")
                        entry(1).performTextInput("bob")
                        press("Add contact")
                        await("One of the addresses is not valid.")
                        entry(1).performTextInput(BOB.removePrefix("bob"))
                        press("Add contact")
                        await(BOB)
                        entry(2).performTextInput("nobody")
                        await("No contacts")
                        contacts.contacts.search("BOB")
                        press(EDIT)
                        press("Cancel")
                        press(EDIT)
                        contacts.contacts.name("Robert")
                        press("Save contact")
                        contacts.contacts.search("")
                        await("Robert")
                        "${contacts.contacts.state.value}" shouldNotContain BOB
                        press(EDIT)
                        press("Remove")
                        await("No contacts")
                    }
                }
            }
        }

        test("gets the sender of a mail from a button, once") {
            val servers = MemoryServers()
            servers.deliver { subject = "Hello" }
            withMail(servers) {
                val controller = controllerOf(state)
                val states = controller.state
                started(controller) {
                    showing(page = { MailPage(controller) }) {
                        press("Hello")
                        pressIcon("Add sender to contacts")
                        val known = controller.contacts.state
                        waitUntil { known.value.people.isNotEmpty() }
                        val state = controller.contacts.state.value
                        state.people.map(Person::address).size shouldBe 1
                        press("Contacts")
                        press("Back to mail")
                        states.value.isShowingContacts shouldBe false
                    }
                }
            }
        }
    }
})
