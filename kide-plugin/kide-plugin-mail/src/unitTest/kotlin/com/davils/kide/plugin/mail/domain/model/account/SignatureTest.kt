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

package com.davils.kide.plugin.mail.domain.model.account

import com.davils.kide.plugin.mail.domain.model.mail.Person
import io.kotest.core.spec.style.FunSpec
import io.kotest.datatest.withData
import io.kotest.matchers.shouldBe

private val ADA: Signature = Signature("Ada")
private val NONE: Signature = Signature(" ")

class SignatureTest : FunSpec({
    context("a signature") {
        test("is swapped with the sender as long as nobody changed it") {
            ADA.replacedIn(letter = "Hi${ADA.block}", next = Signature("Eve")) shouldBe "Hi\n\nEve"
            ADA.replacedIn(letter = "Hi", next = Signature("Eve")) shouldBe "Hi"
            ADA.replacedIn(letter = "Hi${ADA.block}", next = NONE) shouldBe "Hi"
        }

        test("is added to an empty letter only") {
            NONE.block shouldBe ""
            NONE.replacedIn(letter = "", next = ADA) shouldBe ADA.block
            NONE.replacedIn(letter = "Hi", next = ADA) shouldBe "Hi"
        }
    }

    context("the initials of a person") {
        withData(
            ts = listOf(
                Person(address = "bob@example.com", name = "Bob Meyer") to "BM",
                Person(address = "bob@example.com", name = "Bob van der Meyer") to "BM",
                Person(address = "bob.meyer@example.com") to "B",
                Person(address = "1@example.com", name = "42") to "",
            ),
        ) { (person, initials) -> person.initials shouldBe initials }
    }
})
