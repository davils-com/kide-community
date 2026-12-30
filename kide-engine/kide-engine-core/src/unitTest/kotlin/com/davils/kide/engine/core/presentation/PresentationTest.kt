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

package com.davils.kide.engine.core.presentation

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import java.nio.file.Path
import kotlin.io.path.Path
import kotlin.io.path.invariantSeparatorsPathString
import kotlin.io.path.readLines
import kotlin.io.path.relativeTo
import kotlin.io.path.walk

private const val PACKAGE: String = "com.davils.kide.engine.core.presentation"

private val SOURCES: Path = Path("src/main/kotlin").resolve(PACKAGE.replace(oldChar = '.', newChar = '/'))

private val WINDOW: Regex = Regex("""window/([a-z]+)/.*""")

private val WINDOW_IMPORT: Regex = Regex("""import ${Regex.escape(PACKAGE)}\.window\.([a-z]+)\..*""")

private val PAGE: Regex = Regex("""window/[a-z]+/page/[A-Z]\w*Page\.kt""")

private fun placeOf(file: Path): String = file.relativeTo(SOURCES).invariantSeparatorsPathString

private fun windowOf(file: Path): String? {
    val found = WINDOW.matchEntire(placeOf(file)) ?: return null
    return found.groupValues[1]
}

private fun windowsKnownBy(file: Path): Set<String> {
    val imports = file.readLines().mapNotNull(WINDOW_IMPORT::matchEntire)
    return imports.mapTo(mutableSetOf()) { found -> found.groupValues[1] }
}

class PresentationTest : FunSpec({
    val files = SOURCES.walk().toList()

    test("the sources of the presentation are found") {
        files.mapNotNull(::windowOf).shouldNotBeEmpty()
    }

    test("a window knows no other window") {
        val windows = files.filter { file -> windowOf(file) != null }
        val curious = windows.filter { file -> windowsKnownBy(file).any { window -> window != windowOf(file) } }
        curious.map(::placeOf) shouldBe emptyList()
    }

    test("what the windows share knows no window") {
        val shared = files.filter { file -> placeOf(file).startsWith("composable/") }
        val curious = shared.filter { file -> windowsKnownBy(file).isNotEmpty() }
        curious.map(::placeOf) shouldBe emptyList()
    }

    test("the package of the pages holds pages only") {
        val places = files.map(::placeOf).filter { place -> "/page/" in place }
        places.filterNot(PAGE::matches) shouldBe emptyList()
    }
})
