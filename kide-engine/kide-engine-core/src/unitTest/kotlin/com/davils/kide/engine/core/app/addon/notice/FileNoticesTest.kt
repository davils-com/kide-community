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

package com.davils.kide.engine.core.app.addon.notice

import com.davils.kide.engine.core.fixture.configFile
import com.davils.kide.engine.core.fixture.running
import com.davils.kide.engine.core.fixture.told
import com.davils.kiro.application.core.Application
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import java.io.File
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val BROKEN: String = "mode: ["

private const val NEWER: String = "\$version: 9\nmode: dark\n"

private const val APPEARANCE: String = "appearance.yaml"

private const val THEME: String = "themes/night.yaml"

private val PATIENCE: Duration = 20.seconds

private val Application.titles: List<String>
    get() {
        val formats = Formats(Language.Root)
        return told.map { notice -> notice.title.text(formats) }
    }

private suspend fun rootWith(root: File, files: Map<String, String>): File {
    running(root) { _ -> }
    files.forEach { [name, text] ->
        val file = root.configFile(name)
        file.parentFile.mkdirs()
        file.writeText(text)
    }
    return root
}

class FileNoticesTest : FunSpec({
    context("a file of the settings that Kide cannot use") {
        test("is told in the bell at the start and stays as it is") {
            val texts = mapOf(APPEARANCE to BROKEN, THEME to BROKEN)
            val root = rootWith(tempdir(), texts)
            running(root) { application ->
                eventually(PATIENCE) {
                    application.titles shouldContainExactlyInAnyOrder
                        listOf("appearance.yaml has a mistake", "night.yaml has a mistake")
                }
            }
            texts.forEach { [name, text] -> root.configFile(name).readText() shouldBe text }
        }

        test("is told when it comes from a newer Kide, and is never written to") {
            val texts = mapOf(APPEARANCE to NEWER, THEME to NEWER)
            val root = rootWith(tempdir(), texts)
            running(root) { application ->
                eventually(PATIENCE) {
                    application.titles shouldContainExactlyInAnyOrder
                        listOf("appearance.yaml comes from a newer Kide", "night.yaml comes from a newer Kide")
                }
            }
            texts.forEach { [name, text] -> root.configFile(name).readText() shouldBe text }
        }

        test("is told while Kide runs") {
            val root = rootWith(tempdir(), emptyMap())
            running(root) { application ->
                root.configFile(APPEARANCE).writeText(BROKEN)
                eventually(PATIENCE) { application.titles shouldBe listOf("appearance.yaml has a mistake") }
            }
        }
    }
})
