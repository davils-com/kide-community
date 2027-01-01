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

import com.davils.kiro.platform.web.page.WebEvent
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val ADDRESS: String = "https://example.com"

class MailBodyTest : FunSpec({
    context("a page in a mail") {
        test("runs no script") {
            lockedOptions().policy.isScriptAllowed shouldBe false
        }

        test("opens only web addresses a person clicked") {
            linkOf(WebEvent.Blocked(address = ADDRESS, isPersonal = true)) shouldBe ADDRESS
            linkOf(WebEvent.Blocked(address = ADDRESS, isPersonal = false)) shouldBe null
            linkOf(WebEvent.Blocked(address = "file:///etc/passwd", isPersonal = true)) shouldBe null
        }

        test("offers a file under a plain name") {
            fileNameOf("../../a.txt") shouldBe "a.txt"
            fileNameOf("..") shouldBe "attachment"
            fileNameOf("") shouldBe "attachment"
        }
    }
})
