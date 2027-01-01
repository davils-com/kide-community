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
import kotlinx.io.bytestring.ByteString

internal data class Attachment(val name: String, val type: String, val content: ByteString) : DomainModel {
    val shownSize: String
        get() {
            val isLarge = content.size >= MEGA
            val kilos = (content.size + KILO - 1) / KILO
            return "${content.size / MEGA} MB".takeIf { isLarge } ?: "$kilos KB"
        }

    override fun toString(): String = "Attachment(${content.size})"

    private companion object {
        const val KILO: Int = 1_024
        const val MEGA: Int = KILO * KILO
    }
}
