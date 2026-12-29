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

package com.davils.kide.engine.core.infrastructure

import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.java.Java
import io.ktor.client.plugins.HttpTimeout

private const val CONNECT_TIMEOUT: Long = 10_000
private const val REQUEST_TIMEOUT: Long = 60_000

internal class SharedHttp {
    private val engine: HttpClientEngine = Java.create()

    val client: HttpClient = HttpClient(engine) {
        install(HttpTimeout) {
            connectTimeoutMillis = CONNECT_TIMEOUT
            requestTimeoutMillis = REQUEST_TIMEOUT
        }
    }

    fun release() {
        client.close()
        engine.close()
    }
}
