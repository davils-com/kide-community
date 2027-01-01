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

package com.davils.kide.plugin.terminal.mode

import com.davils.kide.plugin.terminal.pane.PaneWish
import com.davils.kide.plugin.terminal.pane.TerminalPane
import com.davils.kide.plugin.terminal.pane.marksOf
import com.davils.kiro.platform.terminal.frame.FoundLink
import com.davils.kiro.platform.terminal.input.TerminalKey
import com.davils.kiro.ui.terminal.screen.ScreenMark
import com.davils.kiro.ui.terminal.screen.ScreenMarkKind
import com.davils.kiro.ui.terminal.screen.TerminalScreen

internal class LinkMode(private val pane: TerminalPane, private val links: List<FoundLink>) : KeyMode {
    private var place: Int = links.lastIndex

    override fun marksOn(screen: TerminalScreen): List<ScreenMark> = links.flatMap { link ->
        marksOf(range = link.range, kind = ScreenMarkKind.Match, screen = screen)
    }

    override fun take(key: ModeKey) {
        val chosen = links[place]
        when {
            key.key in BACK || key.sign in BACK_SIGNS -> turn(-1)
            key.key in NEXT || key.sign in NEXT_SIGNS -> turn(1)
            key.key == TerminalKey.Enter -> finish(PaneWish.Open(chosen.target))
            key.sign in COPY -> finish(PaneWish.Copy(chosen.target))
            key.key == TerminalKey.Escape || key.sign == QUIT -> pane.steer(null)
        }
    }

    override fun leave() {
        pane.point(null)
    }

    fun show() {
        val link = links[place]
        pane.point(link)
        pane.tell(link.target)
    }

    private fun turn(steps: Int) {
        place = (place + steps).mod(links.size)
        show()
    }

    private fun finish(wish: PaneWish) {
        pane.steer(null)
        pane.wish(wish)
    }

    private companion object {
        val BACK: Set<TerminalKey> = setOf(TerminalKey.Up, TerminalKey.Left)
        val NEXT: Set<TerminalKey> = setOf(TerminalKey.Down, TerminalKey.Right, TerminalKey.Tab)
        val BACK_SIGNS: Set<String> = setOf("k", "h")
        val NEXT_SIGNS: Set<String> = setOf("j", "l")
        val COPY: Set<String> = setOf("c", "y")
        const val QUIT: String = "q"
    }
}
