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

package com.davils.kide.engine.core.app.addon.log

import com.davils.kheck.core.format.plain.plain
import com.davils.kheck.core.record.LogCause
import com.davils.kheck.core.record.LogRecord
import com.davils.kheck.core.record.LogSource
import com.davils.kheck.core.style.ColorDepth
import com.davils.kore.kheck.LogLevel
import com.davils.kore.kheck.LoggerName
import com.davils.kore.kheck.record.LogValue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import kotlin.time.Instant

private const val GREY: String = "90"
private const val RED: String = "31"
private const val TYPE: String = "IllegalStateException"
private const val FAILURE: String = "The file is gone"

private val Painted: Regex = Regex("\u001B\\[([0-9;]+)m([^\u001B]*)")

private fun recordOf(level: LogLevel, cause: LogCause? = null): LogRecord = LogRecord(
    sequence = 1L,
    timestamp = Instant.fromEpochSeconds(0L),
    level = level,
    source = LogSource(logger = LoggerName("kide.Files"), thread = "worker", caller = null),
    message = "Saved",
    fields = mapOf("count" to LogValue.Integer(1L)),
    cause = cause,
)

private fun written(record: LogRecord, depth: ColorDepth = ColorDepth.Ansi16): String {
    val format = plain { theme = ConsoleTheme }
    val encoder = format.encoder(depth)
    return buildString { encoder.encode(record = record, out = this) }
}

private fun colorsOf(record: LogRecord): Map<String, String> = Painted.findAll(written(record)).associate { match ->
    val (color, text) = match.destructured
    text.trim() to color
}

class ConsoleThemeTest : FunSpec({
    context("the colors of the console") {
        test("tell the parts of a line apart") {
            val colors = colorsOf(recordOf(LogLevel.Info))
            colors["worker"] shouldBe "35"
            colors["kide.Files"] shouldBe "36"
            colors["count"] shouldBe "34"
            colors["1"] shouldBe "32"
            colors.values shouldContain GREY
            colors.values.none { color -> RED in color } shouldBe true
        }

        test("keep red for the level, the message and the type of a failure") {
            val colors = colorsOf(recordOf(level = LogLevel.Error, cause = LogCause(type = TYPE, message = FAILURE)))
            val red = colors.filterValues { color -> RED in color }.keys
            red.map { text -> text.substringAfterLast('.') }.toSet() shouldBe
                setOf("ERROR", "Saved", TYPE)
        }

        test("are not written where nobody shows them") {
            val line = written(record = recordOf(LogLevel.Error), depth = ColorDepth.None)
            Painted.containsMatchIn(line) shouldBe false
        }
    }
})
