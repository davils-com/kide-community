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

package com.davils.kide.plugin.mail.presentation.composer

import com.davils.kide.plugin.mail.domain.model.account.Account
import com.davils.kide.plugin.mail.domain.model.account.Signature
import com.davils.kide.plugin.mail.domain.model.draft.Draft
import com.davils.kide.plugin.mail.domain.model.mail.Attachment
import com.davils.kide.plugin.mail.domain.model.mail.MailKey
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kiro.ui.transfer.content.TransferFile
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.size.DataSize
import com.davils.kore.core.size.mebibytes
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.io.bytestring.ByteString
import java.net.URLConnection
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

internal class Composer(
    val id: String,
    private val actions: ComposerActions,
    private val launch: (suspend () -> Unit) -> Unit,
    private val pause: Duration = PAUSE,
    private val onDone: (account: String, isLeaving: Boolean) -> Unit = { _, _ -> },
) {
    private val states: MutableStateFlow<ComposerState> = MutableStateFlow(ComposerState())
    private val storing: Mutex = Mutex()

    val state: StateFlow<ComposerState> = states.asStateFlow()

    val stored: MailKey?
        get() {
            val current = state.value
            return current.draft.stored
        }

    suspend fun start() {
        val accounts = actions.accounts(Unit)
        val first = accounts.current().firstOrNull()
        val draft = actions.find(id) ?: Draft(account = first?.id.orEmpty())
        states.update { state ->
            state.copy(
                accounts = accounts.current(),
                draft = draft,
                to = Recipients.textOf(draft.to),
                cc = Recipients.textOf(draft.cc),
                bcc = Recipients.textOf(draft.bcc),
            )
        }
        coroutineScope {
            launch { saveAfterPauses() }
            val known = accounts.changes.combine(actions.contacts(Unit).changes, ::Pair)
            known.collect { [found, contacts] ->
                states.update { state -> state.copy(accounts = found, contacts = contacts) }
            }
        }
    }

    fun from(account: Account) {
        change { state ->
            val before = state.account?.sign ?: Signature("")
            val text = before.replacedIn(letter = state.draft.text, next = account.sign)
            state.copy(draft = state.draft.copy(account = account.id, text = text))
        }
    }

    fun to(text: String) {
        change { state -> state.copy(to = text) }
    }

    fun cc(text: String) {
        change { state -> state.copy(cc = text) }
    }

    fun bcc(text: String) {
        change { state -> state.copy(bcc = text) }
    }

    fun subject(text: String) {
        change { state -> state.copy(draft = state.draft.copy(subject = text)) }
    }

    fun text(text: String) {
        change { state -> state.copy(draft = state.draft.copy(text = text)) }
    }

    fun attach(files: List<TransferFile>): Boolean {
        val isTaken = files.isNotEmpty() && state.value.isEditable
        if (isTaken) launch { files.forEach { file -> add(file) } }
        return isTaken
    }

    fun detach(attachment: Attachment) {
        change { state -> state.copy(draft = state.draft.copy(attachments = state.draft.attachments - attachment)) }
    }

    fun send() {
        val before = states.getAndUpdate { state ->
            state.takeUnless(ComposerState::isEditable) ?: state.copy(isSending = true, problem = null)
        }
        if (before.isEditable) launch { storing.withLock { deliver() } }
    }

    suspend fun save(): Boolean = withContext(NonCancellable) { storing.withLock { store() } }

    suspend fun erase() {
        states.update { state -> state.copy(isErased = true) }
        storing.withLock {
            val draft = state.value.draft
            draft.stored?.let { key ->
                val _ = actions.erase(listOf(key))
                onDone(draft.account, false)
            }
        }
    }

    private suspend fun saveAfterPauses() {
        val revisions = state.map { found -> found.revision }.distinctUntilChanged()
        revisions.collectLatest { revision ->
            delay(pause)
            if (revision > 0) save()
        }
    }

    private suspend fun store(): Boolean {
        val current = state.value
        if (!current.isUnsaved) return true
        states.update { state -> state.copy(isSaving = true) }
        return when (val stored = actions.save(current.written)) {
            is Outcome.Failure -> {
                states.update { state -> state.copy(isSaving = false, problem = stored.failure) }
                false
            }

            is Outcome.Success -> {
                states.update { state ->
                    val draft = state.draft.copy(stored = stored.value)
                    state.copy(draft = draft, saved = current.revision, isSaving = false, problem = null)
                }
                onDone(current.draft.account, false)
                true
            }
        }
    }

    private suspend fun deliver() {
        val draft = state.value.written
        val delivery = actions.send(draft)
        states.update { state -> state.copy(isSending = false, isSent = delivery.isSent, problem = delivery.problem) }
        if (delivery.isSent) onDone(draft.account, delivery.problem == null)
    }

    private suspend fun add(file: TransferFile) {
        when (val read = file.readBytes(LARGEST)) {
            is Outcome.Failure -> {
                states.update { state -> state.copy(problem = Problem.TooLarge) }
            }

            is Outcome.Success -> {
                change { state ->
                    val type = URLConnection.guessContentTypeFromName(file.name) ?: UNKNOWN
                    val added = Attachment(name = file.name, type = type, content = ByteString(read.value))
                    state.copy(draft = state.draft.copy(attachments = state.draft.attachments + added))
                }
            }
        }
    }

    private fun change(edit: (ComposerState) -> ComposerState) {
        states.update { state ->
            state.takeUnless(ComposerState::isEditable)
                ?: edit(state).copy(revision = state.revision + 1, problem = null)
        }
    }

    private companion object {
        const val UNKNOWN: String = "application/octet-stream"
        val LARGEST: DataSize = 25.mebibytes
        val PAUSE: Duration = 3.seconds
    }
}
