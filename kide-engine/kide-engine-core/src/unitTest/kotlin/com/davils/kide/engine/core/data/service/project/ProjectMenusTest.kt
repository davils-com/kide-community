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

import com.davils.katalog.core.file.getOrNull
import com.davils.katalog.core.file.getOrThrow
import com.davils.katalog.core.writeText
import com.davils.kide.engine.core.data.dto.project.MenuShapeRecord
import com.davils.kide.engine.core.data.dto.project.ProjectRecord
import com.davils.kide.engine.core.fixture.project.projectsIn
import com.davils.kide.engine.core.fixture.project.projectsOf
import com.davils.kide.engine.core.fixture.project.withFiles
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import java.io.File

private const val FILE: String = "menu.yaml"
private val slim: MenuShapeRecord = MenuShapeRecord(width = 240, isOpen = false)
private val wide: MenuShapeRecord = MenuShapeRecord(width = 420)

private val ProjectService.menus: List<MenuShapeRecord> get() = records.current().map { record -> record.menu }

private suspend fun ProjectService.opened(place: File): ProjectRecord {
    val opened = open(place.path)
    return opened.getOrNull().shouldNotBeNull()
}

class ProjectMenusTest : FunSpec({
    context("the menu of a project") {
        test("comes back as it was kept last, and never lies in the directory of the project") {
            val state = tempdir()
            val place = tempdir()
            projectsIn(state) { projects ->
                val project = projects.opened(place)
                project.menu shouldBe MenuShapeRecord()
                listOf(wide, slim).forEach { menu -> projects.keepMenu(key = project.key, menu = menu) }
                projects.menus shouldBe listOf(slim)
            }
            projectsIn(state) { projects -> projects.opened(place).menu shouldBe slim }
            place.resolve(FILE).exists() shouldBe false
        }

        test("leaves nothing of what it was before") {
            withFiles(tempdir()) { files, scope ->
                val projects = projectsOf(files, scope)
                val project = projects.opened(tempdir())
                listOf(wide, slim, wide).forEach { menu -> projects.keepMenu(key = project.key, menu = menu) }
                val states = ProjectStates(files)
                val history = states.placeOf(project.key).child("menu")
                val left = files.list(history.child("blobs"))
                left.getOrNull().orEmpty() shouldBe emptyList()
            }
        }

        test("is not kept for a project that is not open") {
            projectsIn(tempdir()) { projects ->
                projects.keepMenu(key = "gone", menu = slim)
                projects.records.current() shouldBe emptyList()
            }
        }
    }

    context("a menu that cannot be kept") {
        test("is the usual one when the file is damaged") {
            withFiles(tempdir()) { files, scope ->
                val place = tempdir()
                val first = projectsOf(files, scope)
                val key = first.opened(place).key
                first.close(key)
                val states = ProjectStates(files)
                val damaged = files.writeText(states.placeOf(key).child(FILE), "width: [")
                val _ = damaged.getOrThrow()
                projectsOf(files, scope).opened(place).menu shouldBe MenuShapeRecord()
            }
        }

        test("never keeps the project from opening, and holds until Kide is closed") {
            withFiles(tempdir()) { files, scope ->
                val place = tempdir()
                val projects = projectsOf(files, scope)
                val key = projects.opened(place).key
                val states = ProjectStates(files)
                val blocked = files.createDirectory(states.placeOf(key).child(FILE))
                val _ = blocked.getOrThrow()
                projects.keepMenu(key = key, menu = slim)
                projects.menus shouldBe listOf(slim)
                projects.close(key)
                projects.opened(place).menu shouldBe MenuShapeRecord()
            }
        }
    }
})
