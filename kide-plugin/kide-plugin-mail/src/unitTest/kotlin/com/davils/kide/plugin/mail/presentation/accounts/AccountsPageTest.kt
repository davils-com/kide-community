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

package com.davils.kide.plugin.mail.presentation.accounts

import androidx.compose.ui.test.ExperimentalTestApi
import com.davils.kide.plugin.mail.data.service.account.PasswordStore
import com.davils.kide.plugin.mail.domain.model.mail.Person
import com.davils.kide.plugin.mail.domain.usecase.account.LoginInput
import com.davils.kide.plugin.mail.fixture.ADA
import com.davils.kide.plugin.mail.fixture.MemoryServers
import com.davils.kide.plugin.mail.fixture.await
import com.davils.kide.plugin.mail.fixture.passwordOf
import com.davils.kide.plugin.mail.fixture.press
import com.davils.kide.plugin.mail.fixture.pressIcon
import com.davils.kide.plugin.mail.fixture.showing
import com.davils.kide.plugin.mail.fixture.started
import com.davils.kide.plugin.mail.fixture.withMail
import com.davils.kide.plugin.mail.presentation.account.AccountActions
import com.davils.kide.plugin.mail.presentation.account.AccountController
import com.davils.kide.plugin.mail.presentation.account.AccountPage
import com.davils.kide.plugin.mail.presentation.account.AccountRoute
import com.davils.kiro.application.addon.navigation.route.Route
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import kotlinx.coroutines.flow.first
import java.util.concurrent.CopyOnWriteArrayList

private val WORK = ADA.copy(id = "work", person = Person(address = "ada@example.org", name = "Ada"))

@OptIn(ExperimentalTestApi::class)
class AccountsPageTest : FunSpec({
    context("the accounts in the settings") {
        test("lists every account and opens one of them or a new one") {
            withMail(servers = MemoryServers(), accounts = listOf(ADA, WORK)) {
                val opened = CopyOnWriteArrayList<Route>()
                val controller = AccountsController(actions = state.find()) { route -> opened += route }
                started(controller) {
                    val shown = controller.state.first { found -> found.accounts.size == 2 }
                    "$shown" shouldNotContain "ada"
                    showing(page = { AccountsPage(controller) }) {
                        await(ADA.person.address)
                        press(WORK.person.address)
                        press("Add account")
                        waitUntil { opened.size == 2 }
                    }
                    opened.toList() shouldBe listOf(AccountRoute(WORK.id), AccountRoute())
                }
            }
        }

        test("makes another account the default and shows which one answers") {
            withMail(servers = MemoryServers(), accounts = listOf(ADA, WORK)) {
                val controller = AccountsController(actions = state.find()) { }
                started(controller) {
                    controller.state.first { found -> found.activity.unread.size == 2 }
                    showing(page = { AccountsPage(controller) }) {
                        await("Default")
                        await("Connected")
                        pressIcon("Use as default")
                        val states = controller.state
                        waitUntil { states.value.accounts.firstOrNull() == WORK }
                    }
                }
            }
        }

        test("says what to do while there is none") {
            withMail(servers = MemoryServers(), accounts = emptyList()) {
                val controller = AccountsController(actions = state.find()) { }
                started(controller) {
                    showing(page = { AccountsPage(controller) }) { await("Add an account to read and write mails.") }
                }
            }
        }

        test("keeps a password for each account") {
            withMail(servers = MemoryServers(), accounts = listOf(ADA)) {
                val other = passwordOf().reversedArray()
                val _ = state.find<AccountActions>().save(LoginInput(account = WORK, password = other.copyOf()))
                val passwords = state.find<PasswordStore>()
                passwords.read(ADA.id) shouldBe passwordOf()
                passwords.read(WORK.id) shouldBe other
            }
        }

        test("leads back from one account to all of them") {
            withMail(MemoryServers()) {
                val left = CopyOnWriteArrayList<Unit>()
                val leave: suspend () -> Unit = { left += Unit }
                val controller = AccountController(id = ADA.id, actions = state.find(), leave = leave)
                started(controller) {
                    showing(page = { AccountPage(controller) }) {
                        press("All accounts")
                        waitUntil { left.size == 1 }
                    }
                }
            }
        }
    }
})
