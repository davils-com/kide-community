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

package com.davils.kide.plugin.mail.domain.model.mail

import com.davils.kiro.application.core.domain.DomainModel

internal data class Folder(
    val account: String,
    val name: String,
    val label: String,
    val depth: Int = 0,
    val role: FolderRole? = null,
    val unread: Long = 0,
    val delimiter: String? = null,
) : DomainModel {
    override fun toString(): String = "Folder(role=${role ?: "none"})"
}

internal fun Folder.childOf(label: String): String? {
    val separator = delimiter?.takeIf { found -> isLabel(label = label, separator = found) } ?: return null
    return "$name$separator$label"
}

internal fun Folder.renamed(next: String): String? {
    if (!isLabel(label = next, separator = delimiter)) return null
    return name.removeSuffix(label) + next
}

private fun isLabel(label: String, separator: String?): Boolean =
    label.isNotBlank() && (separator == null || separator !in label)
