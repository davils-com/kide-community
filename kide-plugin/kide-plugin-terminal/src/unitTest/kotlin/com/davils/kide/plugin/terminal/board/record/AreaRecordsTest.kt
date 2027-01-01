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

import com.davils.kiro.ui.components.Orientation
import com.davils.kiro.ui.components.docking.layout.DockGroup
import com.davils.kiro.ui.components.docking.layout.DockLayout
import com.davils.kiro.ui.components.docking.layout.DockSplit
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlin.math.roundToInt

private const val DEEP: Int = 40

private const val PARTS: Int = 5

private val SHARES: List<Float> = listOf(30f, 70f)

private val SPLIT = DockSplit(
    orientation = Orientation.Horizontal,
    parts = listOf(
        DockGroup(views = listOf("a", "b"), active = "b"),
        DockSplit(
            orientation = Orientation.Vertical,
            parts = listOf(DockGroup(views = listOf("c")), DockGroup(views = listOf("d"))),
        ),
    ),
    sizes = SHARES,
)

private fun layoutOf(areas: List<AreaRecord>, vararg terminals: String): DockLayout =
    AreaRecords.layoutOf(areas = areas, terminals = terminals.toSet())

private fun DockLayout.places(): List<List<String>> = groups.map(DockGroup::views)

private fun split(vararg shares: Int): AreaRecord = AreaRecord(split = SplitRecord.Horizontal, shares = shares.toList())

class AreaRecordsTest : FunSpec({
    test("a layout is the same after it was saved") {
        val areas = AreaRecords.of(DockLayout.of(root = SPLIT))
        areas.size shouldBe PARTS
        val again = layoutOf(areas, "a", "b", "c", "d")
        again.places() shouldBe listOf(listOf("a", "b"), listOf("c"), listOf("d"))
        again.groups.first().active shouldBe "b"
        val root = again.root.shouldBeInstanceOf<DockSplit>()
        root.orientation shouldBe Orientation.Horizontal
        root.sizes.map(Float::roundToInt) shouldBe SHARES.map(Float::roundToInt)
        AreaRecords.of(DockLayout.EMPTY) shouldBe emptyList()
    }

    test("a part without terminals is left out, and a terminal without a place gets one") {
        val areas = AreaRecords.of(DockLayout.of(root = SPLIT))
        layoutOf(areas, "a", "d").places() shouldBe listOf(listOf("a"), listOf("d"))
        layoutOf(areas, "d").places() shouldBe listOf(listOf("d"))
        layoutOf(emptyList(), "a", "b").places() shouldBe listOf(listOf("a", "b"))
        layoutOf(areas).root shouldBe null
    }

    test("a file somebody changed does no harm") {
        val twice = listOf(split(5000, 5000), AreaRecord(terminals = listOf("a")), AreaRecord(terminals = listOf("a")))
        layoutOf(twice, "a").places() shouldBe listOf(listOf("a"))
        layoutOf(listOf(split(-1, 0, 2)), "a").places() shouldBe listOf(listOf("a"))
        val deep = List(DEEP) { split(1, 1) } + AreaRecord(terminals = listOf("a"))
        layoutOf(deep, "a").places() shouldBe listOf(listOf("a"))
    }
})
