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

package com.davils.kide.plugin.mail.presentation.composer

import com.davils.kide.plugin.mail.domain.model.mail.Person
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain

private val BOB: Person = Person(address = "bob@example.com", name = "Bob")
private val EVE: Person = Person(address = "eve@example.com", name = "Lovelace, Eve")

class RecipientsTest : FunSpec({
    context("the recipients in a field") {
        test("are those before the last comma, and the rest is still typed") {
            val recipients = Recipients.of("${BOB.written}, ${EVE.written}; da")
            recipients.people shouldBe listOf(BOB, EVE)
            recipients.entry shouldBe "da"
            Recipients.of(recipients.text).people shouldBe recipients.people
            "$recipients" shouldNotContain BOB.address
        }

        test("come and go one by one") {
            val one = Recipients.of("").added(EVE.written)
            one.people shouldBe listOf(EVE)
            one.entry shouldBe ""
            val two = Recipients.of(one.typed("bob@example.com,").text)
            two.people shouldBe listOf(EVE, Person(BOB.address))
            two.without(0).people shouldBe listOf(Person(BOB.address))
        }

        test("stay when a quotation mark is not closed yet") {
            val recipients = Recipients.of(Recipients.textOf(listOf(BOB))).typed("\"Lov")
            Recipients.of(recipients.text).people shouldBe listOf(BOB)
            recipients.entry shouldBe "Lov"
        }

        test("are not offered twice") {
            val recipients = Recipients.of(Recipients.textOf(listOf(Person("BOB@example.com"))))
            recipients.suggestions(listOf(BOB, EVE)) shouldBe listOf(EVE.written)
        }
    }
})
