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

package com.davils.kide.sdk.core.page.creation

/**
 * What the page that creates a project shows.
 *
 * Immutable and thread-safe.
 *
 * @property name the name of the project. Do not write it to the log.
 * @property location the directory the project is created in. Do not write it to the log.
 * @param kinds the kinds the user can choose from.
 * @property kind the id of the chosen kind, or `null` for an empty project.
 * @property isValid whether the project can be created with these values.
 * @property isBusy whether Kide creates the project right now, during which nothing changes.
 * @since 1.0.0
 */
public class NewProjectPageState(
    public val name: String,
    public val location: String,
    kinds: List<ProjectKind> = emptyList(),
    public val kind: String? = null,
    public val isValid: Boolean = false,
    public val isBusy: Boolean = false,
) {
    /**
     * The kinds the user can choose from, besides an empty project.
     *
     * @since 1.0.0
     */
    public val kinds: List<ProjectKind> = buildList { addAll(kinds) }

    override fun toString(): String = "NewProjectPageState(isValid=$isValid, isBusy=$isBusy)"
}
