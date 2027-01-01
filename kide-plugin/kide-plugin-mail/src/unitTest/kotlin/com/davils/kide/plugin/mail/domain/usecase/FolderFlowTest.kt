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

package com.davils.kide.plugin.mail.domain.usecase

import com.davils.kide.plugin.mail.domain.model.draft.Draft
import com.davils.kide.plugin.mail.domain.model.mail.Folder
import com.davils.kide.plugin.mail.domain.model.mail.FolderRole
import com.davils.kide.plugin.mail.domain.model.mail.Person
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kide.plugin.mail.domain.usecase.folder.CreateFolderInput
import com.davils.kide.plugin.mail.domain.usecase.folder.RenameFolderInput
import com.davils.kide.plugin.mail.fixture.ADA
import com.davils.kide.plugin.mail.fixture.MemoryServers
import com.davils.kide.plugin.mail.fixture.withMail
import com.davils.kide.plugin.mail.presentation.composer.ComposerActions
import com.davils.kide.plugin.mail.presentation.folder.FolderActions
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val OTHER: String = "other"
private const val PLANS: String = "Plans"

private val WORK: Folder = Folder(account = ADA.id, name = "Work", label = "Work", delimiter = "/")
private val TRASH: Folder = Folder(account = ADA.id, name = "Trash", label = "Trash", role = FolderRole.Trash)

class FolderFlowTest : FunSpec({
    context("the folders on the server") {
        test("are made inside another one, and keep their place when renamed") {
            val servers = MemoryServers()
            withMail(servers) {
                val actions = state.find<FolderActions>()
                actions.create(CreateFolderInput(account = ADA.id, parent = WORK, label = " $PLANS ")) shouldBe null
                servers.count("Work/$PLANS") shouldBe 0
                val plans = WORK.copy(name = "Work/$PLANS", label = PLANS)
                actions.rename(RenameFolderInput(folder = plans, label = "Ideas")) shouldBe null
                servers.count("Work/Ideas") shouldBe 0
                actions.delete(plans.copy(name = "Work/Ideas")) shouldBe null
            }
        }

        test("refuse a name with a separator, a folder with a purpose, and an account that is gone") {
            withMail(MemoryServers()) {
                val actions = state.find<FolderActions>()
                val input = CreateFolderInput(account = ADA.id, parent = WORK, label = "a/b")
                actions.create(input) shouldBe Problem.InvalidFolder
                actions.create(input.copy(parent = null, label = "")) shouldBe Problem.InvalidFolder
                actions.create(input.copy(account = OTHER)) shouldBe Problem.Gone
                actions.rename(RenameFolderInput(folder = WORK, label = "a/b")) shouldBe Problem.InvalidFolder
                actions.rename(RenameFolderInput(folder = TRASH, label = PLANS)) shouldBe Problem.Refused
                val lost = WORK.copy(account = OTHER)
                actions.rename(RenameFolderInput(folder = lost, label = PLANS)) shouldBe Problem.Gone
                actions.delete(TRASH) shouldBe Problem.Refused
                actions.delete(lost) shouldBe Problem.Gone
                actions.read(lost) shouldBe Problem.Gone
            }
        }

        test("get a missing one where the others stand") {
            val servers = MemoryServers(setOf("INBOX", "INBOX/Work"))
            withMail(servers) {
                val draft = Draft(account = ADA.id, to = listOf(Person("bob@example.com")))
                state.find<ComposerActions>().send(draft).problem shouldBe null
                servers.count("INBOX/Sent") shouldBe 1
            }
        }
    }
})
