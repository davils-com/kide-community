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

package com.davils.kide.plugin.mail.data.mock

import com.davils.kide.plugin.mail.MailPlugin
import com.davils.kide.plugin.mail.domain.model.draft.Draft
import com.davils.kide.plugin.mail.domain.model.mail.MailKey
import com.davils.kide.plugin.mail.domain.model.mail.MailMark
import com.davils.kide.plugin.mail.domain.model.mail.Person
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kide.plugin.mail.domain.usecase.account.LoginInput
import com.davils.kide.plugin.mail.domain.usecase.folder.CreateFolderInput
import com.davils.kide.plugin.mail.domain.usecase.folder.RenameFolderInput
import com.davils.kide.plugin.mail.domain.usecase.mail.LoadMailsInput
import com.davils.kide.plugin.mail.domain.usecase.mail.MarkMailInput
import com.davils.kide.plugin.mail.domain.usecase.mail.MoveMailInput
import com.davils.kide.plugin.mail.fixture.ADA
import com.davils.kide.plugin.mail.fixture.passwordOf
import com.davils.kide.plugin.mail.presentation.account.AccountActions
import com.davils.kide.plugin.mail.presentation.composer.ComposerActions
import com.davils.kide.plugin.mail.presentation.folder.FolderActions
import com.davils.kide.plugin.mail.presentation.mailbox.MailActions
import com.davils.kide.sdk.core.service.ServiceMode
import com.davils.kide.sdk.testing.testPlugin
import com.davils.kore.core.outcome.Outcome
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe

class MockTest : FunSpec({
    context("the plugin without a network") {
        test("has an empty inbox and accepts everything else") {
            testPlugin(MailPlugin(), mode = ServiceMode.Mock) {
                val accounts = state.find<AccountActions>()
                val login = LoginInput(account = ADA, password = passwordOf())
                accounts.check(login).isPassed shouldBe true
                accounts.save(login) shouldBe null
                val mails = state.find<MailActions>()
                val [inbox] = (mails.folders(ADA) as? Outcome.Success).shouldNotBeNull().value
                val page = (mails.mails(LoadMailsInput(inbox)) as? Outcome.Success).shouldNotBeNull().value
                page.total shouldBe 0
                val key = MailKey(account = ADA.id, folder = inbox.name, validity = 1, uid = 1)
                mails.read(key) shouldBe Outcome.Failure(Problem.Gone)
                mails.mark(MarkMailInput(keys = listOf(key), mark = MailMark.Read, isSet = true)) shouldBe null
                mails.move(MoveMailInput(keys = listOf(key), folder = inbox.name)) shouldBe null
                mails.erase(listOf(key)) shouldBe null
                val draft = Draft(account = ADA.id, to = listOf(Person("bob@example.com")))
                state.find<ComposerActions>().send(draft).isSent shouldBe true
                val writing = state.find<ComposerActions>()
                writing.save(draft) shouldBe Outcome.Success(null)
                val folders = state.find<FolderActions>()
                folders.create(CreateFolderInput(account = ADA.id, parent = inbox, label = "Work")) shouldBe null
                val work = inbox.copy(name = "Work", role = null)
                folders.rename(RenameFolderInput(folder = work, label = "Play")) shouldBe null
                folders.read(work) shouldBe null
                folders.delete(work) shouldBe null
                accounts.remove(ADA.id) shouldBe null
                mails.read(key) shouldBe Outcome.Failure(Problem.Gone)
                mails.erase(listOf(key)) shouldBe Problem.Gone
                mails.move(MoveMailInput(keys = listOf(key), folder = inbox.name)) shouldBe Problem.Gone
                mails.mark(MarkMailInput(keys = listOf(key), mark = MailMark.Read, isSet = true)) shouldBe Problem.Gone
            }
        }
    }
})
