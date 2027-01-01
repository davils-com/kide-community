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

package com.davils.kide.plugin.mail.fixture

import com.davils.kide.plugin.mail.app.MailDesk
import com.davils.kide.plugin.mail.presentation.composer.Composer
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlin.coroutines.coroutineContext
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours

internal suspend fun composing(
    desk: MailDesk,
    dispatcher: CoroutineDispatcher = Dispatchers.Default,
    pause: Duration = 1.hours,
    test: suspend (Composer) -> Unit,
) {
    coroutineScope {
        val starting: (suspend () -> Unit) -> Unit = { block ->
            val _ = launch(dispatcher) { block() }
        }
        val composer = Composer(id = "gone", actions = desk.find(), launch = starting, pause = pause)
        val _ = launch(dispatcher) { composer.start() }
        test(composer)
        coroutineContext.cancelChildren()
    }
}
