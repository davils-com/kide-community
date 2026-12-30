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

package com.davils.kide.engine.core.presentation.window.settings.slot

import com.davils.kide.engine.core.domain.model.log.LogVerbosity
import com.davils.kide.engine.core.presentation.composable.slot.PageLink
import com.davils.kide.engine.core.presentation.window.settings.controller.log.LogController
import com.davils.kide.engine.core.presentation.window.settings.controller.log.LogState
import com.davils.kide.sdk.core.page.PageAccess
import com.davils.kide.sdk.core.page.log.LogPage
import com.davils.kide.sdk.core.page.log.LogPageState
import com.davils.kore.kheck.LogLevel
import kotlinx.coroutines.flow.StateFlow

internal class PluginLogPage(
    private val link: PageLink<LogPageState>,
    private val access: PageAccess,
    private val controller: LogController,
) : LogPage {
    override val state: StateFlow<LogPageState> get() = link.state

    override fun record(level: LogLevel) {
        link.change(access) {
            val verbosity = controller.state.value.protocol.verbosity
            if (!verbosity.isEnforced) controller.record(verbosityOf(level))
        }
    }

    override fun keepFor(days: Int) {
        link.change(access) {
            val protocol = controller.state.value.protocol
            val limit = protocol.keeping?.run { this.days }
            if (limit?.isEnforced == false) controller.keepFor(days)
        }
    }

    override fun keepAtMost(mebibytes: Int) {
        link.change(access) {
            val protocol = controller.state.value.protocol
            val limit = protocol.keeping?.run { this.mebibytes }
            if (limit?.isEnforced == false) controller.keepAtMost(mebibytes)
        }
    }
}

internal fun sharedOf(state: LogState): LogPageState {
    val protocol = state.protocol
    return LogPageState(
        level = protocol.verbosity.shared(::levelOf),
        days = protocol.keeping?.run { days.shared { limit -> limit } },
        mebibytes = protocol.keeping?.run { mebibytes.shared { limit -> limit } },
    )
}

private fun levelOf(verbosity: LogVerbosity): LogLevel = when (verbosity) {
    LogVerbosity.Off -> LogLevel.Off
    LogVerbosity.Error -> LogLevel.Error
    LogVerbosity.Warning -> LogLevel.Warn
    LogVerbosity.Info -> LogLevel.Info
    LogVerbosity.Debug -> LogLevel.Debug
    LogVerbosity.Trace -> LogLevel.Trace
}

private fun verbosityOf(level: LogLevel): LogVerbosity =
    LogVerbosity.entries.first { verbosity -> levelOf(verbosity) == level }
