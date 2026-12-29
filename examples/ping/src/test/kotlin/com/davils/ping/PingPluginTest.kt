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

import com.davils.katalog.core.file.getOrNull
import com.davils.katalog.core.readText
import com.davils.kide.sdk.testing.testPlugin
import com.davils.kiro.application.addon.filesystem.FileSystem
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

class PingPluginTest {
    @Test
    fun answersWhatTheSettingsSay(): Unit = runBlocking {
        testPlugin(PingPlugin(), settings = "answer: hello\npause: 20") {
            val answer = state.ping()
            assertEquals(expected = "hello", actual = answer.text)
            assertTrue(answer.duration.inWholeMilliseconds >= 20)
            assertEquals(expected = listOf(answer), actual = state.history.value)
        }
    }

    @Test
    fun keepsTheLastTenAnswers(): Unit = runBlocking {
        testPlugin(PingPlugin(), settings = "pause: 0") {
            repeat(12) { state.ping() }
            assertEquals(expected = 10, actual = state.history.value.size)
        }
    }

    @Test
    fun hasAPageAndLeavesNothingBehind(): Unit = runBlocking {
        testPlugin(PingPlugin()) {
            assertTrue(open(PingRoute))
            assertTrue(unload())
        }
    }

    @Test
    fun createsAProject(): Unit = runBlocking {
        testPlugin(PingPlugin()) {
            val project = createProject(template = "notes", name = "Nori")
            val files = checkNotNull(navigation.host.addons.find(FileSystem))
            val readme = files.readText(project.root.resolve("README.md")).getOrNull()
            assertEquals(expected = "# Nori\n\nWhat answered, and how fast.\n", actual = readme)
        }
    }

    @Test
    fun pingsFromTheTray(): Unit = runBlocking {
        testPlugin(PingPlugin(), settings = "pause: 0") {
            assertTrue(tray.choose("Ping"))
            val answers = withTimeout(5.seconds) { state.history.first { history -> history.isNotEmpty() } }
            assertEquals(expected = 1, actual = answers.size)
        }
    }
}
