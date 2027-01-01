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

import com.davils.kide.plugin.mail.domain.model.account.Account
import com.davils.kide.plugin.mail.presentation.account.AccountActions
import com.davils.kide.plugin.mail.presentation.account.AccountRoute
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.core.controller.StatefulController

internal class AccountsController(
    private val actions: AccountActions,
    private val navigate: suspend (Route) -> Unit,
) : StatefulController<AccountsState>(initial = AccountsState()) {
    override suspend fun onStart() {
        val accounts = actions.accounts(Unit).changes
        launch { accounts.collect { found -> update { state -> state.copy(accounts = found) } } }
        val activity = actions.activity(Unit).changes
        launch { activity.collect { found -> update { state -> state.copy(activity = found) } } }
    }

    fun add() {
        launch { navigate(AccountRoute()) }
    }

    fun prefer(account: Account) {
        launch {
            val problem = actions.prefer(account.id)
            update { state -> state.copy(problem = problem) }
        }
    }

    fun edit(account: Account) {
        launch { navigate(AccountRoute(account.id)) }
    }
}
