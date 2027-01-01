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

package com.davils.kide.plugin.mail.data.service.account

import com.davils.kide.plugin.mail.MailPlugin
import com.davils.kide.plugin.mail.data.service.client.ClientFactory
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kide.plugin.mail.domain.usecase.account.LoginInput
import com.davils.kide.plugin.mail.fixture.ADA
import com.davils.kide.plugin.mail.fixture.ClosedVault
import com.davils.kide.plugin.mail.fixture.MemoryServers
import com.davils.kide.plugin.mail.fixture.passwordOf
import com.davils.kide.plugin.mail.presentation.account.AccountActions
import com.davils.kide.sdk.core.secret.Secrets
import com.davils.kide.sdk.testing.testPlugin
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class ClosedVaultTest : FunSpec({
    context("a vault that cannot be opened") {
        test("keeps the password until Kide closes and says so, and lets the account go") {
            val plugin = MailPlugin()
            testPlugin(
                plugin = plugin,
                replacements = {
                    single<ClientFactory> { MemoryServers() }
                    single<Secrets> { ClosedVault }
                },
            ) {
                val actions = state.find<AccountActions>()
                actions.save(LoginInput(account = ADA, password = passwordOf())) shouldBe Problem.VaultClosed
                actions.accounts(Unit).current() shouldBe listOf(ADA)
                val passwords = state.find<PasswordStore>()
                passwords.read(ADA.id) shouldBe passwordOf()
                actions.remove(ADA.id) shouldBe Problem.PasswordLeft
                actions.accounts(Unit).current() shouldBe emptyList()
                passwords.read(ADA.id) shouldBe null
            }
        }
    }
})
