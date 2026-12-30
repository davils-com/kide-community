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

package com.davils.kide.engine.core.presentation.window.settings.controller.log

import com.davils.kide.engine.core.domain.model.log.LogKeeping
import com.davils.kide.engine.core.domain.model.log.LogVerbosity
import com.davils.kide.engine.core.domain.usecase.log.ChooseVerbosity
import com.davils.kide.engine.core.domain.usecase.log.LimitLogAge
import com.davils.kide.engine.core.domain.usecase.log.LimitLogSize
import com.davils.kide.engine.core.domain.usecase.log.WatchProtocol
import com.davils.kiro.application.core.controller.StatefulController
import com.davils.kiro.application.core.domain.invoke

internal class LogController(
    private val watchProtocol: WatchProtocol,
    private val chooseVerbosity: ChooseVerbosity,
    private val limitAge: LimitLogAge,
    private val limitSize: LimitLogSize,
) : StatefulController<LogState>(initial = LogState(watchProtocol().current())) {
    override suspend fun onStart() {
        observe(watchProtocol().changes) { state, protocol -> state.copy(protocol = protocol) }
    }

    fun record(verbosity: LogVerbosity) {
        save { chooseVerbosity(verbosity) }
    }

    fun keepFor(days: Int) {
        if (days in LogKeeping.DAYS) save { limitAge(days) }
    }

    fun keepAtMost(mebibytes: Int) {
        if (mebibytes in LogKeeping.MEBIBYTES) save { limitSize(mebibytes) }
    }

    private fun save(change: suspend () -> Boolean) {
        launch {
            val isSaved = change()
            update { state -> state.copy(isFailed = !isSaved) }
        }
    }
}
