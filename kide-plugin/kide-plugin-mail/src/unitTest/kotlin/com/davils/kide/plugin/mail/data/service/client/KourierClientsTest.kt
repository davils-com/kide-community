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

package com.davils.kide.plugin.mail.data.service.client

import com.davils.kide.plugin.mail.MailPlugin
import com.davils.kide.plugin.mail.domain.model.account.LoginCheck
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kide.plugin.mail.domain.usecase.account.LoginInput
import com.davils.kide.plugin.mail.fixture.ADA
import com.davils.kide.plugin.mail.fixture.passwordOf
import com.davils.kide.plugin.mail.presentation.account.AccountActions
import com.davils.kide.sdk.testing.testPlugin
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class KourierClientsTest : FunSpec({
    context("the clients of an account") {
        test("say that nobody listens at the address") {
            testPlugin(MailPlugin()) {
                val account = ADA.copy(
                    incoming = ADA.incoming.copy(host = "127.0.0.1", port = 1),
                    outgoing = ADA.outgoing.copy(host = "127.0.0.1", port = 1),
                )
                val check = state.find<AccountActions>().check(LoginInput(account = account, password = passwordOf()))
                check shouldBe LoginCheck(incoming = Problem.Offline, outgoing = Problem.Offline)
                check.isPassed shouldBe false
            }
        }
    }
})
