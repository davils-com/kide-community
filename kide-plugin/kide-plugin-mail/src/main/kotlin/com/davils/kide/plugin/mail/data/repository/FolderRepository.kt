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

package com.davils.kide.plugin.mail.data.repository

import com.davils.kide.plugin.mail.data.mapper.AccountMapper
import com.davils.kide.plugin.mail.data.mapper.FolderMapper
import com.davils.kide.plugin.mail.data.mapper.ProblemMapper
import com.davils.kide.plugin.mail.data.source.FolderSource
import com.davils.kide.plugin.mail.domain.model.account.Account
import com.davils.kide.plugin.mail.domain.model.mail.Folder
import com.davils.kide.plugin.mail.domain.model.mail.Problem
import com.davils.kiro.application.core.data.Repository
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.map
import com.davils.kore.core.outcome.mapFailure

internal class FolderRepository(
    source: FolderSource,
    private val record: AccountMapper = AccountMapper(),
    private val problem: ProblemMapper = ProblemMapper(),
) : Repository<FolderSource>(source) {
    suspend fun folders(account: Account): Outcome<List<Folder>, Problem> {
        val read = source.folders(record.toDto(account))
        val folders = read.map(FolderMapper(account.id)::toFolders)
        return folders.mapFailure(problem::toDomain)
    }

    suspend fun create(account: Account, folder: String): Problem? =
        source.create(record.toDto(account), folder)?.let(problem::toDomain)

    suspend fun rename(account: Account, folder: String, name: String): Problem? =
        source.rename(account = record.toDto(account), folder = folder, name = name)?.let(problem::toDomain)

    suspend fun delete(account: Account, folder: String): Problem? =
        source.delete(record.toDto(account), folder)?.let(problem::toDomain)

    suspend fun read(account: Account, folder: String): Problem? =
        source.read(record.toDto(account), folder)?.let(problem::toDomain)
}
