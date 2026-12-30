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

package com.davils.kide.engine.core.data.service.plugin

import com.davils.kaddon.archive.ArchiveSource
import com.davils.kaddon.core.addon.AddonId
import com.davils.kaddon.loader.ArchiveLoader
import com.davils.kaddon.loader.LoaderEvent
import com.davils.kide.engine.core.data.dto.plugin.FaultKind
import com.davils.kide.engine.core.data.dto.plugin.PluginFault
import com.davils.konfetti.core.EventBus
import com.davils.kore.core.outcome.failureOrNull
import java.util.concurrent.ConcurrentHashMap

internal class PluginRunner(
    private val loader: ArchiveLoader,
    private val list: PluginList,
    private val log: PluginLog,
    private val isSafeMode: Boolean,
) {
    private val needs: MutableMap<String, Set<String>> = ConcurrentHashMap()

    suspend fun loadAll(waiting: List<StoredPlugin>) {
        val ids = waiting.mapTo(mutableSetOf()) { plugin -> plugin.id }
        val ready = waiting.filter { plugin -> plugin.needs.none { id -> id in ids } }
        val next = ready.ifEmpty { waiting }
        next.forEach { plugin -> load(plugin) }
        val left = waiting - next.toSet()
        if (left.isNotEmpty()) loadAll(left)
    }

    suspend fun load(plugin: StoredPlugin): PluginFault? {
        val record = recordOf(plugin)
        list.show(record)
        val archive = plugin.archive.takeUnless { isSafeMode } ?: return null
        val loaded = loader.load(ArchiveSource.of(archive.bytes))
        val failure = loaded.failureOrNull()
        failure?.let { found -> log.failed(plugin = plugin.id, reason = "$found") }
        val fault = failure?.let(::faultOf)
        list.show(record.copy(isRunning = fault == null, fault = fault))
        if (fault == null) needs[plugin.id] = plugin.needs
        return fault
    }

    suspend fun unload(id: String): PluginFault? {
        val addon = loader.addons.find { found -> found.value == id } ?: return null
        return neededBy(id) ?: stop(addon)
    }

    suspend fun halt(id: String) {
        val refused = unload(id) ?: return
        refused.plugins.forEach { dependent -> halt(dependent) }
        val fault = unload(id) ?: return
        list.find(id)?.let { record -> list.show(record.copy(isRetained = true, fault = fault)) }
    }

    suspend fun follow(events: EventBus) {
        val _ = events.declare(LoaderEvent.TOPIC)
        val published = events[LoaderEvent.TOPIC].events()
        published.collect { envelope ->
            val event = envelope.payload
            if (event is LoaderEvent.Retained) list.retain(event.addon.value)
            if (event is LoaderEvent.Denied) log.failed(plugin = event.addon.value, reason = "$event")
        }
    }

    private fun neededBy(id: String): PluginFault? {
        val dependents = needs.filterValues { needed -> id in needed }
        return dependents.keys.ifEmpty { null }?.let { ids -> PluginFault(FaultKind.StillNeeded, ids.sorted()) }
    }

    private suspend fun stop(addon: AddonId): PluginFault? {
        val id = addon.value
        val unloaded = loader.unload(addon)
        val failure = unloaded.failureOrNull()
        failure?.let { found -> log.failed(plugin = id, reason = "$found") }
        val fault = failure?.let(::faultOf)
        if (fault == null) needs -= id
        val stopped = list.find(id).takeIf { fault == null }
        stopped?.let { record -> list.show(record.copy(isRunning = false)) }
        return fault
    }
}
