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

import com.davils.kiro.ui.core.scheme.ColorScheme

/**
 * A theme as the page with the themes shows it.
 *
 * Immutable and thread-safe.
 *
 * @property id the id under which the settings name it.
 * @property scheme its name and its colors.
 * @property isOwn whether it is one of the user, which alone can be changed.
 * @since 1.0.0
 */
public class PageTheme(public val id: String, public val scheme: ColorScheme, public val isOwn: Boolean = false) {
    override fun equals(other: Any?): Boolean = other is PageTheme && values() == other.values()

    override fun hashCode(): Int = values().hashCode()

    override fun toString(): String = "PageTheme($id)"

    private fun values(): List<Any> = listOf(id, scheme, isOwn)
}
