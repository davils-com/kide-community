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

internal class EnsureFolder(private val folders: FolderRepository) :
    UseCase<EnsureFolderInput, Outcome<String, Problem>> {
    override suspend fun invoke(input: EnsureFolderInput): Outcome<String, Problem> =
        when (val loaded = folders.folders(input.account)) {
            is Outcome.Failure -> {
                loaded
            }

            is Outcome.Success -> {
                val found = loaded.value.firstOrNull { folder -> folder.role == input.role }
                found?.let { folder -> Outcome.Success(folder.name) } ?: created(input, loaded.value)
            }
        }

    private suspend fun created(input: EnsureFolderInput, found: List<Folder>): Outcome<String, Problem> {
        val name = input.role.name
        val inbox = found.firstOrNull { folder -> folder.role == FolderRole.Inbox }
        val nested = inbox?.delimiter?.let { delimiter -> "${inbox.name}$delimiter$name" }
        val isNested = nested != null && found.all { folder -> folder.depth > 0 || folder == inbox } && found.size > 1
        val names = listOfNotNull(name, nested)
        return tried(input.account, names.reversed().takeIf { isNested } ?: names)
    }

    private suspend fun tried(account: Account, names: List<String>): Outcome<String, Problem> {
        val first = names.first()
        val problem = folders.create(account, first) ?: return Outcome.Success(first)
        val left = names.drop(1).takeIf { more -> more.isNotEmpty() }
        return left?.let { more -> tried(account, more) } ?: Outcome.Failure(problem)
    }
}
