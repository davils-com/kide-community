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

package com.davils.kide.plugin.mail.domain.model.account

import com.davils.kiro.application.core.domain.DomainModel

internal class Signature(private val text: String) : DomainModel {
    val isEmpty: Boolean get() = text.isBlank()
    val block: String get() = "$GAP${text.trim()}".takeUnless { isEmpty }.orEmpty()

    fun replacedIn(letter: String, next: Signature): String {
        if (isEmpty) return next.block.takeIf { letter.isBlank() } ?: letter
        return letter.replaceFirst(oldValue = block, newValue = next.block)
    }

    override fun toString(): String = "Signature(isEmpty=$isEmpty)"

    private companion object {
        const val GAP: String = "\n\n"
    }
}
