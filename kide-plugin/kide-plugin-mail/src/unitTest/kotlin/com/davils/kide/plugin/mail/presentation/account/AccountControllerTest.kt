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

import com.davils.kide.plugin.mail.domain.model.account.Account
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kide.plugin.mail.fixture.ADA
import com.davils.kide.plugin.mail.fixture.MemoryServers
import com.davils.kide.plugin.mail.fixture.passwordOf
import com.davils.kide.plugin.mail.fixture.started
import com.davils.kide.plugin.mail.fixture.withMail
import com.davils.kide.plugin.mail.presentation.messageOf
import com.davils.kourier.core.auth.MailCredentials
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.first

private const val HOST: String = "mail.example.com"
private const val OTHER: String = "ada@example.org"

class AccountControllerTest : FunSpec({
    context("the page of an account") {
        test("guesses the servers from the address, but leaves what the person typed") {
            withMail(servers = MemoryServers(), accounts = emptyList()) {
                val controller = AccountController(id = AccountRoute.NEW, actions = state.find(), leave = { })
                started(controller) {
                    controller.address(ADA.person.address)
                    controller.outgoing(
                        controller.state.value.account.outgoing
                            .copy(host = HOST),
                    )
                    controller.address(OTHER)
                    val account = controller.state.value.account
                    account.user shouldBe OTHER
                    account.incoming.host shouldBe "imap.example.org"
                    account.outgoing.host shouldBe HOST
                    controller.state.value.isReady shouldBe false
                }
            }
        }

        test("tests and saves an account, and the clients log in with its password") {
            val servers = MemoryServers()
            withMail(servers = servers, accounts = emptyList()) {
                val controller = AccountController(id = AccountRoute.NEW, actions = state.find(), leave = { })
                started(controller) {
                    controller.address(ADA.person.address)
                    controller.name("Ada")
                    controller.user("ada")
                    controller.copySent(false)
                    controller.password(passwordOf().concatToString())
                    controller.check()
                    controller.state
                        .first { found -> found.check != null }
                        .check
                        .shouldNotBeNull()
                        .isPassed shouldBe
                        true
                    controller.state.first { found -> !found.isBusy }
                    controller.save()
                    val saved = controller.state.first { found -> found.isSaved && !found.isBusy }
                    saved.password shouldBe ""
                    "$saved" shouldNotContain "ada"
                    val accounts = state.find<AccountActions>().accounts(Unit)
                    accounts.current().single().isCopying shouldBe false
                    val login = servers.credentials.last().credentials()
                    login.shouldBeInstanceOf<MailCredentials.Password>()
                    login.username shouldBe "ada"
                }
            }
        }

        test("changes a known account without its password and removes it") {
            withMail(MemoryServers()) {
                val controller = AccountController(id = ADA.id, actions = state.find(), leave = { })
                started(controller) {
                    controller.state.first { found -> found.isKnown }.isReady shouldBe true
                    val moved = ADA.incoming.copy(host = HOST)
                    controller.incoming(moved)
                    controller.save()
                    controller.state.first { found -> found.isSaved && !found.isBusy }.problem shouldBe null
                    val accounts = state.find<AccountActions>().accounts(Unit)
                    accounts.current().map(Account::incoming) shouldBe listOf(moved)
                    controller.askRemoval(true)
                    controller.state.value.isRemoving shouldBe true
                    controller.remove()
                    controller.state.first { found -> found.isRemoved }.problem shouldBe null
                    accounts.current() shouldBe emptyList()
                }
            }
        }

        test("says which problem belongs to which text") {
            val texts = Problem.entries.map { problem -> "${messageOf(problem)}" }
            texts.distinct().size shouldBe Problem.entries.size
        }
    }
})
