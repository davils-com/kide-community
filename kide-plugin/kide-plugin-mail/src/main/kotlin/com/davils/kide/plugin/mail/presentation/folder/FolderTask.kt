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

import com.davils.kide.plugin.mail.domain.model.mail.Folder

internal sealed interface FolderTask {
    val account: String
    val label: String

    data class Create(override val account: String, val parent: Folder?, override val label: String = "") : FolderTask {
        override fun toString(): String = "Create"
    }

    data class Rename(val folder: Folder, override val label: String = folder.label) : FolderTask {
        override val account: String get() = folder.account

        override fun toString(): String = "Rename"
    }

    data class Delete(val folder: Folder) : FolderTask {
        override val account: String get() = folder.account
        override val label: String get() = folder.label

        override fun toString(): String = "Delete"
    }
}
