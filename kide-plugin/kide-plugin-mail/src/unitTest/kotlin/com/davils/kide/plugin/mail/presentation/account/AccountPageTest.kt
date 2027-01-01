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

package com.davils.kide.plugin.mail.presentation.account

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.performTextReplacement
import com.davils.kide.plugin.mail.domain.model.account.LoginCheck
import com.davils.kide.plugin.mail.domain.model.account.Security
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kide.plugin.mail.fixture.ADA
import com.davils.kide.plugin.mail.fixture.MemoryServers
import com.davils.kide.plugin.mail.fixture.await
import com.davils.kide.plugin.mail.fixture.press
import com.davils.kide.plugin.mail.fixture.showing
import com.davils.kide.plugin.mail.fixture.started
import com.davils.kide.plugin.mail.fixture.withMail
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first

private const val WORKS: String = "Incoming server (IMAP): Works"
private const val HOST_FIELD: Int = 4
private const val PORT_FIELD: Int = 5

@OptIn(ExperimentalTestApi::class)
class AccountPageTest : FunSpec({
    context("the page of an account") {
        test("tests, saves and removes it") {
            withMail(MemoryServers()) {
                val controller = AccountController(id = ADA.id, actions = state.find(), leave = { })
                started(controller) {
                    controller.state.first { found -> found.isKnown }
                    showing(page = { AccountPage(controller) }) {
                        controller.signature("Ada L.")
                        await("Ada L.")
                        press("Test connection")
                        await(WORKS)
                        press("Save")
                        await("The account was saved.")
                        press("Remove account")
                        press("Cancel")
                        controller.state.value.isRemoving shouldBe false
                        controller.askRemoval(true)
                        controller.remove()
                        await("The account was removed. You can close this tab.")
                    }
                }
            }
        }

        test("takes the server a person types") {
            withMail(MemoryServers()) {
                val controller = AccountController(id = ADA.id, actions = state.find(), leave = { })
                started(controller) {
                    controller.state.first { found -> found.isKnown }
                    showing(page = { AccountPage(controller) }) {
                        val fields = onAllNodes(hasSetTextAction())
                        fields[HOST_FIELD].performTextReplacement(" mail.example.com ")
                        fields[PORT_FIELD].performTextReplacement("none")
                        waitForIdle()
                        val server = controller.state.value.account.incoming
                        server.host shouldBe "mail.example.com"
                        server.port shouldBe 0
                        press("TLS")
                        controller.incoming(server.copy(security = Security.StartTls))
                        waitForIdle()
                        controller.state.value.isReady shouldBe false
                    }
                }
            }
        }

        test("says which server refused") {
            showing(page = { CheckResult(LoginCheck(incoming = null, outgoing = Problem.LoginFailed)) }) {
                await(WORKS)
                await("Outgoing server (SMTP): The server refused the user name or the password.")
            }
        }
    }
})
