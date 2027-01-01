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

package com.davils.kide.plugin.mail

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.isDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.kide.plugin.mail.fixture.ADA
import com.davils.kide.plugin.mail.fixture.MemoryServers
import com.davils.kide.plugin.mail.fixture.await
import com.davils.kide.plugin.mail.fixture.isShown
import com.davils.kide.plugin.mail.fixture.press
import com.davils.kide.plugin.mail.fixture.withMail
import com.davils.kide.plugin.mail.presentation.accounts.AccountsRoute
import com.davils.kide.plugin.mail.presentation.mailbox.MailRoute
import com.davils.kide.plugin.mail.presentation.unread.UnreadRoute
import com.davils.kide.sdk.core.service.ServiceMode
import com.davils.kide.sdk.testing.testPlugin
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val PATIENCE: Long = 10_000
private const val PROJECT: String = "Nori"
private const val SUBJECT: String = "Plan for May"

@OptIn(ExperimentalTestApi::class)
class MailPluginTest : FunSpec({
    context("the plugin Mail") {
        test("freezes the format of its settings") {
            testPlugin(MailPlugin(), mode = ServiceMode.Mock) { configurations.verify() }
        }

        test("asks for an account first") {
            testPlugin(MailPlugin(), mode = ServiceMode.Mock) {
                val _ = openProject(PROJECT)
                open(MailRoute) shouldBe true
                runComposeUiTest {
                    setContent { Window() }
                    waitUntil(timeoutMillis = PATIENCE) { isShown("Add account") }
                }
                unload() shouldBe true
            }
        }

        test("shows the folders, the list and an open mail") {
            val servers = MemoryServers()
            servers.deliver {
                subject = SUBJECT
                text = "See you there"
            }
            withMail(servers) {
                val _ = openProject(PROJECT)
                open(MailRoute) shouldBe true
                runComposeUiTest {
                    setContent { Window() }
                    waitUntil(timeoutMillis = PATIENCE) { isShown(SUBJECT) }
                    onNodeWithText(SUBJECT).performClick()
                    waitUntil(timeoutMillis = PATIENCE) { isShown("See you there") }
                    onNodeWithText("Reply all").isDisplayed() shouldBe true
                }
            }
        }

        test("writes a mail inside its one tab") {
            withMail(MemoryServers()) {
                val _ = openProject(PROJECT)
                open(MailRoute) shouldBe true
                runComposeUiTest {
                    setContent { Window() }
                    press("New mail")
                    await("Write mail")
                    await("Send")
                }
            }
        }

        test("leads from all accounts to one of them") {
            withMail(MemoryServers()) {
                open(AccountsRoute) shouldBe true
                runComposeUiTest {
                    setContent { Window() }
                    waitUntil(timeoutMillis = PATIENCE) { isShown(ADA.person.address) }
                    onNodeWithText(ADA.person.address).performClick()
                    waitUntil(timeoutMillis = PATIENCE) { isShown("Outgoing server (SMTP)") }
                    press("All accounts")
                    await(ADA.person.address)
                }
            }
        }

        test("shows the unread mails of each account in its tool window") {
            val servers = MemoryServers()
            servers.deliver()
            withMail(servers) {
                open(UnreadRoute) shouldBe true
                runComposeUiTest {
                    setContent { Window() }
                    waitUntil(timeoutMillis = PATIENCE) { isShown("Unread: 1") }
                }
            }
        }
    }
})
