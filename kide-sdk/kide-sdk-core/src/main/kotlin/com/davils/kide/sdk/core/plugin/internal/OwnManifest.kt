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

package com.davils.kide.sdk.core.plugin.internal

import com.davils.kaddon.manifest.AddonManifest
import com.davils.kide.sdk.manifest.PluginManifests
import com.davils.kide.sdk.manifest.YamlManifestCodec
import com.davils.kore.core.outcome.getOrNull
import kotlinx.io.bytestring.ByteString

internal fun manifestOf(loader: ClassLoader): AddonManifest {
    val stream = loader.getResourceAsStream(PluginManifests.PATH)
    val bytes = checkNotNull(stream) { "The plugin has no ${PluginManifests.PATH}" }.use { found -> found.readBytes() }
    val decoded = YamlManifestCodec().decode(ByteString(bytes))
    return checkNotNull(decoded.getOrNull()) { "The plugin has no valid ${PluginManifests.PATH}" }
}
