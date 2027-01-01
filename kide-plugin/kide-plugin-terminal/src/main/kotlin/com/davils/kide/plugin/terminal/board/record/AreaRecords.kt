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
import com.davils.kiro.ui.components.docking.layout.DockLayout
import com.davils.kiro.ui.components.docking.layout.DockNode
import com.davils.kiro.ui.components.docking.layout.DockSplit
import kotlin.math.roundToInt

internal const val SHARE: Int = 100

private const val WHOLE: Float = 100f

internal object AreaRecords {
    fun of(layout: DockLayout): List<AreaRecord> = layout.root?.let(::recordsOf).orEmpty()

    fun layoutOf(areas: List<AreaRecord>, terminals: Set<String>): DockLayout {
        val reader = AreaReader(areas = areas, terminals = terminals)
        val layout = DockLayout.of(root = reader.node())
        return reader.left.fold(layout) { known, id -> known.open(id) }
    }

    private fun recordsOf(node: DockNode): List<AreaRecord> = when (node) {
        is DockGroup -> {
            listOf(AreaRecord(terminals = node.views, active = node.active))
        }

        is DockSplit -> {
            val sizes = node.sizes.takeIf { sizes -> sizes.size == node.parts.size }
            val shares = sizes ?: node.parts.map { _ -> WHOLE / node.parts.size }
            val split = SplitRecord.entries.first { kind -> kind.orientation == node.orientation }
            val own = AreaRecord(split = split, shares = shares.map { share -> (share * SHARE).roundToInt() })
            listOf(own) + node.parts.flatMap(::recordsOf)
        }
    }
}
