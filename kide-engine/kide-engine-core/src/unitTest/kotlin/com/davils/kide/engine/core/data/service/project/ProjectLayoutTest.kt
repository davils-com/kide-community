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

import com.davils.katalog.core.file.getOrThrow
import com.davils.kide.engine.core.data.dto.project.LayoutFault
import com.davils.kide.engine.core.fixture.project.keptLayout
import com.davils.kiro.application.addon.navigation.state.SnapshotRefusal
import com.davils.kiro.application.addon.navigation.workspace.WorkspaceRecord
import com.davils.kore.core.outcome.getOrNull
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

private const val KEPT: String = "workspace.yaml"
private const val ASIDE: String = "workspace.refused.yaml"
private const val FORMER: String = "workspace.layout"
private const val NOTICES: String = "project.notices"
private const val BROKEN: String = "views: 7"
private const val NEWER: String = "\$version: 9\nviews: []\ncolour: red"

private fun formerOf(view: String): String = listOf(
    "kiro-workspace 1",
    "view $view",
    "home $view end",
    "size end 2196",
    "panel $view end open",
).joinToString(separator = "\n")

private fun recordOf(view: String): WorkspaceRecord {
    val read = WorkspaceRecord.parse(formerOf(view))
    return read.getOrNull().shouldNotBeNull()
}

private val first: WorkspaceRecord = recordOf(NOTICES)
private val second: WorkspaceRecord = recordOf("project.files")

class ProjectLayoutTest : FunSpec({
    context("the layout of a project") {
        test("is nothing at first, and comes back as it was kept last") {
            keptLayout {
                layout().load() shouldBe null
                listOf(first, second).forEach { record -> layout().save(record) }
                layout().load() shouldBe second
                textOf(KEPT) shouldContain "\$version: 1"
                faults shouldBe emptyList()
            }
        }

        test("is put aside when it is refused, so that nothing of it is lost") {
            keptLayout {
                val layout = layout()
                layout.save(first)
                val text = textOf(KEPT)
                layout.refused(record = first, refusal = SnapshotRefusal.InvalidKind)
                textOf(ASIDE) shouldBe text
                has(KEPT) shouldBe false
                faults shouldBe listOf(LayoutFault.Refused)
            }
        }
    }

    context("a layout from before it was a configuration") {
        test("is taken over once, and its file goes when the new one is there") {
            keptLayout {
                write(name = FORMER, text = formerOf(NOTICES))
                layout().load() shouldBe first
                has(FORMER) shouldBe false
                layout().load() shouldBe first
                faults shouldBe emptyList()
            }
        }

        test("stays until the new file is written") {
            keptLayout {
                write(name = FORMER, text = formerOf(NOTICES))
                val blocked = place.child("workspace")
                write(name = "workspace", text = "in the way")
                val layout = layout()
                layout.load() shouldBe first
                has(FORMER) shouldBe !(has(KEPT) ?: false)
                val _ = files.delete(blocked)
                layout.save(second)
                has(FORMER) shouldBe false
                layout().load() shouldBe second
            }
        }

        test("is put aside when it is broken") {
            keptLayout {
                write(name = FORMER, text = "broken")
                layout().load() shouldBe null
                textOf("workspace.refused") shouldBe "broken"
                has(FORMER) shouldBe false
                faults shouldBe listOf(LayoutFault.Refused)
            }
        }
    }

    context("a layout that cannot be used as it is") {
        test("is put aside when it is broken, and kept again from then on") {
            keptLayout {
                write(name = KEPT, text = BROKEN)
                val layout = layout()
                layout.load() shouldBe WorkspaceRecord.EMPTY
                textOf(ASIDE) shouldBe BROKEN
                layout.save(first)
                layout.load() shouldBe first
                faults shouldBe listOf(LayoutFault.Refused)
            }
        }

        test("is never changed when a newer Kide wrote it") {
            keptLayout {
                write(name = KEPT, text = NEWER)
                val layout = layout()
                layout.load() shouldBe WorkspaceRecord.EMPTY
                repeat(2) { layout.save(first) }
                textOf(KEPT) shouldBe NEWER
                faults shouldBe listOf(LayoutFault.Newer)
            }
        }
    }

    context("a layout the disk does not take") {
        test("is told once, and once more when it works again") {
            keptLayout {
                val blocked = place.child(KEPT)
                val layout = layout()
                val _ = files.createDirectory(blocked).getOrThrow()
                repeat(2) { val _ = shouldThrow<Exception> { layout.save(first) } }
                val _ = shouldThrow<Exception> { layout.load() }
                faults shouldBe listOf(LayoutFault.Unread, LayoutFault.Unsaved)
                files.delete(blocked).getOrThrow()
                layout.save(first)
                faults.last() shouldBe null
                layout.load() shouldBe first
            }
        }
    }
})
