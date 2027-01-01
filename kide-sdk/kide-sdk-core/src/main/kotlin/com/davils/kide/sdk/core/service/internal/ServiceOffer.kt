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

package com.davils.kide.sdk.core.service.internal

import com.davils.kaddon.core.addon.AddonLookup
import com.davils.kaddon.manifest.AddonManifest
import com.davils.katalog.core.FileSystem
import com.davils.kide.sdk.core.notice.Notices
import com.davils.kide.sdk.core.plugin.PluginData
import com.davils.kide.sdk.core.plugin.internal.PluginOffer
import com.davils.kide.sdk.core.project.Project
import com.davils.kide.sdk.core.project.Projects
import com.davils.kide.sdk.core.secret.Secrets
import com.davils.kide.sdk.core.terminal.TerminalAdditions
import com.davils.kide.sdk.core.terminal.Terminals
import com.davils.kiro.application.addon.navigation.window.WindowHandle
import com.davils.kiro.application.addon.navigation.window.WindowRouter
import com.davils.konfetti.core.EventBus
import com.davils.kontext.core.Resolver
import com.davils.kore.kheck.Logger
import kotlin.reflect.KType
import kotlin.reflect.typeOf

private val Offered: Map<KType, (PluginOffer) -> Any> = mapOf(
    typeOf<Projects>() to { offer -> offer.projects },
    typeOf<FileSystem>() to { offer -> offer.files },
    typeOf<Secrets>() to { offer -> offer.secrets },
    typeOf<Notices>() to { offer -> offer.notices },
    typeOf<Logger>() to { offer -> offer.log },
    typeOf<EventBus>() to { offer -> offer.events },
    typeOf<WindowRouter>() to { offer -> offer.windows },
    typeOf<AddonLookup>() to { offer -> offer.plugins },
    typeOf<PluginData>() to { offer -> offer.place },
    typeOf<AddonManifest>() to { offer -> offer.manifest },
    typeOf<Terminals>() to { offer -> offer.terminals },
    typeOf<TerminalAdditions>() to { offer -> offer.terminals },
)

private val Placed: Map<KType, (Resolver) -> Any> = mapOf(
    typeOf<Project>() to { resolver -> resolver.get<Project>() },
    typeOf<WindowHandle>() to { resolver -> resolver.get<WindowHandle>() },
)

internal val ServiceKey.isOffered: Boolean get() = name == null && (type in Offered || type in Placed)

internal fun PluginOffer.find(key: ServiceKey, resolver: Resolver): Any? {
    if (!key.isOffered) return null
    val offered = Offered[key.type]
    return offered?.invoke(this) ?: Placed.getValue(key.type)(resolver)
}
