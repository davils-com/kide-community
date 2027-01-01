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
import kotlin.time.Instant

internal data class MailContent(
    val key: MailKey,
    val subject: String,
    val from: Person?,
    val to: List<Person>,
    val cc: List<Person>,
    val bcc: List<Person>,
    val replyTo: List<Person>,
    val sentAt: Instant?,
    val text: String?,
    val html: String?,
    val attachments: List<Attachment>,
    val messageId: String?,
    val inReplyTo: String?,
    val references: List<String>,
) : DomainModel {
    val readable: String get() = text ?: html?.let(::plain).orEmpty()

    override fun toString(): String = "MailContent($key)"

    private companion object {
        val HIDDEN: Regex = Regex("""(?is)<(style|script|head)\b.*?</\1>|<!--.*?-->""")
        val BREAK: Regex = Regex("""(?i)<br\s*/?>|</(p|div|tr|li|h[1-6]|blockquote)>""")
        val TAG: Regex = Regex("""<[^>]*>""")
        val GAP: Regex = Regex("""[ \t]*\n(?:[ \t]*\n)+""")
        val ENTITIES: Map<String, String> = mapOf(
            "&nbsp;" to " ",
            "&lt;" to "<",
            "&gt;" to ">",
            "&quot;" to "\"",
            "&#39;" to "'",
            "&amp;" to "&",
        )

        fun plain(html: String): String {
            val shown = html.replace(regex = HIDDEN, replacement = "")
            val broken = shown.replace(regex = BREAK, replacement = "\n")
            val bare = broken.replace(regex = TAG, replacement = "")
            val decoded = ENTITIES.entries.fold(bare) { text, (entity, plain) ->
                text.replace(oldValue = entity, newValue = plain)
            }
            return decoded.replace(regex = GAP, replacement = "\n\n").trim()
        }
    }
}
