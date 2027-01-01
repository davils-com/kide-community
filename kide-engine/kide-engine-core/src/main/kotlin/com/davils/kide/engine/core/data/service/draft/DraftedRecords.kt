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

import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.liveValueOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update

internal class DraftedRecords<T>(
    private val stored: LiveValue<T>,
    private val draft: DraftService,
    private val isFirst: Boolean = false,
) {
    private val changes: MutableStateFlow<Map<String, (T) -> T>> = MutableStateFlow(emptyMap())

    val records: LiveValue<T> = liveValueOf(changes = combine(stored.changes, changes, ::draftedOf)) {
        draftedOf(record = stored.current(), changes = changes.value)
    }

    fun write(name: String, save: suspend () -> Boolean, change: (T) -> T): Boolean {
        val record = stored.current()
        val isChanged = change(record) != record
        val edit = editOf(name = name, save = save, change = change)
        if (!isChanged) {
            withdraw(edit)
            return true
        }
        changes.update { kept -> kept + (name to change) }
        draft.put(edit)
        return true
    }

    fun withdraw(name: String) {
        withdraw(editOf(name = name, save = { true }) { record -> record })
    }

    private fun withdraw(edit: DraftEdit) {
        changes.update { kept -> kept - edit.name }
        draft.withdraw(edit)
    }

    private fun editOf(name: String, save: suspend () -> Boolean, change: (T) -> T): DraftEdit = DraftEdit(
        owner = this,
        name = name,
        isFirst = isFirst,
        save = save,
        forget = { changes.update { kept -> kept.filterNot { [key, found] -> key == name && found === change } } },
    )

    private fun draftedOf(record: T, changes: Map<String, (T) -> T>): T =
        changes.values.fold(record) { drafted, change -> change(drafted) }
}
