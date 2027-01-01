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

import com.davils.kaddon.core.addon.AddonLookup
import com.davils.kaddon.manifest.AddonManifest
import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.path.Path
import com.davils.kide.sdk.core.notice.Notices
import com.davils.kide.sdk.core.plugin.PluginScope
import com.davils.kide.sdk.core.project.Projects
import com.davils.kide.sdk.core.service.Services
import com.davils.kiro.application.addon.navigation.window.WindowRouter
import com.davils.konfetti.core.EventBus
import com.davils.kore.kheck.Logger
import kotlinx.coroutines.CoroutineScope

internal class PluginContext(private val offer: PluginOffer, services: Services) :
    PluginScope,
    Services by services {
    override val manifest: AddonManifest get() = offer.manifest

    override val scope: CoroutineScope get() = offer.scope

    override val files: FileSystem get() = offer.files

    override val data: Path get() = offer.data

    override val projects: Projects get() = offer.projects

    override val notices: Notices get() = offer.notices

    override val log: Logger get() = offer.log

    override val events: EventBus get() = offer.events

    override val windows: WindowRouter get() = offer.windows

    override val plugins: AddonLookup get() = offer.plugins
}
