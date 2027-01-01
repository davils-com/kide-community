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

import com.davils.kide.plugin.mail.domain.model.mail.Folder
import com.davils.kide.plugin.mail.domain.model.mail.FolderRole
import com.davils.kide.plugin.mail.domain.model.mail.MailKey
import com.davils.kide.plugin.mail.domain.model.mail.MailMark
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kide.plugin.mail.domain.usecase.mail.MarkMailInput
import com.davils.kide.plugin.mail.domain.usecase.mail.MoveMailInput
import com.davils.kide.plugin.mail.presentation.mailbox.list.MailListing

internal class MailCommands(
    private val store: MailStore,
    private val actions: MailActions,
    private val picks: MailPicks,
    private val onLeft: () -> Unit,
    private val settle: () -> Unit,
) {
    fun markRead(isRead: Boolean) {
        mark(MailMark.Read, isRead)
    }

    fun flag(isFlagged: Boolean) {
        mark(MailMark.Flagged, isFlagged)
    }

    fun toggleFlag() {
        val state = store.state.value
        flag(state.picked.any { mail -> !mail.isFlagged })
    }

    fun move(folder: Folder) {
        leave { keys -> actions.move(MoveMailInput(keys = keys, folder = folder.name)) }
    }

    fun archive() {
        leave(actions.archive::invoke)
    }

    fun delete() {
        val state = store.state.value
        val shown = state.folder?.takeIf { state.pick.keys.isNotEmpty() } ?: return
        val owners = state.pick.keys.map { key -> key.account }
        val trashes = owners.associateWith { owner -> trashOf(owner, state) }
        if (trashes.values.any { trash -> trash == null || trash == shown.name }) return ask(true)
        leave { keys -> actions.move(MoveMailInput(keys = keys, folder = trashes[ownerOf(keys)].orEmpty())) }
    }

    fun erase() {
        ask(false)
        leave(actions.erase::invoke)
    }

    fun keep() {
        ask(false)
    }

    private fun ask(isErasing: Boolean) {
        store.update { state -> state.copy(isErasing = isErasing) }
    }

    private fun mark(mark: MailMark, isSet: Boolean) {
        val keys = store.picked.ifEmpty { return }
        val _ = store.launch {
            val done = perAccount(keys) { part -> actions.mark(MarkMailInput(keys = part, mark = mark, isSet = isSet)) }
            store.update { state -> state.marked(keys = done, mark = mark, isSet = isSet) }
            settle()
        }
    }

    private fun leave(action: suspend (List<MailKey>) -> Problem?) {
        val keys = store.picked.ifEmpty { return }
        val _ = store.launch {
            val done = perAccount(keys, action)
            if (done.isNotEmpty()) gone(done)
        }
    }

    private suspend fun perAccount(keys: Set<MailKey>, action: suspend (List<MailKey>) -> Problem?): Set<MailKey> {
        val parts = keys.groupBy { key -> key.account }.values
        val results = parts.map { part -> part to action(part) }
        val done = results.filter { (_, problem) -> problem == null }.flatMap { (part, _) -> part }
        results.firstNotNullOfOrNull { (_, problem) -> problem }?.let(store::fail)
        return done.toSet()
    }

    private fun trashOf(account: String, state: MailState): String? {
        val folders = state.folders[account].orEmpty()
        return folders.firstOrNull { folder -> folder.role == FolderRole.Trash }?.name
    }

    private fun ownerOf(keys: List<MailKey>): String = keys.first().account

    private fun gone(keys: Set<MailKey>) {
        val before = store.state.value
        val isNext = before.pick.keys == keys && before.preferences.isAdvancing
        val next = nextOf(keys, MailListing.of(before).order).takeIf { isNext }
        store.update { state ->
            state.copy(
                mails = state.mails.filterNot { mail -> mail.key in keys },
                total = (state.total - keys.size).coerceAtLeast(0),
                pick = state.pick.without(keys),
                content = state.content?.takeIf { content -> content.key !in keys },
                isReading = false,
            )
        }
        settle()
        next?.let(picks::show)
        onLeft()
    }

    private fun nextOf(keys: Set<MailKey>, order: List<MailKey>): MailKey? {
        val last = order.indexOfLast { key -> key in keys }
        val after = order.drop(last + 1).firstOrNull()
        return after ?: order.lastOrNull { key -> key !in keys }
    }
}
