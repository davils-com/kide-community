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

package com.davils.kide.plugin.mail.domain.usecase

import com.davils.kide.plugin.mail.domain.model.draft.Draft
import com.davils.kide.plugin.mail.domain.model.mail.Person
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kide.plugin.mail.domain.usecase.contact.SaveContactInput
import com.davils.kide.plugin.mail.fixture.ADA
import com.davils.kide.plugin.mail.fixture.MemoryServers
import com.davils.kide.plugin.mail.fixture.withMail
import com.davils.kide.plugin.mail.presentation.composer.ComposerActions
import com.davils.kide.plugin.mail.presentation.contact.ContactActions
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private val BOB: Person = Person(address = "bob@example.com", name = "Bob")
private val EVE: Person = Person(address = "eve@example.com", name = "Lovelace, Eve")

class ContactFlowTest : FunSpec({
    context("the contacts") {
        test("hold whom a person wrote to, the last one first") {
            withMail(MemoryServers()) {
                val actions = state.find<ContactActions>()
                val send = state.find<ComposerActions>().send
                send(Draft(account = ADA.id, to = listOf(BOB), bcc = listOf(EVE))).isSent shouldBe true
                val contacts = actions.contacts(Unit)
                contacts.current() shouldBe listOf(BOB, EVE)
                send(Draft(account = ADA.id, to = listOf(Person("EVE@example.com")))).isSent shouldBe true
                contacts.current() shouldBe listOf(EVE.copy(address = "EVE@example.com"), BOB)
            }
        }

        test("do not grow by a mail that was not sent") {
            withMail(MemoryServers()) {
                val send = state.find<ComposerActions>().send
                send(Draft(account = ADA.id, to = listOf(Person("nobody")))).isSent shouldBe false
                val contacts = state.find<ContactActions>().contacts(Unit)
                contacts.current() shouldBe emptyList()
            }
        }

        test("are changed and removed by hand") {
            withMail(MemoryServers()) {
                val actions = state.find<ContactActions>()
                actions.save(SaveContactInput(Person("nobody"))) shouldBe Problem.InvalidAddress
                actions.save(SaveContactInput(BOB)) shouldBe null
                val moved = Person(address = " rob@example.com ", name = " ")
                actions.save(SaveContactInput(person = moved, former = BOB)) shouldBe null
                val contacts = actions.contacts(Unit)
                contacts.current() shouldBe listOf(Person("rob@example.com"))
                actions.remove(Person("ROB@example.com")) shouldBe null
                contacts.current() shouldBe emptyList()
            }
        }

        test("keep a name on one line") {
            withMail(MemoryServers()) {
                val actions = state.find<ContactActions>()
                actions.keep(listOf(Person(address = BOB.address, name = "Bob\r\n\tB"))) shouldBe null
                actions.contacts(Unit).current() shouldBe listOf(Person(address = BOB.address, name = "Bob B"))
            }
        }
    }
})
