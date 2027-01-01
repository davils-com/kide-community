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

package com.davils.kide.plugin.mail.presentation.mailbox

import com.davils.kide.plugin.mail.domain.model.mail.MailKey

internal data class MailPick(val keys: Set<MailKey> = emptySet(), val anchor: MailKey? = null) {
    val single: MailKey? get() = keys.singleOrNull()

    override fun toString(): String = "MailPick(${keys.size})"

    companion object {
        fun only(key: MailKey): MailPick = MailPick(keys = setOf(key), anchor = key)
    }
}

internal fun MailPick.toggled(key: MailKey): MailPick {
    val changed = (keys - key).takeIf { key in keys } ?: keys + key
    return MailPick(keys = changed, anchor = key)
}

internal fun MailPick.through(key: MailKey, order: List<MailKey>): MailPick {
    val from = order.indexOf(anchor).takeIf { index -> index >= 0 } ?: return MailPick.only(key)
    val to = order.indexOf(key)
    val range = minOf(a = from, b = to).coerceAtLeast(0)..maxOf(a = from, b = to)
    return copy(keys = order.slice(range).toSet())
}

internal fun MailPick.without(removed: Set<MailKey>): MailPick =
    MailPick(keys = keys - removed, anchor = anchor.takeUnless { key -> key in removed })
