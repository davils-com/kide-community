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

package com.davils.kide.plugin.terminal.pane

internal class PaneBookmarks(private val pane: TerminalPane) {
    private val kept: MutableSet<Long> = mutableSetOf()

    val lines: Set<Long> get() = kept.toSet()

    fun toggle() {
        val line = here()
        val isNew = kept.add(line)
        if (!isNew) kept -= line
        pane.refresh()
    }

    fun turn(isBack: Boolean) {
        val known = kept.sorted().filter { line -> line >= pane.view.screen.first }
        val line = here()
        val before = known.lastOrNull { mark -> mark < line }
        val after = known.firstOrNull { mark -> mark > line }
        when (isBack) {
            true -> before
            false -> after
        }?.let(pane::scrollTo)
    }

    private fun here(): Long {
        val screen = pane.view.screen
        val cursor = screen.cursors.firstOrNull()?.run { screen.top + row }
        return screen.top.takeIf { top -> top < screen.bottom } ?: cursor ?: screen.top
    }
}
