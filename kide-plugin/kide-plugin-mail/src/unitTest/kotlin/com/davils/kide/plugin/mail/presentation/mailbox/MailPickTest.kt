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

import com.davils.kide.plugin.mail.fixture.summaryOf
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlin.time.Instant

private val ORDER = (1L..5L).map { uid -> summaryOf(uid = uid, sentAt = Instant.fromEpochSeconds(uid)).key }

class MailPickTest : FunSpec({
    context("the picked mails") {
        test("are one, several, or a range from the last one") {
            val [first, second, third, fourth, fifth] = ORDER
            val pick = MailPick.only(second)
            pick.single shouldBe second
            pick.toggled(fourth).keys shouldBe setOf(second, fourth)
            pick.toggled(second).keys shouldBe emptySet()
            pick.through(fourth, ORDER).keys shouldBe setOf(second, third, fourth)
            pick.through(fourth, ORDER).through(first, ORDER).keys shouldBe setOf(first, second)
            MailPick().through(fifth, ORDER).keys shouldBe setOf(fifth)
            pick.without(setOf(second)).through(third, ORDER).keys shouldBe setOf(third)
        }
    }
})
