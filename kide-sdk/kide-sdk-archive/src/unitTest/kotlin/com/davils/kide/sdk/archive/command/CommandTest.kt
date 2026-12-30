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

package com.davils.kide.sdk.archive.command

import com.davils.kide.sdk.archive.fixture.PLUGIN
import com.davils.kide.sdk.archive.fixture.jar
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import java.io.File

private const val VERSION: String = "1.0.0"

class CommandTest : FunSpec({
    context("the commands the plugins of Kide are built with") {
        test("pack a plugin into an archive that Kide takes") {
            val root = tempdir()
            val classes = root.resolve("classes")
            PLUGIN.forEach { (name, text) ->
                val file = classes.resolve(name)
                file.parentFile.mkdirs()
                file.writeText(text)
            }
            val library = root.jar(name = "library.jar", entries = mapOf("com/acme/library/Library.class" to "x"))
            val archive = root.resolve("ping.jar")
            val report = root.resolve("check.txt")
            PackCommand.main(arrayOf(archive.path, "${classes.path}${File.pathSeparator}", library.path, ""))
            CheckCommand.main(arrayOf(archive.path, VERSION, report.path))
            report.readText() shouldBe "Kide takes this plugin.\n"
        }

        test("tell why Kide refuses a plugin") {
            val root = tempdir()
            val archive = root.jar(name = "ping.jar", entries = PLUGIN)
            val report = root.resolve("check.txt")
            val failure = shouldThrow<IllegalStateException> {
                CheckCommand.main(arrayOf(archive.path, "2.0.0", report.path))
            }
            failure.message shouldContain "is not 2.0.0 of the project"
            report.exists() shouldBe false
        }
    }
})
