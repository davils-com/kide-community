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

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import com.davils.katalog.core.path.Path
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

private val ROOT: Path = Path.parse("project-1://")

private const val NOTHING: String = "nothing"

@OptIn(ExperimentalTestApi::class)
class CurrentProjectTest : FunSpec({
    context("a page") {
        test("knows the project of its window, and that a window has none") {
            runComposeUiTest {
                setContent {
                    Column {
                        BasicText("outside ${currentProject()?.name ?: NOTHING}")
                        ProjectContent(Project(name = "Nori", root = ROOT)) {
                            BasicText("in ${currentProject()?.name ?: NOTHING}")
                        }
                    }
                }
                onNodeWithText("outside $NOTHING").assertExists()
                onNodeWithText("in Nori").assertExists()
            }
        }
    }

    context("a project") {
        test("is the same one when it has the same root, and keeps its name out of the log") {
            val project = Project(name = "Nori", root = ROOT)
            project shouldBe Project(name = "Renamed", root = ROOT)
            project.hashCode() shouldBe ROOT.hashCode()
            project shouldNotBe Project(name = "Nori", root = Path.parse("project-2://"))
            "$project" shouldBe "Project(project-1://)"
        }
    }
})
