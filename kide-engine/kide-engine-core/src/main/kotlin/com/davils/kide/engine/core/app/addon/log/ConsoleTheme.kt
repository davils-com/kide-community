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

package com.davils.kide.engine.core.app.addon.log

import com.davils.kheck.core.format.plain.CauseStyles
import com.davils.kheck.core.format.plain.EntryStyles
import com.davils.kheck.core.format.plain.PlainTheme
import com.davils.kheck.core.style.Color
import com.davils.kheck.core.style.segmentStyle
import com.davils.kheck.core.style.textStyle

internal val ConsoleTheme: PlainTheme = PlainTheme.Default.derived {
    thread = segmentStyle { foreground = Color.Magenta }
    markers = segmentStyle {
        foreground = Color.BrightMagenta
        isBold = true
    }
    message = segmentStyle { byLevel { error { foreground = Color.Red } } }
    entries = EntryStyles(
        key = segmentStyle { foreground = Color.Blue },
        value = segmentStyle { foreground = Color.Green },
        punctuation = segmentStyle { foreground = Color.BrightBlack },
    )
    cause = CauseStyles(
        type = textStyle {
            foreground = Color.Red
            isBold = true
        },
        label = textStyle { foreground = Color.Yellow },
        frame = textStyle { foreground = Color.BrightBlack },
        location = textStyle { foreground = Color.BrightBlack },
    )
}
