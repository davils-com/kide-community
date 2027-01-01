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

import com.davils.kide.plugin.mail.domain.model.mail.MailKey
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.StateFlow

internal class MailStore(
    val state: StateFlow<MailState>,
    val update: ((MailState) -> MailState) -> Unit,
    val launch: (suspend () -> Unit) -> Job,
) {
    val picked: Set<MailKey>
        get() {
            val current = state.value
            return current.pick.keys
        }

    fun fail(problem: Problem) {
        update { state -> state.copy(problem = problem, isLoading = false, isReading = false) }
    }
}
