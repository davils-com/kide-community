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

package com.davils.kide.sdk.core.fixture.service

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.Unconfigured
import com.davils.kaddon.core.addon.UnconfiguredBuilder
import com.davils.kaddon.core.addon.createAddon
import com.davils.kaddon.manifest.AddonManifest
import com.davils.kide.sdk.core.plugin.PluginBuilder
import com.davils.kide.sdk.core.plugin.PluginEnvironment
import com.davils.kide.sdk.manifest.YamlManifestCodec
import com.davils.kiro.application.testing.TestNavigation
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.io.bytestring.encodeToByteString

internal const val SHELF: String = "com.davils.shelf"

private fun textOf(capabilities: List<String>): String = listOf(
    "id: $SHELF",
    "name: Shelf",
    "version: 1.0.0",
    "entry: com.davils.kide.sdk.core.fixture.service.ShelfPlugin",
    "sdk: ^1.0",
    "capabilities: $capabilities",
).joinToString(separator = "\n")

private fun manifestWith(capabilities: List<String>): AddonManifest {
    val text = textOf(capabilities)
    val decoded = YamlManifestCodec().decode(text.encodeToByteString())
    val manifest = decoded.getOrNull()
    return manifest.shouldNotBeNull()
}

internal fun shelfPlugin(
    vararg capabilities: String,
    describe: PluginBuilder<Shelf>.() -> Unit,
): Addon<UnconfiguredBuilder, Unconfigured, Any> = createAddon<Any>(id = SHELF) {
    val builder = PluginBuilder<Shelf>(
        setup = this,
        manifest = manifestWith(capabilities.toList()),
        loader = Shelf::class.java.classLoader,
    )
    builder.start { Shelf(this) }
    builder.describe()
    builder.complete()
}

internal suspend fun TestNavigation.shelf(
    vararg capabilities: String,
    describe: PluginBuilder<Shelf>.() -> Unit,
): Shelf {
    val plugin = shelfPlugin(capabilities = capabilities, describe = describe)
    host.load(plugin).failureOrNull() shouldBe null
    val shelf = host.addons.find(plugin.id, Any::class)
    return shelf.shouldNotBeNull() as Shelf
}

internal suspend fun TestNavigation.offer(environment: PluginEnvironment) {
    val offered = createAddon<PluginEnvironment>(id = PluginEnvironment.ADDON) { start { environment } }
    host.load(offered).failureOrNull() shouldBe null
}
