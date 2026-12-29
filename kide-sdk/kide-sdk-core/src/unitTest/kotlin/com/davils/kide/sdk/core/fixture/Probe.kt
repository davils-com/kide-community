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

package com.davils.kide.sdk.core.fixture

import com.davils.kide.sdk.core.plugin.PluginScope
import com.davils.konfig.store.Config
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText

internal class Probe(val scope: PluginScope, val settings: Config<ProbeSettings>) {
    var isClosed: Boolean = false
        private set

    var triggered: Int = 0
        private set

    suspend fun ask(): String = scope.http.get(settings.value.value.address).bodyAsText()

    fun trigger() {
        triggered += 1
    }

    fun close() {
        isClosed = true
    }
}
