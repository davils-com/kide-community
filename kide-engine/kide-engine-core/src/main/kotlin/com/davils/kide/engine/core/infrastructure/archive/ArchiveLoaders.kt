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

package com.davils.kide.engine.core.infrastructure.archive

import com.davils.kaddon.archive.archiveReader
import com.davils.kaddon.archive.verification.ArchiveVerifier
import com.davils.kaddon.core.Host
import com.davils.kaddon.loader.ArchiveLoader
import com.davils.kaddon.loader.archiveLoader
import com.davils.kide.sdk.core.Sdk
import com.davils.kide.sdk.manifest.PluginManifests
import com.davils.kide.sdk.manifest.SdkPackages
import com.davils.kide.sdk.manifest.YamlManifestCodec

internal fun loaderOf(host: Host, verifier: ArchiveVerifier): ArchiveLoader = archiveLoader(host) {
    this.verifier = verifier
    reader = archiveReader {
        manifest = PluginManifests.PATH
        codec = YamlManifestCodec()
        events = host.events
    }
    visibility {
        hostLoader = Sdk::class.java.classLoader
        shared { SdkPackages.ALL.forEach(::share) }
    }
}
