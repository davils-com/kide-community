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

class PersonTest : FunSpec({
    context("the recipients a person types") {
        test("are read with and without a name") {
            Person.parse("ada@example.com, Bob <bob@example.com>; ") shouldBe
                listOf(Person("ada@example.com"), Person(address = "bob@example.com", name = "Bob"))
        }

        test("survive being written and read again, also with a comma in the name") {
            val people = listOf(Person(address = "a@example.com", name = "Lovelace, Ada"), Person("b@example.com"))
            Person.parse(people.joinToString(transform = Person::written)) shouldBe people
        }

        test("are checked") {
            Person("nobody").isValid shouldBe false
            Person("ada@example.com").isValid shouldBe true
        }

        test("do not stand in a log") {
            "${Person(address = "ada@example.com", name = "Ada")}" shouldBe "Person"
        }
    }
})
