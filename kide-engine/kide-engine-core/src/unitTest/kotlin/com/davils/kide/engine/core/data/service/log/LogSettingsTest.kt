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

package com.davils.kide.engine.core.data.service.log

import com.davils.kheck.core.sink.LogOverflow
import com.davils.kheck.katalog.Durability
import com.davils.kheck.katalog.LockMode
import com.davils.kheck.katalog.LogCompression
import com.davils.kheck.konfig.settings.EnrichmentSettings
import com.davils.kheck.konfig.settings.FileSinkSettings
import com.davils.kheck.konfig.settings.FormatSettings
import com.davils.kheck.konfig.settings.FormatType
import com.davils.kheck.konfig.settings.IntakeSettings
import com.davils.kheck.konfig.settings.IntegritySettings
import com.davils.kheck.konfig.settings.LoggerSettings
import com.davils.kheck.konfig.settings.LoggingSettings
import com.davils.kheck.konfig.settings.MaskingSettings
import com.davils.kheck.konfig.settings.RetentionSettings
import com.davils.kheck.konfig.settings.RotationSettings
import com.davils.kheck.konfig.settings.SamplingSettings
import com.davils.kore.core.size.mebibytes
import com.davils.kore.kheck.LogLevel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import java.lang.reflect.Modifier
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.seconds

private val retention: RetentionSettings = RetentionSettings(maxFiles = 7, maxAge = 3.days, maxTotalSize = 5.mebibytes)

private val file: FileSinkSettings = FileSinkSettings(
    path = "logs://kide.log",
    rotation = RotationSettings(maxSize = 2.mebibytes),
    retention = retention,
    compression = LogCompression.None,
    durability = Durability.OnClose,
    lock = LockMode.entries.last(),
    lockTimeout = 4.seconds,
    maxWrite = 6.mebibytes,
    level = LogLevel.Warn,
    format = FormatSettings(type = FormatType.Json),
    overflow = LogOverflow.DropOldest,
    capacity = 8,
    maxBatch = 9,
    markers = listOf("audit"),
    isExclusive = true,
    fallback = "console",
    integrity = IntegritySettings(),
)

private val settings: LoggingSettings = LoggingSettings(
    level = LogLevel.Info,
    loggers = mapOf("kide" to LoggerSettings(level = LogLevel.Debug)),
    masking = MaskingSettings(keys = listOf("iban")),
    sampling = SamplingSettings(rate = 0.5),
    intake = IntakeSettings(capacity = 10),
    enrichment = EnrichmentSettings(isHostnameIncluded = true),
    sinks = mapOf(LOG_FILE to file),
)

private fun unchangedIn(sample: Any, plain: Any): List<String> {
    val getters = sample.javaClass.declaredMethods.filter { method ->
        method.parameterCount == 0 && (method.name.startsWith("get") || method.name.startsWith("is"))
    }
    val public = getters.filter { method -> Modifier.isPublic(method.modifiers) && !method.isSynthetic }
    return public.filter { method -> method.invoke(sample) == method.invoke(plain) }.map { method -> method.name }
}

class LogSettingsTest : FunSpec({
    context("a changed value of the log") {
        test("is checked with samples that set every option there is") {
            unchangedIn(sample = file, plain = FileSinkSettings()) shouldBe emptyList()
            unchangedIn(sample = settings, plain = LoggingSettings()) shouldBe emptyList()
        }

        test("leaves everything else as it was") {
            settings.withLevel(LogLevel.Info) shouldBe settings
            settings.withMaxAge(3.days) shouldBe settings
            settings.withMaxTotalSize(5.mebibytes) shouldBe settings
        }

        test("is the one that was asked for") {
            settings.withLevel(LogLevel.Trace).level shouldBe LogLevel.Trace
            settings.withMaxAge(9.days).logFile?.retention shouldBe
                RetentionSettings(maxFiles = 7, maxAge = 9.days, maxTotalSize = 5.mebibytes)
            settings.withMaxTotalSize(1.mebibytes).logFile?.retention shouldBe
                RetentionSettings(maxFiles = 7, maxAge = 3.days, maxTotalSize = 1.mebibytes)
        }

        test("changes nothing without a file") {
            val plain = LoggingSettings(level = LogLevel.Info)
            plain.withMaxAge(9.days) shouldBe plain
        }
    }
})
