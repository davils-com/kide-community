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
import com.davils.kide.plugin.mail.domain.model.account.Security
import com.davils.kide.plugin.mail.domain.model.account.Server
import com.davils.kide.plugin.mail.domain.model.mail.Person
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kide.plugin.mail.domain.usecase.account.LoginInput
import com.davils.kiro.application.core.controller.StatefulController
import kotlin.uuid.Uuid

internal class AccountController(
    private val id: String,
    private val actions: AccountActions,
    private val leave: suspend () -> Unit,
) : StatefulController<AccountState>(initial = AccountState(account = blank("${Uuid.random()}"))) {
    override suspend fun onStart() {
        val accounts = actions.accounts(Unit).current()
        val known = accounts.firstOrNull { account -> account.id == id } ?: return
        update { state -> state.copy(account = known, isKnown = true) }
    }

    fun address(text: String) {
        val address = text.trim()
        edit { account ->
            val before = account.person.address
            account.copy(
                person = account.person.copy(address = address),
                user = address.takeIf { account.user == before } ?: account.user,
                incoming = guessed(server = account.incoming, before = before, after = address, prefix = "imap"),
                outgoing = guessed(server = account.outgoing, before = before, after = address, prefix = "smtp"),
            )
        }
    }

    fun name(text: String) {
        edit { account -> account.copy(person = account.person.copy(name = text.ifEmpty { null })) }
    }

    fun user(text: String) {
        edit { account -> account.copy(user = text) }
    }

    fun password(text: String) {
        update { state -> state.copy(password = text, check = null, isSaved = false) }
    }

    fun incoming(server: Server) {
        edit { account -> account.copy(incoming = server) }
    }

    fun outgoing(server: Server) {
        edit { account -> account.copy(outgoing = server) }
    }

    fun signature(text: String) {
        edit { account -> account.copy(signature = text) }
    }

    fun copySent(isCopying: Boolean) {
        edit { account -> account.copy(isCopying = isCopying) }
    }

    fun check() {
        work { input ->
            val check = actions.check(input)
            update { state -> state.copy(check = check) }
        }
    }

    fun save() {
        work { input ->
            val problem = actions.save(input)
            val isSaved = problem == null || problem == Problem.VaultClosed
            update { state ->
                state.copy(
                    problem = problem,
                    isSaved = isSaved,
                    isKnown = state.isKnown || isSaved,
                    password = state.password.takeUnless { isSaved }.orEmpty(),
                )
            }
        }
    }

    fun askRemoval(isAsked: Boolean) {
        update { state -> state.copy(isRemoving = isAsked) }
    }

    fun remove() {
        update { state -> state.copy(isRemoving = false, isBusy = true) }
        launch {
            val problem = actions.remove(state.value.account.id)
            val isRemoved = problem == null || problem == Problem.PasswordLeft
            update { state -> state.copy(problem = problem, isRemoved = isRemoved, isBusy = false) }
        }
    }

    fun showAll() {
        launch { leave() }
    }

    private fun work(action: suspend (LoginInput) -> Unit) {
        val isStarted = updateIf(AccountState::isReady) { state ->
            state.copy(isBusy = true, problem = null, check = null, isSaved = false)
        }
        if (!isStarted) return
        val current = state.value
        val password = current.password.takeIf(String::isNotEmpty)?.toCharArray()
        launch {
            try {
                action(LoginInput(account = current.account, password = password))
            } finally {
                password?.fill(Char(0))
                update { state -> state.copy(isBusy = false) }
            }
        }
    }

    private fun edit(change: (Account) -> Account) {
        update { state -> state.copy(account = change(state.account), check = null, isSaved = false) }
    }

    private fun guessed(server: Server, before: String, after: String, prefix: String): Server {
        if (server.host != hostOf(prefix, before)) return server
        return server.copy(host = hostOf(prefix, after))
    }

    private fun hostOf(prefix: String, address: String): String {
        val domain = address.substringAfter(delimiter = '@', missingDelimiterValue = "")
        return "$prefix.$domain".takeUnless { domain.isEmpty() }.orEmpty()
    }

    private companion object {
        const val IMAP: Int = 993
        const val SMTP: Int = 465

        fun blank(id: String): Account = Account(
            id = id,
            person = Person(""),
            user = "",
            incoming = Server(host = "", port = IMAP, security = Security.Tls),
            outgoing = Server(host = "", port = SMTP, security = Security.Tls),
        )
    }
}
