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

package com.davils.kide.engine.core.app.module.sample

import com.davils.kide.engine.core.data.dto.project.RecentProjectRecord
import com.davils.kide.engine.core.data.dto.project.TemplateRecord
import com.davils.kiro.application.addon.navigation.menu.IconKey
import com.davils.kiro.translation.core.message.Message
import kotlin.time.Instant

private const val HOME: String = "/home/ada/Projects"

private fun projectOf(name: String, opened: String): RecentProjectRecord =
    RecentProjectRecord(path = "$HOME/$name", name = name, opened = Instant.parse(opened))

internal object ProjectSamples {
    val recent: List<RecentProjectRecord> = listOf(
        projectOf(name = "Nori", opened = "2026-12-30T16:20:00Z"),
        projectOf(name = "Observatory", opened = "2026-12-28T09:05:00Z"),
        projectOf(name = "Harbour control", opened = "2026-12-11T13:40:00Z"),
        projectOf(name = "Field notes", opened = "2026-10-02T07:15:00Z"),
    )

    val missing: Set<String> = setOf("$HOME/Field notes")

    val templates: List<TemplateRecord> = listOf(
        TemplateRecord(
            id = "com.example.notes.notebook",
            title = Message.of("Notebook"),
            description = Message.of("A project with a first page."),
            icon = IconKey("file-text"),
        ),
    )
}
