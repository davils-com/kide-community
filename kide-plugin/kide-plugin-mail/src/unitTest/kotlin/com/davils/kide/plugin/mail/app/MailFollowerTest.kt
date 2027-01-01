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

package com.davils.kide.plugin.mail.app

import com.davils.kide.plugin.mail.fixture.ADA
import com.davils.kide.plugin.mail.fixture.MemoryServers
import com.davils.kide.plugin.mail.fixture.withMail
import com.davils.kide.plugin.mail.presentation.account.AccountActions
import com.davils.kide.plugin.mail.presentation.mailbox.MailActions
import com.davils.kide.plugin.mail.texts.MailTexts
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.delay
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private val PATIENCE: Duration = 10.seconds

class MailFollowerTest : FunSpec({
    context("new mail") {
        test("counts and shows a notice that names neither sender nor subject") {
            val servers = MemoryServers()
            withMail(servers) {
                val activity = state.find<MailActions>().activity(Unit)
                eventually(PATIENCE) { activity.current().unread shouldBe mapOf(ADA.id to 0L) }
                delay(200.milliseconds)
                servers.deliver { subject = "Very private" }
                eventually(PATIENCE) { activity.current().total shouldBe 1 }
                eventually(PATIENCE) { notices.value shouldHaveSize 1 }
                val [notice] = notices.value
                notice.title shouldBe MailTexts.arrived
                notice.text shouldBe null
            }
        }

        test("is no longer counted for an account that was removed, and its connection closes") {
            val servers = MemoryServers()
            withMail(servers) {
                val activity = state.find<MailActions>().activity(Unit)
                eventually(PATIENCE) { activity.current().unread.keys shouldBe setOf(ADA.id) }
                state.find<AccountActions>().remove(ADA.id) shouldBe null
                eventually(PATIENCE) { activity.current().unread shouldBe emptyMap() }
                servers.closed.get() shouldBe 2
            }
        }
    }
})
