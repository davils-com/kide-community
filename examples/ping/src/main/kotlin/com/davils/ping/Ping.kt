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

package com.davils.ping

import com.davils.kide.sdk.core.plugin.PluginScope
import com.davils.konfig.store.Config
import io.ktor.client.request.get
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.io.IOException
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeSource

private const val KEPT: Int = 10

class Ping(private val kide: PluginScope, private val settings: Config<PingSettings>) {
    private val answers: MutableStateFlow<List<Answer>> = MutableStateFlow(emptyList())

    val history: StateFlow<List<Answer>> = answers.asStateFlow()

    fun start() {
        val _ = kide.scope.launch { check() }
    }

    suspend fun check(): Answer {
        val current = settings.value.value
        val mark = TimeSource.Monotonic.markNow()
        val status = withTimeoutOrNull(current.timeout.seconds) { statusOf(current.address) }
        val answer = Answer(address = current.address, status = status, duration = mark.elapsedNow())
        answers.update { known -> (listOf(answer) + known).take(KEPT) }
        return answer
    }

    private suspend fun statusOf(address: String): Int? = try {
        kide.http.get(address).status.value
    } catch (_: IOException) {
        null
    }
}
