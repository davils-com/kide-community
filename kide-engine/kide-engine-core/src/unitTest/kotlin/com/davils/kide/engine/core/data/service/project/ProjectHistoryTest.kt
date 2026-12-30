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

import com.davils.katalog.core.exists
import com.davils.katalog.core.file.getOrNull
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.writeText
import com.davils.kide.engine.core.fixture.project.withFiles
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe

private val PLACE: Path = Path.parse("state://history")
private val KEPT: List<Path> = listOf("manifest", "blobs/1-a").map(PLACE::resolve)

class ProjectHistoryTest : FunSpec({
    context("the former texts of the list") {
        test("are forgotten, unless a write that broke off still needs them") {
            withFiles(tempdir()) { files, _ ->
                val history = ProjectHistory(files = files, place = PLACE)
                val journal = PLACE.child("journal")
                (KEPT + journal).forEach { path -> val _ = files.writeText(path = path, text = "a") }
                history.forget()
                KEPT.map { path -> files.exists(path).getOrNull() } shouldBe listOf(true, true)
                val _ = files.delete(journal)
                history.forget()
                KEPT.map { path -> files.exists(path).getOrNull() } shouldBe listOf(false, false)
            }
        }
    }
})
