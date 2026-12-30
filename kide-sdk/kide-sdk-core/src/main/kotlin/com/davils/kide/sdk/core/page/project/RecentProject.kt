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

package com.davils.kide.sdk.core.page.project

import kotlin.time.Instant

/**
 * A project in the list of the projects, open or not. Two of them are equal when they have the same [path].
 *
 * Immutable and thread-safe.
 *
 * @property name the name of the project. Do not write it to the log.
 * @property path the directory of the project on the computer. Do not write it to the log.
 * @property opened when it was opened last.
 * @property isMissing whether its directory is gone.
 * @since 1.0.0
 */
public class RecentProject(
    public val name: String,
    public val path: String,
    public val opened: Instant,
    public val isMissing: Boolean = false,
) {
    override fun equals(other: Any?): Boolean = other is RecentProject && other.path == path

    override fun hashCode(): Int = path.hashCode()

    override fun toString(): String = "RecentProject(isMissing=$isMissing)"
}
