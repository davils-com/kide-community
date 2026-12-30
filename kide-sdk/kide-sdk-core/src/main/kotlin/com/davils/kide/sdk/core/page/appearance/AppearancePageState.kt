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

package com.davils.kide.sdk.core.page.appearance

import com.davils.kide.sdk.core.page.PageValue
import com.davils.kiro.application.addon.navigation.appearance.ColorMode

/**
 * What the page with the appearance shows, with the changes that are not applied yet.
 *
 * Immutable and thread-safe.
 *
 * @property colorMode whether Kide is light or dark.
 * @property fontSize the size of the text in points.
 * @property interfaceScale the size of everything in percent.
 * @property fontSizes the sizes the text can have, in points.
 * @param interfaceScales the sizes everything can have, in percent.
 * @since 1.0.0
 */
public class AppearancePageState(
    public val colorMode: PageValue<ColorMode>,
    public val fontSize: PageValue<Int>,
    public val interfaceScale: PageValue<Int>,
    public val fontSizes: IntRange,
    interfaceScales: List<Int>,
) {
    /**
     * The sizes everything can have, in percent.
     *
     * @since 1.0.0
     */
    public val interfaceScales: List<Int> = buildList { addAll(interfaceScales) }

    override fun toString(): String =
        "AppearancePageState(colorMode=$colorMode, fontSize=$fontSize, interfaceScale=$interfaceScale)"
}
