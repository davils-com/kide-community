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

import com.davils.kide.engine.core.data.dto.plugin.FaultKind
import com.davils.kide.engine.core.data.dto.plugin.PluginFault
import com.davils.kide.engine.core.data.dto.plugin.PluginRecord
import com.davils.kide.engine.core.data.dto.plugin.PublisherRecord

private const val FIRST: String = "1.0.0"

internal object PluginSamples {
    private val publisher: PublisherRecord = PublisherRecord(name = "Ada Works", fingerprint = "a1b2c3d4e5f60718")

    val records: List<PluginRecord> = listOf(
        PluginRecord(id = "com.example.git", name = "Git", version = "2.4.0", publisher = publisher, isRunning = true),
        PluginRecord(id = "com.example.notes", name = "Notes", version = FIRST, isRunning = true),
        PluginRecord(id = "com.example.database", name = "Database", version = "0.9.1", isEnabled = false),
        PluginRecord(
            id = "com.example.charts",
            name = "Charts",
            version = "3.1.0",
            publisher = publisher,
            fault = PluginFault(FaultKind.Crashed),
        ),
        PluginRecord(
            id = "com.example.diagrams",
            name = "Diagrams",
            version = FIRST,
            fault = PluginFault(FaultKind.Incompatible),
        ),
    )
}
