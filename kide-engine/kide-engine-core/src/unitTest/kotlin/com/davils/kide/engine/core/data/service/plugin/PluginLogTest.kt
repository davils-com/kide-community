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

package com.davils.kide.engine.core.data.service.plugin

import com.davils.kaddon.testing.RecordingLogger
import com.davils.kide.engine.core.data.dto.plugin.FaultKind
import com.davils.kide.engine.core.data.dto.plugin.PluginFault
import com.davils.kide.engine.core.fixture.PingRecord
import com.davils.kore.kheck.LogLevel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class PluginLogTest : FunSpec({
    context("the log of the plugins") {
        test("warns of a start that is less safe than usual") {
            val logger = RecordingLogger()
            val log = PluginLog(logger)
            log.start(isSafeMode = false, isUnsignedAllowed = false)
            log.start(isSafeMode = false, isUnsignedAllowed = true)
            logger.records.map { record -> record.level } shouldBe listOf(LogLevel.Info, LogLevel.Warn)
        }

        test("warns of a plugin that does not run") {
            val logger = RecordingLogger()
            val log = PluginLog(logger)
            log.found(PingRecord)
            log.found(PingRecord.copy(publisher = null, fault = PluginFault(FaultKind.Altered)))
            logger.records.map { record -> record.level } shouldBe listOf(LogLevel.Info, LogLevel.Warn)
        }
    }
})
