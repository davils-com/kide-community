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

import com.davils.kide.sdk.testing.testPlugin
import io.ktor.client.engine.mock.respondOk
import kotlinx.coroutines.runBlocking
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PingPluginTest {
    @Test
    fun asksTheAddressOfTheSettings(): Unit = runBlocking {
        testPlugin(PingPlugin(), http = { _ -> respondOk() }, settings = "address: https://example.com/health") {
            val answer = state.check()
            assertEquals(expected = 200, actual = answer.status)
            assertEquals(expected = listOf(answer), actual = state.history.value)
            assertEquals(expected = "https://example.com/health", actual = requests.single().url.toString())
        }
    }

    @Test
    fun tellsThatNobodyAnswers(): Unit = runBlocking {
        testPlugin(PingPlugin(), http = { _ -> throw IOException("refused") }) {
            assertNull(state.check().status)
        }
    }

    @Test
    fun hasAPageAndLeavesNothingBehind(): Unit = runBlocking {
        testPlugin(PingPlugin()) {
            assertTrue(open(PingRoute))
            assertTrue(unload())
        }
    }
}
