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

package com.davils.kide.engine.core.data.service.project

import com.davils.kide.engine.core.fixture.project.tree
import com.davils.kide.engine.core.fixture.project.withFiles
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe

class ProjectWriterTest : FunSpec({
    context("a project that cannot be put in its place") {
        test("leaves what is there as it was, and nothing of its own") {
            val work = tempdir()
            val state = tempdir()
            work.resolve("taken").mkdir() shouldBe true
            work.resolve("taken/kept.txt").writeText("kept")
            withFiles(state) { files, scope ->
                val writer = ProjectWriter(files = files, project = ProjectFiles(files = files, scope = scope))
                val target = work.toPath().resolve("taken")
                writer.write(target = target, name = "Nori", content = emptyList()) shouldBe false
                work.tree() shouldBe mapOf("taken/kept.txt" to "kept")
                state.tree().keys.filter { path -> "projects" in path } shouldBe emptyList()
            }
        }
    }
})
