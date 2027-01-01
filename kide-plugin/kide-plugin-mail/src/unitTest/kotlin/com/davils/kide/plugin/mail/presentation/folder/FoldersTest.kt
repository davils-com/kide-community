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

package com.davils.kide.plugin.mail.presentation.folder

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.performTextInput
import com.davils.kide.plugin.mail.domain.model.mail.Folder
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kide.plugin.mail.fixture.ADA
import com.davils.kide.plugin.mail.fixture.MemoryServers
import com.davils.kide.plugin.mail.fixture.askMenu
import com.davils.kide.plugin.mail.fixture.await
import com.davils.kide.plugin.mail.fixture.controllerOf
import com.davils.kide.plugin.mail.fixture.entry
import com.davils.kide.plugin.mail.fixture.isShown
import com.davils.kide.plugin.mail.fixture.press
import com.davils.kide.plugin.mail.fixture.pressIcon
import com.davils.kide.plugin.mail.fixture.showing
import com.davils.kide.plugin.mail.fixture.started
import com.davils.kide.plugin.mail.fixture.withMail
import com.davils.kide.plugin.mail.presentation.mailbox.MailPage
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.flow.first

private const val WORK: String = "Work"
private const val PLANS: String = "Plans"
private const val IGNORED: String = "ignored"
private const val DELETE: String = "Delete folder"

@OptIn(ExperimentalTestApi::class)
class FoldersTest : FunSpec({
    context("the folders") {
        test("are made, renamed, read and deleted from their menus") {
            val servers = MemoryServers()
            servers.deliver(folder = WORK) { subject = "Mail" }
            withMail(servers) {
                val controller = controllerOf(state)
                val states = controller.state
                started(controller) {
                    showing(page = { MailPage(controller) }) {
                        askMenu(WORK)
                        press("Mark all as read")
                        waitUntil {
                            val found = states.value.folders.getValue(ADA.id)
                            found.first { folder -> folder.name == WORK }.unread == 0L
                        }
                        pressIcon("More actions")
                        press("New folder")
                        entry(1).performTextInput(PLANS)
                        press("Create")
                        await(PLANS)
                        askMenu(PLANS)
                        press("Rename")
                        entry(1).performTextInput("New ")
                        press("Cancel")
                        askMenu(PLANS)
                        press(DELETE)
                        press(DELETE)
                        waitUntil { !isShown(PLANS) }
                        press(ADA.label)
                        waitUntil { !isShown(WORK) }
                        press(ADA.label)
                        await(WORK)
                    }
                }
            }
        }

        test("get no name that the server could misread, and keep the question open") {
            withMail(MemoryServers()) {
                val controller = controllerOf(state)
                started(controller) {
                    val loaded = controller.state.first { found -> found.folders.isNotEmpty() }
                    val folders = controller.folders
                    val work = loaded.folders.getValue(ADA.id).first { folder -> folder.name == WORK }
                    folders.submit()
                    folders.name(IGNORED)
                    folders.ask(FolderTask.Create(account = ADA.id, parent = null))
                    folders.name(" ")
                    folders.submit()
                    val failed = folders.state.first { found -> found.problem != null }
                    failed.problem shouldBe Problem.InvalidFolder
                    failed.task.shouldNotBeNull().label shouldBe " "
                    folders.ask(FolderTask.Rename(work))
                    folders.name("Play")
                    folders.submit()
                    controller.state.first { found ->
                        val names = found.folders.getValue(ADA.id).map(Folder::name)
                        "Play" in names
                    }
                    folders.state.first { found -> found.task == null }
                    folders.ask(FolderTask.Delete(work.copy(account = "other")))
                    folders.name(IGNORED)
                    folders.submit()
                    val kept = folders.state.first { found -> found.problem == Problem.Gone }
                    kept.task.shouldNotBeNull().label shouldBe WORK
                    folders.read(work.copy(account = "other"))
                }
            }
        }
    }
})
