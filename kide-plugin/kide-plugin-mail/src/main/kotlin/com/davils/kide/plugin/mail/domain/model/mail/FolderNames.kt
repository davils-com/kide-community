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

internal object FolderNames : DomainModel {
    private val sent: Set<String> = setOf(
        "sent", "sent items", "sent mail", "sent messages", "gesendet", "gesendete elemente", "gesendete objekte",
        "gesendete nachrichten", "enviados", "elementos enviados", "envoyés", "éléments envoyés", "messages envoyés",
        "inviata", "posta inviata", "inviati", "verzonden", "verzonden items", "wysłane", "elementy wysłane",
        "gönderilmiş", "gönderilmiş öğeler", "gönderilenler", "البريد المرسل", "العناصر المرسلة", "المرسلة",
    )
    private val drafts: Set<String> = setOf(
        "drafts", "draft", "entwürfe", "borradores", "brouillons", "bozze", "concepten", "wersje robocze", "szkice",
        "taslaklar", "المسودات", "مسودات",
    )
    private val trash: Set<String> = setOf(
        "trash", "deleted", "deleted items", "deleted messages", "bin", "papierkorb", "gelöscht", "gelöschte elemente",
        "gelöschte objekte", "papelera", "elementos eliminados", "corbeille", "éléments supprimés", "cestino",
        "posta eliminata", "prullenbak", "verwijderde items", "kosz", "elementy usunięte", "çöp kutusu",
        "silinmiş öğeler", "المهملات", "العناصر المحذوفة",
    )
    private val junk: Set<String> = setOf(
        "junk", "junk email", "junk e-mail", "spam", "bulk mail", "spamverdacht", "correo no deseado",
        "courrier indésirable", "indésirables", "posta indesiderata", "ongewenste e-mail", "wiadomości-śmieci",
        "gereksiz e-posta", "البريد العشوائي", "البريد غير الهام",
    )
    private val archive: Set<String> = setOf(
        "archive", "archives", "archiv", "archivo", "archivio", "archief", "archiwum", "arşiv", "الأرشيف",
    )

    private val roles: Map<FolderRole, Set<String>> = mapOf(
        FolderRole.Sent to sent,
        FolderRole.Drafts to drafts,
        FolderRole.Trash to trash,
        FolderRole.Junk to junk,
        FolderRole.Archive to archive,
    )

    fun roleOf(name: String): FolderRole? {
        val plain = name.lowercase()
        return roles.entries.firstOrNull { (_, names) -> plain in names }?.key
    }
}
