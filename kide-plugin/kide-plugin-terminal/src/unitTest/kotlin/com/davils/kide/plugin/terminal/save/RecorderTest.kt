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

package com.davils.kide.plugin.terminal.save

import com.davils.kiro.platform.terminal.TerminalSize
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldNotContain
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TestTimeSource

private const val FEW: Int = 120

private val SIZE: TerminalSize = TerminalSize(columns = 20, rows = 4)

private fun Recorder.say(words: String) {
    val bytes = words.encodeToByteArray()
    take(bytes, bytes.size)
}

class RecorderTest : FunSpec({
    test("writes what the terminal showed and when, and the size") {
        val time = TestTimeSource()
        val recorder = Recorder(time = time)
        recorder.say("before")
        recorder.begin(SIZE)
        recorder.isRunning shouldBe true
        time += 1_500.milliseconds
        recorder.say("a\"\\\u001B")
        recorder.resize(TerminalSize(columns = 30, rows = 5))
        recorder.end().lines() shouldBe listOf(
            """{"version": 2, "width": 20, "height": 4}""",
            """[1.5, "o", "a\u0022\u005c\u001b"]""",
            """[1.5, "r", "30x5"]""",
            "",
        )
        "$recorder" shouldBe "Recorder(isRunning=false)"
    }

    test("keeps a sign whole that comes in parts") {
        val recorder = Recorder(time = TestTimeSource())
        recorder.begin(SIZE)
        "aä€😀".encodeToByteArray().forEach { byte -> recorder.take(byteArrayOf(byte), 1) }
        val lines = recorder.end().lines()
        val parts = lines.drop(1).filter(String::isNotEmpty)
        parts.map { line -> line.substringAfter("\"o\", ") } shouldBe listOf("\"a\"]", "\"ä\"]", "\"€\"]", "\"😀\"]")
    }

    test("stops when it is full and keeps what it has") {
        val recorder = Recorder(most = FEW, time = TestTimeSource())
        recorder.begin(SIZE)
        recorder.say("one")
        recorder.say("x".repeat(FEW))
        recorder.say("two")
        val text = recorder.end()
        text shouldNotContain "two"
        text.trim().lines() shouldHaveSize 2
    }
})
