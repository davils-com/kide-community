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

package com.davils.kide.sdk.core.project.template

import com.davils.kaddon.core.addon.AddonId
import com.davils.kide.sdk.core.fixture.BrokenPlugin
import com.davils.kide.sdk.core.fixture.CollectedTemplates
import com.davils.kide.sdk.core.fixture.hosted
import com.davils.kide.sdk.core.fixture.load
import com.davils.kide.sdk.core.fixture.unload
import com.davils.kiro.application.testing.TestNavigation
import com.davils.kiro.translation.core.message.Message
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlinx.io.bytestring.ByteString
import kotlinx.io.bytestring.decodeToString
import kotlinx.io.bytestring.encodeToByteString

private val ID: AddonId = AddonId("com.davils.probe")
private val TITLE: Message = Message.of("Library")
private val EMPTY: ByteString = "".encodeToByteString()
private val REFUSED: List<String> = listOf(
    "", "..", "../outside", "src/../../outside", "src/NUL", "a:b", ".git/hooks/pre-commit", ".GIT/config",
    ".kide/project.yaml",
)

private fun templates(navigation: TestNavigation): List<ProjectTemplate> {
    val found = navigation.host.addons.find(CollectedTemplates)
    val extensions = found.shouldNotBeNull().values.value
    return extensions.map { extension -> extension.value }
}

class ProjectTemplateTest : FunSpec({
    context("a template of a plugin") {
        test("describes the files of a project, comes with the plugin and goes with it") {
            hosted(root = tempdir()) { navigation ->
                val plugin = BrokenPlugin {
                    start {}
                    projectTemplate(id = "library", title = TITLE) { _ ->
                        text(path = "README.md", text = listOf("# $name", "", "Hello", "").joinToString("\r\n"))
                    }
                }
                navigation.load(plugin).failureOrNull() shouldBe null
                val template = templates(navigation).single()
                "$template" shouldBe "ProjectTemplate(com.davils.probe.library)"
                template.title shouldBe TITLE
                template.description shouldBe null
                val file = template.filesOf("Nori").single()
                file.content.decodeToString() shouldBe listOf("# Nori", "", "Hello", "").joinToString("\n")
                "$file" shouldBe "ProjectFile(README.md, 14 bytes)"
                navigation.unload(ID)?.isClean shouldBe true
                templates(navigation) shouldBe emptyList()
                shouldThrow<IllegalStateException> { template.filesOf("Nori") }
            }
        }

        test("has an id in lower case that no other one of the plugin has") {
            hosted(root = tempdir()) { navigation ->
                val shouting = BrokenPlugin {
                    start {}
                    projectTemplate(id = "Library", title = TITLE) { _ -> }
                }
                navigation.load(shouting).failureOrNull() shouldNotBe null
                val twice = BrokenPlugin {
                    start {}
                    repeat(2) { projectTemplate(id = "library", title = TITLE) { _ -> } }
                }
                navigation.load(twice).failureOrNull() shouldNotBe null
                templates(navigation) shouldBe emptyList()
            }
        }
    }

    context("the files of a template") {
        test("stay in the project, away from Git and Kide, and have names every system takes") {
            REFUSED.forEach { path ->
                val builder = ProjectTemplateBuilder("Nori")
                shouldThrow<IllegalArgumentException> { builder.file(path, EMPTY) }
                builder.build() shouldBe emptyList()
            }
        }

        test("never share a place, also not in upper and lower case or as file and directory") {
            val builder = ProjectTemplateBuilder("Nori")
            builder.file("src/Main.kt", EMPTY)
            listOf("src/main.kt", "src", "src/Main.kt/more").forEach { path ->
                shouldThrow<IllegalArgumentException> { builder.file(path, EMPTY) }
            }
            builder.file("src/Main.kts", EMPTY)
            val paths = builder.build().map { file -> "${file.path}" }
            paths shouldBe listOf("src/Main.kt", "src/Main.kts")
        }

        test("have a limit in number and in size") {
            val many = ProjectTemplateBuilder("Nori")
            repeat(ProjectTemplateBuilder.MAX_FILES) { number -> many.file("$number.txt", EMPTY) }
            shouldThrow<IllegalArgumentException> { many.file("more.txt", EMPTY) }
            val large = ProjectTemplateBuilder("Nori")
            val bytes = ByteString(ByteArray(ProjectTemplateBuilder.MAX_BYTES.toInt()))
            large.file("large.bin", bytes)
            shouldThrow<IllegalArgumentException> { large.text(path = "more.txt", text = "x") }
        }

        test("are equal when their place and what they hold are") {
            val files = listOf("a", "a", "b").map { text ->
                val builder = ProjectTemplateBuilder("Nori")
                builder.text("a.txt", text)
                builder.build().single()
            }
            files[0] shouldBe files[1]
            files[0].hashCode() shouldBe files[1].hashCode()
            files[0] shouldNotBe files[2]
        }
    }
})
