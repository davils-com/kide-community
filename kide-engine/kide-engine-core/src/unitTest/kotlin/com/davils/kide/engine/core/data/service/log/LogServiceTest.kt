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

import com.davils.kheck.konfig.loggingConfiguration
import com.davils.kheck.konfig.settings.LoggingSettings
import com.davils.kide.engine.core.data.repository.LogRepository
import com.davils.kide.engine.core.domain.model.Setting
import com.davils.kide.engine.core.domain.model.log.LogKeeping
import com.davils.kide.engine.core.domain.model.log.LogVerbosity
import com.davils.kide.engine.core.fixture.configFile
import com.davils.kide.engine.core.fixture.enforcing
import com.davils.kide.engine.core.fixture.fileOrNull
import com.davils.kide.engine.core.fixture.placesIn
import com.davils.kide.engine.core.fixture.running
import com.davils.kide.engine.core.infrastructure.hostLocationOf
import com.davils.kiro.application.addon.config.Config
import com.davils.kiro.application.core.Application
import com.davils.kore.kheck.debug
import com.davils.kore.kheck.info
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import java.io.File
import com.davils.konfig.store.Config as Store

private const val LOG: String = "kide.log"

private const val SETTINGS: String = "logging.yaml"

private const val BROKEN: String = "level: [\n"

private const val QUIET: String = "a quiet record"

private const val LOUD: String = "a loud record"

private const val MONTH: Int = 30

private const val QUARTER: Int = 90

private const val GIBIBYTE: Int = 1_024

private const val SMALL: Int = 512

private const val PERSON: String = "somebody@example.com"

private const val PASSWORD: String = "hunter2-of-the-test"

private const val YEAR: Int = 365

private val POLICY: String = listOf(
    "level: info",
    "sinks:",
    "  file:",
    "    retention:",
    "      maxAge: 365d",
).joinToString("\n")

private fun Application.settings(): Store<LoggingSettings> {
    val addons = host.addons
    val configs = addons.find(Config).shouldNotBeNull()
    return configs.find(loggingConfiguration).shouldNotBeNull()
}

private fun Application.log(root: File): LogRepository =
    LogRepository(LogService(config = settings(), locate = placesIn(root)::hostLocationOf))

private fun Application.keeping(root: File): LogKeeping {
    val protocol = log(root).protocol.current()
    return protocol.keeping.shouldNotBeNull()
}

private fun Application.mostFiles(): Int? {
    val settings = settings().value
    val file = settings.value.logFile.shouldNotBeNull()
    return file.retention.maxFiles
}

private fun File.log(): String {
    val file = fileOrNull(LOG).shouldNotBeNull()
    return file.readText()
}

class LogServiceTest : FunSpec({
    context("the log of the engine") {
        test("is written to the file the settings show, down to the last record") {
            val root = tempdir()
            running(root) { application -> application.logger.info { LOUD } }
            root.log() shouldContain LOUD
            running(root) { application ->
                File(application.keeping(root).location) shouldBe root.fileOrNull(LOG)
            }
        }

        test("is kept for thirty days and a gibibyte, whatever the number of files") {
            val root = tempdir()
            running(root) { application ->
                val protocol = application.log(root).protocol.current()
                val verbosity = protocol.verbosity
                verbosity.value shouldBe LogVerbosity.Info
                val keeping = application.keeping(root)
                keeping.days.value shouldBe MONTH
                keeping.mebibytes.value shouldBe GIBIBYTE
                application.mostFiles() shouldBe null
            }
        }

        test("holds no password and nothing that names a person") {
            val root = tempdir()
            running(root) { application ->
                application.logger.info {
                    field(name = "password", value = PASSWORD)
                    "password=$PASSWORD of $PERSON"
                }
            }
            val log = root.log()
            log shouldNotContain PASSWORD
            log shouldNotContain PERSON
        }

        test("follows a level at once and at the next start, and writes nothing else to the settings") {
            val root = tempdir()
            running(root) { application ->
                application.logger.debug { QUIET }
                application.log(root).choose(LogVerbosity.Debug) shouldBe true
            }
            running(root) { application ->
                val protocol = application.log(root).protocol.current()
                val verbosity = protocol.verbosity
                verbosity.value shouldBe LogVerbosity.Debug
                application.logger.debug { LOUD }
            }
            val log = root.log()
            log shouldContain LOUD
            log shouldNotContain QUIET
            val text = root.configFile(SETTINGS).readText()
            text shouldContain "level"
            text shouldNotContain "sinks"
        }

        test("keeps its limits for the next start without touching the others") {
            val root = tempdir()
            running(root) { application ->
                val log = application.log(root)
                log.keepFor(QUARTER) shouldBe true
                log.keepAtMost(SMALL) shouldBe true
            }
            running(root) { application ->
                val keeping = application.keeping(root)
                keeping.days.value shouldBe QUARTER
                keeping.mebibytes.value shouldBe SMALL
                application.mostFiles() shouldBe null
            }
            root.configFile(SETTINGS).readText() shouldNotContain "logs://"
        }
    }

    context("settings nobody can read") {
        test("leave the defaults, are said to be unreadable and are not overwritten") {
            val root = tempdir()
            running(root) {}
            root.configFile(SETTINGS).writeText(BROKEN)
            running(root) { application ->
                val log = application.log(root)
                log.protocol.current().isReadable shouldBe false
                application.logger.info { LOUD }
                log.choose(LogVerbosity.Trace) shouldBe false
            }
            root.log() shouldContain LOUD
            root.configFile(SETTINGS).readText() shouldBe BROKEN
        }
    }

    context("the policy of an administrator") {
        test("decides about the level and leaves the rest to the user") {
            val root = tempdir()
            val shared = tempdir().enforcing(name = SETTINGS, text = "level: warn")
            running(root = root, shared = shared) { application ->
                val log = application.log(root)
                val enforced = log.protocol.current()
                enforced.verbosity.isEnforced shouldBe true
                application.keeping(root).days.isEnforced shouldBe false
                log.choose(LogVerbosity.Trace) shouldBe false
                val verbosity = log.protocol.current().verbosity
                verbosity.value shouldBe LogVerbosity.Warning
                log.keepFor(days = 5) shouldBe true
            }
        }

        test("decides how long the log is kept, as the readme shows it") {
            val root = tempdir()
            val shared = tempdir().enforcing(name = SETTINGS, text = POLICY)
            running(root = root, shared = shared) { application ->
                val keeping = application.keeping(root)
                keeping.days shouldBe Setting(value = YEAR, isEnforced = true)
                keeping.mebibytes shouldBe Setting(value = GIBIBYTE)
                application.log(root).keepFor(QUARTER) shouldBe false
            }
        }
    }
})
