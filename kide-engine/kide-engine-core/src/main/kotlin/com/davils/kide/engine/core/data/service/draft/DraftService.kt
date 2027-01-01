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

package com.davils.kide.engine.core.data.service.draft

import com.davils.kide.engine.core.data.dto.DraftRecord
import com.davils.kide.engine.core.data.source.DraftSource
import com.davils.kiro.application.core.data.Service
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.liveValueOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

internal class DraftService :
    DraftSource,
    Service {
    private val applying: Mutex = Mutex()

    private val edits: MutableStateFlow<List<DraftEdit>> = MutableStateFlow(emptyList())

    private val failure: MutableStateFlow<Boolean> = MutableStateFlow(false)

    override val records: LiveValue<DraftRecord> = liveValueOf(changes = combine(edits, failure, ::recordOf)) {
        recordOf(edits = edits.value, isFailed = failure.value)
    }

    override suspend fun apply(): Boolean = applying.withLock {
        val ordered = edits.value.sortedByDescending(DraftEdit::isFirst)
        val refused = ordered.filterNot { edit -> isSaved(edit) }
        failure.value = refused.isNotEmpty()
        refused.isEmpty()
    }

    override fun discard() {
        edits.value.forEach(::forget)
        failure.value = false
    }

    fun put(edit: DraftEdit) {
        edits.update { kept -> kept.filterNot(edit::isFor) + edit }
        failure.value = false
    }

    fun withdraw(edit: DraftEdit) {
        edits.update { kept -> kept.filterNot(edit::isFor) }
        failure.value = false
    }

    private suspend fun isSaved(edit: DraftEdit): Boolean {
        val isSaved = edit.save()
        if (isSaved) forget(edit)
        return isSaved
    }

    private fun forget(edit: DraftEdit) {
        edit.forget()
        edits.update { kept -> kept.filterNot { found -> found === edit } }
    }

    private fun recordOf(edits: List<DraftEdit>, isFailed: Boolean): DraftRecord =
        DraftRecord(changes = edits.size, isFailed = isFailed)
}
