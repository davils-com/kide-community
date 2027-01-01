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

import com.davils.kide.plugin.mail.domain.model.account.ReadMoment
import com.davils.kide.plugin.mail.domain.model.mail.FolderRole
import com.davils.kide.plugin.mail.domain.model.mail.MailKey
import com.davils.kide.plugin.mail.domain.model.mail.MailMark
import com.davils.kide.plugin.mail.domain.model.mail.MailSummary
import com.davils.kide.plugin.mail.domain.usecase.mail.MarkMailInput
import com.davils.kide.plugin.mail.presentation.composer.Letters
import com.davils.kide.plugin.mail.presentation.mailbox.list.MailListing
import com.davils.kore.core.outcome.Outcome
import kotlinx.coroutines.delay
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal class MailPicks(
    private val store: MailStore,
    private val actions: MailActions,
    private val letters: Letters,
    private val settle: () -> Unit,
) {
    private val order: List<MailKey> get() = MailListing.of(store.state.value).order

    fun open(mail: MailSummary) {
        if (letters.showStored(mail.key)) return
        pick(mail, isResuming = true)
    }

    fun toggle(mail: MailSummary) {
        change { pick -> pick.toggled(mail.key) }
    }

    fun extend(mail: MailSummary) {
        val shown = order
        change { pick -> pick.through(key = mail.key, order = shown) }
    }

    fun all() {
        val shown = order.toSet()
        change { pick -> pick.copy(keys = shown) }
    }

    fun only(mail: MailSummary) {
        if (mail.key !in store.picked) pick(mail)
    }

    fun step(by: Int) {
        val shown = order
        val current = store.picked
        val at = shown.indexOfLast { key -> key in current }
        val end = shown.lastIndex.coerceAtLeast(0)
        val next = shown.getOrNull((at + by).coerceIn(minimumValue = 0, maximumValue = end)) ?: return
        if (next in current && current.size == 1) return
        show(next)
    }

    fun show(key: MailKey) {
        val state = store.state.value
        val mail = state.mails.firstOrNull { found -> found.key == key } ?: return
        pick(mail)
    }

    fun edit() {
        val state = store.state.value
        if (state.folder?.role == FolderRole.Drafts) resume()
    }

    fun resume() {
        val content = store.state.value.content ?: return
        if (letters.showStored(content.key)) return
        val _ = store.launch { letters.open(actions.drafts.resume(content)) }
    }

    fun toggleGroup(id: String) {
        store.update { state -> state.copy(collapsed = state.collapsed.toggled(id)) }
    }

    fun toggleThread(id: String) {
        store.update { state -> state.copy(expanded = state.expanded.toggled(id)) }
    }

    private fun pick(mail: MailSummary, isResuming: Boolean = false) {
        letters.show(null)
        store.update { state ->
            state.copy(pick = MailPick.only(mail.key), content = null, isReading = true, problem = null)
        }
        val _ = store.launch { read(mail, isResuming) }
    }

    private fun change(edit: (MailPick) -> MailPick) {
        letters.show(null)
        store.update { state ->
            val pick = edit(state.pick)
            val content = state.content?.takeIf { found -> found.key == pick.single }
            state.copy(pick = pick, content = content, isReading = false)
        }
        val state = store.state.value
        val single = state.pick.single
        if (state.content == null && single != null) show(single)
    }

    private suspend fun read(mail: MailSummary, isResuming: Boolean) {
        val loaded = actions.read(mail.key)
        if (store.picked != setOf(mail.key)) return
        when (loaded) {
            is Outcome.Failure -> {
                store.fail(loaded.failure)
            }

            is Outcome.Success -> {
                store.update { state -> state.copy(content = loaded.value, isReading = false) }
                if (isResuming) edit()
                if (!mail.isRead) noticed(mail.key)
            }
        }
    }

    private suspend fun noticed(key: MailKey) {
        val moment = store.state.value.preferences.reading
        if (moment == ReadMoment.Delayed) delay(READING)
        if (moment != ReadMoment.Never && store.picked == setOf(key)) markRead(key)
    }

    private suspend fun markRead(key: MailKey) {
        val problem = actions.mark(MarkMailInput(keys = listOf(key), mark = MailMark.Read, isSet = true))
        if (problem != null) return store.fail(problem)
        store.update { state -> state.marked(keys = setOf(key), mark = MailMark.Read, isSet = true) }
        settle()
    }

    private companion object {
        val READING: Duration = 5.seconds
    }
}

private fun Set<String>.toggled(id: String): Set<String> = (this - id).takeIf { id in this } ?: this + id
