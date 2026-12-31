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

package com.davils.kide.engine.core.app.addon.menubar

import com.davils.kide.engine.core.fixture.PluginArchives
import com.davils.kide.engine.core.fixture.menubar.await
import com.davils.kide.engine.core.fixture.menubar.awaitAction
import com.davils.kide.engine.core.fixture.menubar.texts
import com.davils.kide.engine.core.fixture.plugins
import com.davils.kide.engine.core.fixture.project.createProject
import com.davils.kide.engine.core.fixture.project.finishOnboarding
import com.davils.kide.engine.core.fixture.project.menuBarOf
import com.davils.kide.engine.core.fixture.running
import com.davils.kide.engine.core.fixture.told
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.locale.Language
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.shouldBe
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private val PATIENCE: Duration = 10.seconds

private const val VIEW: String = "View"

private const val PIN: String = "Pin the note"

class PluginMenuBarTest : FunSpec({
    context("what a plugin adds to the menu bar of Kide") {
        test("stands beside what is there, says when it fails and goes with the plugin") {
            val archives = PluginArchives.create()
            running(tempdir()) { application ->
                application.plugins.install(archive = archives.signed(), isTrusting = true) shouldBe null
                val project = application.createProject("Nori", tempdir(), application.finishOnboarding())
                val bar = application.menuBarOf(project)
                val _ = bar.run(bar.awaitAction(VIEW, PIN))
                val formats = Formats(Language.Root)
                eventually(PATIENCE) {
                    val titles = application.told.map { notice -> notice.title.text(formats) }
                    titles shouldContain "$PIN did not work"
                }
                val view = bar.awaitAction(VIEW, PIN)
                view.isEnabled shouldBe true
                application.plugins.enable(id = PluginArchives.NOTE, isEnabled = false) shouldBe null
                val left = bar.await { nodes -> PIN !in nodes.texts(VIEW) }
                left.texts(VIEW).takeLast(2) shouldBe listOf("Tool windows", "Hide tool windows")
            }
        }
    }
})
