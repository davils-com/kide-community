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

package com.davils.kide.plugin.terminal.settings

import com.davils.kide.plugin.terminal.profile.TerminalProfile
import com.davils.kiro.platform.terminal.TerminalSettings
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.core.configuration
import kotlinx.serialization.Serializable
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

private const val USUAL_SIZE: Int = 13

private const val USUAL_NOTICE: Int = 30

private const val USUAL_HISTORY: Int = 10_000

internal val SIZES: IntRange = 6..72

internal val NOTICE: IntRange = 0..86_400

internal val HISTORY: IntRange = 0..1_000_000

internal val terminalOptions: ConfigDefinition<TerminalOptions> = configuration(id = "com-davils-kide-terminal")

@Serializable
internal data class TerminalOptions(
    val defaultProfile: String = "",
    val profiles: List<TerminalProfile> = emptyList(),
    val fontFamily: String = "",
    val fontSize: Int = USUAL_SIZE,
    val hasLigatures: Boolean = true,
    val cursor: CursorChoice = CursorChoice.Block,
    val isCursorBlinking: Boolean = true,
    val historyLines: Int = USUAL_HISTORY,
    val isOptionAlt: Boolean = false,
    val isCopiedOnSelect: Boolean = false,
    val isPasteAsked: Boolean = true,
    val isCloseAsked: Boolean = true,
    val clipboard: ClipboardChoice = ClipboardChoice.Ask,
    val isIntegrated: Boolean = true,
    val isPictureShown: Boolean = true,
    val noticeSeconds: Int = USUAL_NOTICE,
    val areLinksOpened: Boolean = true,
    val isSavable: Boolean = true,
    val isRecordable: Boolean = true,
    val allowedShells: List<String> = emptyList(),
    val snippets: List<Snippet> = emptyList(),
) {
    val isClipboardTaken: Boolean get() = clipboard != ClipboardChoice.Forbid

    val patience: Duration? get() = noticeSeconds.takeIf { it > 0 }?.seconds

    override fun toString(): String = "TerminalOptions(profiles=${profiles.size})"

    fun toSettings(): TerminalSettings = TerminalSettings(
        historyLines = historyLines.coerceIn(HISTORY),
        cursorShape = cursor.shape,
        isCursorBlinking = isCursorBlinking,
        isClipboardWritable = isClipboardTaken,
        isPictureShown = isPictureShown,
    )
}
