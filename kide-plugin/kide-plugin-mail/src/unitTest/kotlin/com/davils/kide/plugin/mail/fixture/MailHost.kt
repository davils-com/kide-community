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

package com.davils.kide.plugin.mail.fixture

import com.davils.kide.plugin.mail.MailPlugin
import com.davils.kide.plugin.mail.app.MailDesk
import com.davils.kide.plugin.mail.data.service.client.ClientFactory
import com.davils.kide.plugin.mail.domain.model.account.Account
import com.davils.kide.plugin.mail.domain.usecase.account.LoginInput
import com.davils.kide.plugin.mail.presentation.account.AccountActions
import com.davils.kide.sdk.testing.PluginTest
import com.davils.kide.sdk.testing.testPlugin
import com.davils.kiro.application.core.controller.Controller
import com.davils.kiro.application.testing.runController
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal suspend fun withMail(
    servers: MemoryServers,
    accounts: List<Account> = listOf(ADA),
    block: suspend PluginTest<MailDesk>.() -> Unit,
) {
    testPlugin(MailPlugin(), replacements = { single<ClientFactory> { servers } }) {
        val actions = state.find<AccountActions>()
        accounts.forEach { account ->
            val _ = actions.save(LoginInput(account = account, password = passwordOf()))
        }
        block()
    }
}

internal fun passwordOf(): CharArray = CharArray(size = 12) { index -> 'a' + index }

internal suspend fun <C : Controller> started(
    controller: C,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    block: suspend () -> Unit,
) {
    runController(controller = controller, context = dispatcher) { withContext(dispatcher) { block() } }
}
