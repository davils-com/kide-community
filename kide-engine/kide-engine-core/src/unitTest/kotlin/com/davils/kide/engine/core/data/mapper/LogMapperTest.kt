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

package com.davils.kide.engine.core.data.mapper

import com.davils.kide.engine.core.data.dto.log.LogFileRecord
import com.davils.kide.engine.core.data.dto.log.LogRecord
import com.davils.kide.engine.core.domain.model.log.LogKeeping
import com.davils.kide.engine.core.domain.model.log.LogVerbosity
import com.davils.kore.core.size.DataSize
import com.davils.kore.core.size.bytes
import com.davils.kore.core.size.mebibytes
import com.davils.kore.kheck.LogLevel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours

private const val GIBIBYTE: Int = 1_024

private val mapper: LogMapper = LogMapper()

private fun keepingOf(age: Duration? = null, size: DataSize? = null): LogKeeping {
    val file = LogFileRecord(location = "/kide.log", maxAge = age, maxTotalSize = size)
    val protocol = mapper.toDomain(LogRecord(level = LogLevel.Info, file = file))
    return protocol.keeping.shouldNotBeNull()
}

class LogMapperTest : FunSpec({
    context("the log") {
        test("keeps every level on its way to the settings and back") {
            val found = LogVerbosity.entries.map { entry ->
                mapper.toDomain(LogRecord(level = mapper.levelOf(entry), file = null)).verbosity.value
            }
            found shouldBe LogVerbosity.entries
        }

        test("counts whole days and rounds a part of a day up") {
            keepingOf(age = 2.days).days.value shouldBe 2
            keepingOf(age = 36.hours).days.value shouldBe 2
            keepingOf(age = Duration.INFINITE).days.value shouldBe Int.MAX_VALUE
        }

        test("counts whole mebibytes and rounds a part of one up") {
            keepingOf(size = GIBIBYTE.mebibytes).mebibytes.value shouldBe GIBIBYTE
            keepingOf(size = 1.bytes).mebibytes.value shouldBe 1
        }

        test("has no limit where the settings name none, and nothing to keep without a file") {
            val keeping = keepingOf()
            keeping.days.value shouldBe null
            keeping.mebibytes.value shouldBe null
            mapper.toDomain(LogRecord(level = LogLevel.Info, file = null)).keeping shouldBe null
        }
    }
})
