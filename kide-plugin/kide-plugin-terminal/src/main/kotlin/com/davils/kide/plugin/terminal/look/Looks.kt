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

package com.davils.kide.plugin.terminal.look

import com.davils.kide.plugin.terminal.look.source.AlacrittyLook
import com.davils.kide.plugin.terminal.look.source.GhosttyLook
import com.davils.kide.plugin.terminal.look.source.KittyLook
import com.davils.kide.plugin.terminal.look.source.KonsoleLook
import com.davils.kide.plugin.terminal.look.source.WindowsTerminalLook
import com.davils.kiro.platform.terminal.color.TerminalPalette

internal class Looks(files: LookFiles) {
    private val sources: Map<LookChoice, LookSource> = mapOf(
        LookChoice.Kitty to KittyLook(files),
        LookChoice.Ghostty to GhosttyLook(files),
        LookChoice.Alacritty to AlacrittyLook(files),
        LookChoice.Konsole to KonsoleLook(files),
        LookChoice.WindowsTerminal to WindowsTerminalLook(files),
    )

    suspend fun paletteOf(choice: LookChoice, usual: TerminalPalette): TerminalPalette {
        val found = sources[choice]?.find(usual.isDark)
        return found?.toPalette(usual) ?: usual
    }
}
