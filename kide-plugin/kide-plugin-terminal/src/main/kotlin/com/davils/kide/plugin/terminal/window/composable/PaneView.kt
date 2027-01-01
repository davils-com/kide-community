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

package com.davils.kide.plugin.terminal.window.composable

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.davils.kide.plugin.terminal.board.BoardHand
import com.davils.kide.plugin.terminal.board.BoardState
import com.davils.kide.plugin.terminal.board.PaneTools
import com.davils.kide.plugin.terminal.link.LinkFinder
import com.davils.kide.plugin.terminal.link.LinkKind
import com.davils.kide.plugin.terminal.link.LinkTargets
import com.davils.kide.plugin.terminal.look.Looks
import com.davils.kide.plugin.terminal.pane.PaneWish
import com.davils.kide.plugin.terminal.pane.TerminalPane
import com.davils.kide.plugin.terminal.profile.Profiles
import com.davils.kide.plugin.terminal.search.composable.SearchBar
import com.davils.kide.plugin.terminal.settings.OptionsStore
import com.davils.kide.plugin.terminal.texts.TerminalTexts
import com.davils.kide.plugin.terminal.window.TerminalFonts
import com.davils.kide.sdk.core.service.currentService
import com.davils.kiro.platform.terminal.color.TerminalPalette
import com.davils.kiro.ui.components.contextmenu.ContextMenu
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.color.TerminalColors
import com.davils.kiro.ui.core.translation.text
import com.davils.kiro.ui.terminal.view.TERMINAL_WHEEL_LINES
import com.davils.kiro.ui.terminal.view.TerminalView
import com.davils.kiro.ui.terminal.view.TerminalViewStyle
import com.davils.kiro.ui.terminal.view.terminalViewStyle
import com.davils.kore.core.failure.isolated

private const val RGB: Int = 0xFF_FFFF

private const val MAC_STEP: Float = 10f

@Composable
internal fun PaneView(pane: TerminalPane, hand: BoardHand, tools: PaneTools, state: BoardState) {
    val usual = rememberPalette()
    val looks = currentService<Looks>()
    val profiles = currentService<Profiles>()
    val session by pane.session.state.collectAsState()
    val look = profiles.lookIn(folder = session.folder, host = session.host) ?: pane.look
    val palette by produceState(initialValue = usual, usual, look) { value = looks.paletteOf(look, usual) }
    SideEffect { pane.paint(palette) }
    Seen(pane)
    LaunchedEffect(pane) { pane.seek() }
    LaunchedEffect(pane) { pane.follow() }
    LaunchedEffect(pane) { pane.run() }
    LaunchedEffect(pane) { pane.listen() }
    LaunchedEffect(pane) { pane.draw() }
    Wishes(pane, hand)
    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f)) {
            val more = listOf(
                toolMenu(pane = pane, tools = tools, isShared = state.isShared),
                layoutMenu(layouts = state.layouts, hand = hand, tools = tools),
            )
            ContextMenu(menu = paneMenu(pane = pane, hand = hand, more = more), modifier = Modifier.fillMaxSize()) {
                Screen(pane)
            }
            val corner = Modifier.align(Alignment.BottomStart)
            pane.told?.let { command -> CommandNote(command = command, modifier = corner) }
            PaneSigns(pane = pane, isShared = state.isShared, modifier = Modifier.align(Alignment.BottomEnd))
            SearchBar(
                search = pane.search,
                onTurn = tools::turn,
                onClose = {
                    pane.search.look(null)
                    pane.mark()
                    hand.refocus()
                },
                modifier = Modifier.align(Alignment.TopEnd),
            )
            pane.link?.let { link -> Target(target = link.target, modifier = corner) }
        }
        SessionNote(pane)
    }
}

@Composable
private fun Wishes(pane: TerminalPane, hand: BoardHand) {
    val links = LocalUriHandler.current
    val targets = currentService<LinkTargets>()
    val open: suspend (String) -> Unit = { target ->
        when (LinkFinder.kindOf(target)) {
            null -> targets.openAdded(target)
            LinkKind.Web -> links.open(target)
            LinkKind.Hash -> hand.write(target)
            LinkKind.Path -> targets.open(target = target, folder = pane.folder)
        }
    }
    LaunchedEffect(pane, hand) {
        pane.wishes.collect { wish ->
            when (wish) {
                PaneWish.Paste -> hand.paste(pane)
                PaneWish.Restart -> pane.again()
                is PaneWish.Copy -> hand.write(wish.text)
                is PaneWish.Take -> hand.take(wish.text)
                is PaneWish.Open -> open(wish.target)
            }
        }
    }
}

@Composable
private fun Seen(pane: TerminalPane) {
    val isFocused = LocalWindowInfo.current.isWindowFocused
    SideEffect { pane.watch.see(isFocused) }
    DisposableEffect(pane) { onDispose { pane.watch.see(false) } }
}

private fun UriHandler.open(target: String) {
    val _ = isolated { openUri(target) }
}

@Composable
private fun Screen(pane: TerminalPane) {
    val store = currentService<OptionsStore>()
    val options by store.options.collectAsState()
    val usual = terminalViewStyle()
    val family = remember(options.fontFamily) { TerminalFonts.familyOf(options.fontFamily) } ?: usual.text.fontFamily
    val style = usual.copy(
        colors = coloured(usual, pane),
        text = usual.text.copy(fontFamily = family, fontSize = options.fontSize.sp),
        hasLigatures = options.hasLigatures,
    )
    val step = MAC_STEP / (options.fontSize * style.lineHeight)
    TerminalView(
        state = pane.view,
        input = pane.input,
        modifier = Modifier.fillMaxSize(),
        label = TerminalTexts.title.text(),
        wheelLines = step.takeIf { pane.options().isMac } ?: TERMINAL_WHEEL_LINES,
        style = style,
    )
}

@Composable
private fun Target(target: String, modifier: Modifier) {
    val theme = Theme.current
    Text(
        text = target,
        modifier = modifier.background(theme.colors.surface.raised).padding(horizontal = 8.dp, vertical = 2.dp),
        maxLines = 1,
    )
}

@Composable
private fun rememberPalette(): TerminalPalette {
    val theme = Theme.current
    return remember(theme) {
        val colors = TerminalColors.of(theme.colors)
        TerminalPalette(
            foreground = rgbOf(colors.foreground),
            background = rgbOf(colors.background),
            cursor = rgbOf(colors.cursor),
            selection = rgbOf(colors.selection),
            selectionText = rgbOf(colors.selectionText),
            ansi = colors.ansi.map(::rgbOf),
            isDark = theme.isDark,
        )
    }
}

private fun coloured(style: TerminalViewStyle, pane: TerminalPane): TerminalColors {
    val shown = pane.colors ?: return style.colors
    return style.colors.copy(background = shown.background, foreground = shown.foreground, cursor = shown.cursor)
}

private fun rgbOf(color: Color): Int = color.toArgb() and RGB
