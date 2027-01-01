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
import com.davils.kide.plugin.mail.domain.model.account.Account
import com.davils.kide.plugin.mail.domain.model.mail.Folder
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kide.plugin.mail.domain.model.mail.renamed
import com.davils.kiro.application.core.domain.UseCase

internal class RenameFolder(
    private val accounts: AccountRepository,
    private val folders: FolderRepository,
) : UseCase<RenameFolderInput, Problem?> {
    override suspend fun invoke(input: RenameFolderInput): Problem? {
        val folder = input.folder
        val account = accounts.find(folder.account)
        val name = folder.renamed(input.label.trim())
        if (account == null || name == null || folder.role != null) return obstacleOf(account, folder)
        return folders.rename(account = account, folder = folder.name, name = name)
    }

    private fun obstacleOf(account: Account?, folder: Folder): Problem {
        val known = Problem.Gone.takeIf { account == null }
        return known ?: Problem.Refused.takeIf { folder.role != null } ?: Problem.InvalidFolder
    }
}
