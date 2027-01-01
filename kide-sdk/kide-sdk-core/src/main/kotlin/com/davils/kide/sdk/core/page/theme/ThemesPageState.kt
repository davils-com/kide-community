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

package com.davils.kide.sdk.core.page.theme

import com.davils.kide.sdk.core.page.PageValue

/**
 * What the page with the themes shows, with the changes that are not applied yet.
 *
 * Immutable and thread-safe.
 *
 * @param themes the themes somebody can choose.
 * @property lightTheme the id of the theme for the light appearance, or `null` for the one of Kide.
 * @property darkTheme the id of the theme for the dark appearance, or `null` for the one of Kide.
 * @property areOwnThemesAllowed whether the user may keep themes of their own; an administrator can forbid them.
 * @since 1.0.0
 */
public class ThemesPageState(
    themes: List<PageTheme>,
    public val lightTheme: PageValue<String?> = PageValue(null),
    public val darkTheme: PageValue<String?> = PageValue(null),
    public val areOwnThemesAllowed: Boolean = true,
) {
    /**
     * The themes somebody can choose.
     *
     * @since 1.0.0
     */
    public val themes: List<PageTheme> = buildList { addAll(themes) }

    override fun toString(): String =
        "ThemesPageState(themes=${themes.size}, lightTheme=$lightTheme, darkTheme=$darkTheme)"
}
