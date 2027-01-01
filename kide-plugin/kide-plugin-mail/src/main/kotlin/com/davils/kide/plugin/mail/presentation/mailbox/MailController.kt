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

package com.davils.kide.plugin.mail.presentation.mailbox

import com.davils.kide.plugin.mail.domain.model.account.Account
import com.davils.kide.plugin.mail.domain.model.account.Preferences
import com.davils.kide.plugin.mail.domain.model.draft.DraftKind
import com.davils.kide.plugin.mail.domain.model.mail.Folder
import com.davils.kide.plugin.mail.domain.model.mail.FolderRole
import com.davils.kide.plugin.mail.domain.model.mail.MailFilter
import com.davils.kide.plugin.mail.domain.model.mail.MailPage
import com.davils.kide.plugin.mail.domain.model.mail.MailSummary
import com.davils.kide.plugin.mail.domain.model.mail.SHARED_INBOX
import com.davils.kide.plugin.mail.domain.model.mail.isShared
import com.davils.kide.plugin.mail.domain.usecase.draft.PrepareDraftInput
import com.davils.kide.plugin.mail.domain.usecase.mail.LoadMailsInput
import com.davils.kide.plugin.mail.presentation.account.AccountRoute
import com.davils.kide.plugin.mail.presentation.composer.ComposerActions
import com.davils.kide.plugin.mail.presentation.composer.Letters
import com.davils.kide.plugin.mail.presentation.contact.ContactActions
import com.davils.kide.plugin.mail.presentation.contact.Contacts
import com.davils.kide.plugin.mail.presentation.folder.FolderActions
import com.davils.kide.plugin.mail.presentation.folder.Folders
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.core.controller.StatefulController
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import java.util.concurrent.atomic.AtomicInteger

internal class MailController(
    private val actions: MailActions,
    composing: ComposerActions,
    book: ContactActions,
    folding: FolderActions,
    private val preferring: PreferenceActions,
    private val openSettings: suspend (Route) -> Unit,
) : StatefulController<MailState>(initial = MailState()) {
    private val turn: AtomicInteger = AtomicInteger()
    private val store: MailStore = MailStore(
        state = state,
        update = { change -> update(change) },
        launch = { block -> launch(block) },
    )

    val letters: Letters = Letters(
        actions = composing,
        launch = { block -> launch(block) },
        onChange = { account -> written(account) },
    )
    val contacts: Contacts = Contacts(actions = book, launch = { block -> launch(block) })
    val folders: Folders = Folders(
        actions = folding,
        launch = { block -> launch(block) },
        onChange = { account -> refolder(account) },
    )
    val picks: MailPicks = MailPicks(
        store = store,
        actions = actions,
        letters = letters,
        settle = ::settle,
    )
    val commands: MailCommands = MailCommands(
        store = store,
        actions = actions,
        picks = picks,
        onLeft = { state.value.folder?.let { folder -> refolder(folder.account) } },
        settle = ::settle,
    )

    override suspend fun onStart() {
        val preferences = preferring.watch(Unit)
        update { state -> state.copy(preferences = preferences.current()) }
        launch { preferences.changes.collect(::prefer) }
        val accounts = actions.accounts(Unit).changes
        launch { accounts.collect(::show) }
        launch(contacts::start)
        val revisions = actions.activity(Unit).changes.map { activity -> activity.revision }
        val later = revisions.distinctUntilChanged().drop(1)
        launch { later.collect { refresh() } }
    }

    override suspend fun onStop() {
        letters.stop()
    }

    fun choose(folder: Folder) {
        letters.show(null)
        update { state ->
            state.copy(
                folder = folder,
                mails = emptyList(),
                total = 0,
                query = "",
                pick = MailPick(),
                content = null,
                isReading = false,
                isShowingContacts = false,
            )
        }
        reload()
    }

    fun search(text: String) {
        update { state -> state.copy(query = text) }
    }

    fun filter(filter: MailFilter) {
        update { state -> state.copy(filter = filter) }
        reload()
    }

    fun group(isThreaded: Boolean) {
        launch { preferring.group(isThreaded)?.let(store::fail) }
    }

    fun refresh() {
        state.value.accounts.forEach { account -> launch { loadFolders(account) } }
        if (state.value.folder != null) reload()
    }

    fun loadMore() {
        if (state.value.isLoading || !state.value.hasMore) return
        val current = turn.get()
        launch { load(turn = current, offset = state.value.mails.size) }
    }

    fun write() {
        val first = state.value.accounts.firstOrNull()
        val shown = state.value.folder?.takeUnless(Folder::isShared)
        val account = shown?.account ?: first?.id ?: return
        showContacts(false)
        launch { letters.open(actions.drafts.start(account)) }
    }

    fun answer(kind: DraftKind) {
        val content = state.value.content ?: return
        launch { letters.open(actions.drafts.prepare(PrepareDraftInput(mail = content, kind = kind))) }
    }

    fun edit(account: String = AccountRoute.NEW) {
        launch { openSettings(AccountRoute(account)) }
    }

    fun showContacts(isShown: Boolean) {
        update { state -> state.copy(isShowingContacts = isShown) }
    }

    private fun written(account: String) {
        refolder(account)
        if (state.value.isWritten && state.value.folder?.account == account) reload()
    }

    private fun refolder(id: String) {
        val found = state.value.accounts.filter { account -> account.id == id || id == SHARED_INBOX.account }
        found.forEach { account -> launch { loadFolders(account) } }
    }

    private suspend fun show(accounts: List<Account>) {
        val ids = accounts.map(Account::id)
        val known = state.value.accounts.map(Account::id)
        val isChanged = ids.toSet() != known.toSet()
        update { state ->
            val folder = state.folder?.takeIf { found -> found.account in ids || found.isShared }
            state.copy(accounts = accounts, folders = state.folders.filterKeys(ids::contains), folder = folder)
        }
        unify()
        if (isChanged && state.value.folder?.isShared == true) reload()
        accounts.forEach { account -> launch { loadFolders(account) } }
    }

    private fun prefer(preferences: Preferences) {
        update { state -> state.copy(preferences = preferences) }
        unify()
    }

    private fun unify() {
        val current = state.value
        val shown = current.folder
        if (shown == null && current.isUnified) return choose(SHARED_INBOX)
        if (shown?.isShared != true || current.isUnified) return
        val folders = current.folders[current.accounts.firstOrNull()?.id].orEmpty()
        val inbox = folders.firstOrNull { folder -> folder.role == FolderRole.Inbox }
        inbox?.let(::choose) ?: update { state -> state.copy(folder = null, mails = emptyList()) }
    }

    private suspend fun loadFolders(account: Account) {
        when (val loaded = actions.folders(account)) {
            is Outcome.Failure -> {
                store.fail(loaded.failure)
            }

            is Outcome.Success -> {
                update { state -> state.copy(folders = state.folders + (account.id to loaded.value)) }
                val shown = state.value.folder
                val isGone = shown?.account == account.id && loaded.value.none { folder -> folder.name == shown.name }
                val inbox = loaded.value.firstOrNull { folder -> folder.role == FolderRole.Inbox }
                if (shown == null || isGone) inbox?.let(::choose)
            }
        }
    }

    private fun settle() {
        if (state.value.isLoading) reload()
    }

    private fun reload() {
        val current = turn.incrementAndGet()
        val shown = state.value.mails.size
        launch { load(turn = current, offset = 0, atLeast = shown) }
    }

    private suspend fun load(turn: Int, offset: Int, atLeast: Int = 0) {
        val asked = state.value
        val folder = asked.folder ?: return
        update { state -> state.copy(isLoading = true, problem = null) }
        val before = asked.mails.take(offset)
        val owners = before.groupingBy { mail -> mail.key.account }
        val input = LoadMailsInput(
            folder = folder,
            text = asked.query,
            filter = asked.filter,
            loaded = owners.eachCount(),
        )
        val loaded = actions.mails(input)
        if (this.turn.get() != turn) return
        when (loaded) {
            is Outcome.Failure -> store.fail(loaded.failure)
            is Outcome.Success -> add(loaded.value, offset)
        }
        val count = state.value.mails.size
        if (count in offset + 1..<atLeast && state.value.hasMore) {
            load(turn = turn, offset = count, atLeast = atLeast)
        }
    }

    private fun add(page: MailPage, offset: Int) {
        update { state ->
            val before = state.mails.take(offset)
            val mails = (before + page.mails).distinctBy(MailSummary::key)
            state.copy(mails = mails, total = page.total, problem = page.problem, isLoading = false)
        }
    }
}
