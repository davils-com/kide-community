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

package com.davils.kide.plugin.mail.domain.usecase.folder

import com.davils.kide.plugin.mail.data.repository.AccountRepository
import com.davils.kide.plugin.mail.data.repository.FolderRepository
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kide.plugin.mail.domain.model.mail.childOf
import com.davils.kiro.application.core.domain.UseCase

internal class CreateFolder(
    private val accounts: AccountRepository,
    private val folders: FolderRepository,
) : UseCase<CreateFolderInput, Problem?> {
    override suspend fun invoke(input: CreateFolderInput): Problem? {
        val account = accounts.find(input.account) ?: return Problem.Gone
        val label = input.label.trim()
        val name = input.parent?.childOf(label) ?: label.takeIf { input.parent == null && label.isNotEmpty() }
        return name?.let { found -> folders.create(account, found) } ?: Problem.InvalidFolder.takeIf { name == null }
    }
}
