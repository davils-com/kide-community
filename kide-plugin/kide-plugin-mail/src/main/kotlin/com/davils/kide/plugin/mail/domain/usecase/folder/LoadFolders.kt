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

import com.davils.kide.plugin.mail.data.repository.FolderRepository
import com.davils.kide.plugin.mail.domain.model.account.Account
import com.davils.kide.plugin.mail.domain.model.mail.Folder
import com.davils.kide.plugin.mail.domain.model.mail.FolderRole
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kiro.application.core.domain.UseCase
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.map

internal class LoadFolders(private val folders: FolderRepository) : UseCase<Account, Outcome<List<Folder>, Problem>> {
    override suspend fun invoke(input: Account): Outcome<List<Folder>, Problem> =
        folders.folders(input).map { found -> sorted(found) }

    private fun sorted(folders: List<Folder>): List<Folder> {
        val roles = folders.associate { folder -> folder.name to folder.role }
        val order = compareBy<Folder>(
            { folder -> rankOf(folder, roles) },
            { folder -> folder.role == null },
            { folder -> folder.name.lowercase() },
        )
        return folders.sortedWith(order)
    }

    private fun rankOf(folder: Folder, roles: Map<String, FolderRole?>): Int {
        val role = folder.role ?: folder.delimiter?.let { delimiter ->
            val parents = roles.entries.filter { (name, _) -> folder.name.startsWith(name + delimiter) }
            parents.firstNotNullOfOrNull { (_, found) -> found.takeUnless { role -> role == FolderRole.Inbox } }
        }
        return role?.ordinal ?: Int.MAX_VALUE
    }
}
