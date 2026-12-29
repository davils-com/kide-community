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

package com.davils.kide.engine.core.presentation.settings.controller.log

import com.davils.kide.engine.core.data.repository.LogRepository
import com.davils.kide.engine.core.domain.model.log.LogKeeping
import com.davils.kide.engine.core.domain.model.log.LogVerbosity
import com.davils.kiro.application.core.controller.Controller
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

internal class LogController(private val repository: LogRepository, private val scope: CoroutineScope) :
    Controller<LogState>(initial = LogState(repository.current())) {
    init {
        val _ = scope.launch {
            repository.changes.collect { protocol -> update { state -> state.copy(protocol = protocol) } }
        }
    }

    fun record(verbosity: LogVerbosity) {
        save { repository.choose(verbosity) }
    }

    fun keepFor(days: Int) {
        if (days in LogKeeping.DAYS) save { repository.keepFor(days) }
    }

    fun keepAtMost(mebibytes: Int) {
        if (mebibytes in LogKeeping.MEBIBYTES) save { repository.keepAtMost(mebibytes) }
    }

    private fun save(change: suspend () -> Boolean) {
        val _ = scope.launch {
            val isSaved = change()
            update { state -> state.copy(isFailed = !isSaved) }
        }
    }
}
