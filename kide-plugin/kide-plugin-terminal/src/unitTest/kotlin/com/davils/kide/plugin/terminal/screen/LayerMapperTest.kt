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

package com.davils.kide.plugin.terminal.screen

import androidx.compose.ui.graphics.Color
import com.davils.kide.plugin.terminal.fixture.sentPixels
import com.davils.kide.plugin.terminal.fixture.terminalWith
import com.davils.kide.plugin.terminal.picture.PictureBook
import com.davils.kiro.platform.terminal.color.TerminalPalette
import com.davils.kiro.ui.terminal.screen.ScreenArea
import com.davils.kiro.ui.terminal.screen.ScreenPictureLayer
import com.davils.kiro.ui.terminal.screen.TerminalScreen
import com.davils.kiro.ui.terminal.view.TerminalMarkColors
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe

private const val CSI: String = "\u001B["

private const val SIDE: Int = 40

private const val CURSOR: String = "$CSI>1;2:1:1 q"

private val DARK: TerminalPalette = TerminalPalette.Dark

private val FRONT: Color = colorOf(DARK.foreground)

private val BACK: Color = colorOf(DARK.background)

private val BLUE: Color = colorOf(DARK.indexed(4))

private fun screenOf(text: String): TerminalScreen {
    val frame = terminalWith(text).frame()
    return ScreenMapper.screenOf(frame = frame, colors = ScreenMapper.colorsOf(frame), book = PictureBook())
}

private fun colorsAfter(text: String): TerminalMarkColors? = screenOf("$CURSOR$text").cursors.last().colors

class LayerMapperTest : FunSpec({
    test("a picture lies where the program put it") {
        val picture = screenOf(sentPixels(side = SIDE, keys = "z=-1,")).pictures.single()
        picture.area shouldBe ScreenArea(left = 0f, top = 0f, width = 4f, height = 2f)
        picture.layer shouldBe ScreenPictureLayer.BelowText
        picture.rows shouldBe 0..1
        picture.columns.toString() shouldBe "0..3"
        picture.cut.width shouldBe SIDE
    }

    test("a text of another size keeps its look and leaves its background to the line") {
        val screen = screenOf("$CSI;1;31;44m\u001B]66;s=2:n=1:d=2:v=1:h=2:w=2;big\u001B\\")
        val text = screen.texts.single()
        text.text shouldBe "big"
        text.scale shouldBe 1f
        text.look.isBold shouldBe true
        text.down shouldBe 1f
        text.across shouldBe 1f / 2
        val run = screen.lines[1].runs.first()
        run.look.background shouldBe BLUE
        run.text.isBlank() shouldBe true
        screen.text shouldBe "big"
    }

    test("the cursors besides the main one have its colors until a program changes them") {
        colorsAfter("").shouldBeNull()
        colorsAfter("$CSI>40;5:4 q") shouldBe TerminalMarkColors(background = BLUE, foreground = BACK)
        colorsAfter("$CSI>40;1 q") shouldBe TerminalMarkColors(background = FRONT, foreground = BACK)
        colorsAfter("$CSI>30;5:4 q") shouldBe
            TerminalMarkColors(background = colorOf(DARK.cursor), foreground = BLUE)
        colorsAfter("$CSI>40;5:4 q$CSI>30;1 q").run { this?.foreground } shouldBe BACK
    }
})
