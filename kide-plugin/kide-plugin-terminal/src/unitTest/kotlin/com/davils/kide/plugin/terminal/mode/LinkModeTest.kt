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

import com.davils.kide.plugin.terminal.fixture.PaneBench
import com.davils.kide.plugin.terminal.fixture.paneOf
import com.davils.kide.plugin.terminal.fixture.usualOptions
import com.davils.kide.plugin.terminal.link.LinkFinder
import com.davils.kide.plugin.terminal.pane.PaneOptions
import com.davils.kide.plugin.terminal.pane.PaneWish
import com.davils.kiro.platform.terminal.input.TerminalKey
import com.davils.kiro.ui.terminal.screen.ScreenMarkKind
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

private const val WIDE: Int = 60

private const val WEB: String = "https://a.example"

private const val PATH: String = "src/Main.kt:3"

private suspend fun choosing(options: PaneOptions = usualOptions()): PaneBench {
    val bench = paneOf(text = "see $WEB and\r\n$PATH", columns = WIDE, options = options)
    val links = bench.pane.session.read { terminal -> LinkFinder.all(terminal, 0L..1L) }
    val mode = LinkMode(bench.pane, links)
    bench.pane.steer(mode)
    mode.show()
    return bench
}

private fun PaneBench.take(key: TerminalKey? = null, sign: String = ""): PaneBench {
    pane.mode?.take(ModeKey(key = key, sign = sign))
    return this
}

class LinkModeTest : FunSpec({
    test("starts at the last link and says it") {
        val bench = choosing()
        bench.pane.link?.target shouldBe PATH
        bench.pane.view.announcement shouldBe PATH
        val marks = bench.pane.mode?.marksOn(bench.screen)
        marks.orEmpty().filter { mark -> mark.kind == ScreenMarkKind.Match } shouldHaveSize 2
    }

    test("goes round and opens the link") {
        val bench = choosing().take(TerminalKey.Up)
        bench.pane.link?.target shouldBe WEB
        bench.take(sign = "k").take(sign = "j")
        bench.take(TerminalKey.Enter)
        bench.wish().shouldBeInstanceOf<PaneWish.Open>().target shouldBe WEB
        bench.pane.mode.shouldBeNull()
        bench.pane.link.shouldBeNull()
    }

    test("copies the link") {
        val bench = choosing()
        bench.take(TerminalKey.Tab).take(sign = "c")
        bench.wish().shouldBeInstanceOf<PaneWish.Copy>().text shouldBe WEB
    }

    test("opens no link where an administrator forbids it") {
        val forbidden = PaneOptions(
            isMac = false,
            isOptionAlt = false,
            isCopiedOnSelect = false,
            areLinksOpened = false,
        )
        val bench = choosing(forbidden)
        bench.take(TerminalKey.Enter)
        bench.pane.wish(PaneWish.Paste)
        bench.wish() shouldBe PaneWish.Paste
    }

    test("ends without doing anything") {
        listOf(choosing().take(TerminalKey.Escape), choosing().take(sign = "q")).forEach { bench ->
            bench.pane.mode.shouldBeNull()
            bench.pane.link.shouldBeNull()
        }
    }
})
