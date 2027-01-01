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

package com.davils.kide.plugin.terminal.board.record

import com.davils.kiro.ui.components.docking.layout.DockGroup
import com.davils.kiro.ui.components.docking.layout.DockNode
import com.davils.kiro.ui.components.docking.layout.DockSplit

private const val DEEPEST: Int = 16

internal class AreaReader(areas: List<AreaRecord>, private val terminals: Set<String>) {
    private val rest: ArrayDeque<AreaRecord> = ArrayDeque(areas)
    private val placed: MutableSet<String> = mutableSetOf()

    val left: Set<String> get() = terminals - placed

    fun node(depth: Int = 0): DockNode? {
        val area = rest.removeFirstOrNull()?.takeIf { depth < DEEPEST }
        val split = area?.split
        if (area == null || split == null) return area?.let(::groupOf)
        return splitOf(split = split, shares = area.shares, depth = depth)
    }

    private fun groupOf(area: AreaRecord): DockNode? {
        val views = area.terminals.filter { id -> id in terminals && placed.add(id) }
        return DockGroup(views = views, active = area.active).takeIf { views.isNotEmpty() }
    }

    private fun splitOf(split: SplitRecord, shares: List<Int>, depth: Int): DockNode? {
        val parts = shares.mapNotNull { share ->
            val part = node(depth + 1)
            part?.let { found -> found to share.coerceAtLeast(1) / SHARE.toFloat() }
        }
        val nodes = parts.map { [node, _] -> node }
        if (nodes.size < 2) return nodes.firstOrNull()
        return DockSplit(orientation = split.orientation, parts = nodes, sizes = parts.map { [_, share] -> share })
    }
}
