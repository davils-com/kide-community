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

package com.davils.kide.engine.core.presentation.settings.controller.log

import com.davils.kide.engine.core.data.dto.log.LogFileRecord
import com.davils.kide.engine.core.data.dto.log.LogRecord
import com.davils.kide.engine.core.data.mock.LogMock
import com.davils.kide.engine.core.data.repository.LogRepository
import com.davils.kide.engine.core.domain.model.log.LogVerbosity
import com.davils.kide.engine.core.fixture.scoped
import com.davils.kore.kheck.LogLevel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first
import kotlin.time.Duration.Companion.days

private val record: LogRecord = LogRecord(
    level = LogLevel.Info,
    file = LogFileRecord(location = "/logs/kide.log", maxAge = 30.days, maxTotalSize = null),
)

class LogControllerTest : FunSpec({
    context("the controller of the log") {
        test("changes the level and the limits") {
            scoped { scope ->
                val controller = LogController(repository = LogRepository(LogMock(record)), scope = scope)
                controller.record(LogVerbosity.Trace)
                controller.keepFor(days = 7)
                controller.keepAtMost(mebibytes = 256)
                val _ = controller.state.first { state ->
                    val keeping = state.protocol.keeping.shouldNotBeNull()
                    val isKept = keeping.days.value == 7 && keeping.mebibytes.value == 256
                    isKept && state.protocol.verbosity.value == LogVerbosity.Trace
                }
            }
        }

        test("tells that a change was not saved and keeps the value") {
            scoped { scope ->
                val source = LogMock(record = record, isWritable = false)
                val controller = LogController(repository = LogRepository(source), scope = scope)
                controller.record(LogVerbosity.Off)
                val failed = controller.state.first { state -> state.isFailed }
                failed.protocol.verbosity.value shouldBe LogVerbosity.Info
            }
        }

        test("asks for no limit outside its range") {
            scoped { scope ->
                val source = LogMock(record = record, isWritable = false)
                val controller = LogController(repository = LogRepository(source), scope = scope)
                controller.keepFor(days = 0)
                controller.keepAtMost(mebibytes = 0)
                controller.state.value.isFailed shouldBe false
            }
        }
    }
})
