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

package com.davils.kide.engine.core.fixture

import com.davils.kide.engine.core.data.dto.plugin.CandidateRecord
import com.davils.kide.engine.core.data.dto.plugin.PluginRecord
import com.davils.kide.engine.core.data.dto.plugin.PublisherRecord
import com.davils.kide.sdk.manifest.icon.PluginIcon
import com.davils.kore.core.outcome.getOrNull
import kotlinx.io.bytestring.encodeToByteString

private const val CIRCLE: String =
    """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24"><circle cx="12" cy="12" r="12" fill="#ff0000"/></svg>"""

internal val RedIcon: PluginIcon? = PluginIcon.read(CIRCLE.encodeToByteString()).getOrNull()

internal val Publisher: PublisherRecord = PublisherRecord(name = "ACME", fingerprint = "a1b2c3d4")

internal val PingRecord: PluginRecord = PluginRecord(
    id = "com.acme.ping",
    name = "Ping",
    version = "1.0.0",
    publisher = Publisher,
    icon = RedIcon,
    isRunning = true,
)

internal val PingCandidate: CandidateRecord = CandidateRecord(
    id = "com.acme.ping",
    name = "Ping",
    version = "1.1.0",
    description = "Tells whether an address answers.",
    publisher = Publisher,
    capabilities = listOf("kide.files"),
    icon = RedIcon,
)
