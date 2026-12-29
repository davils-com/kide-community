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

package com.davils.kide.sdk.core.project

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private val GOOD: List<String> = listOf(
    "nori",
    "Mein Projekt",
    ".editorconfig",
    "a.b.c",
    "console",
    "Größe",
    "x".repeat(255),
)
private val BAD: List<String> = listOf(
    "", " ", ".", "..", "a/b", "a\\b", "a:b", "what?", "tab\t", "end.", "end ", " start", "NUL", "con.txt", "Lpt1",
    "x".repeat(256), "ü".repeat(128),
)

class FileNamesTest : FunSpec({
    context("a name") {
        test("is portable when every system takes it") {
            GOOD.filterNot(::isPortableFileName) shouldBe emptyList()
        }

        test("is refused when one system does not") {
            BAD.filter(::isPortableFileName) shouldBe emptyList()
        }
    }
})
