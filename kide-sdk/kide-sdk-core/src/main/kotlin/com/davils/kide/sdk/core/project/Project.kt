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

package com.davils.kide.sdk.core.project

import com.davils.katalog.core.path.Path

/**
 * A project that is open in Kide: a directory with a name.
 *
 * Its files are read and written through the files of [com.davils.kide.sdk.core.plugin.PluginScope.files] below
 * [root], and no path below it leads out of the directory. Kide does not watch the directory: what another program
 * changes in it is not reported. Two projects are equal when they have the same root.
 *
 * The project stays open while its directory is gone, for example because it was moved. Reading and writing below
 * [root] fail until it is back, and nothing creates the directory again.
 *
 * Immutable and thread-safe.
 *
 * @property name the name the user gave the project. Do not write it to the log.
 * @property root the directory of the project, on a mount that exists while the project is open.
 * @since 1.0.0
 */
public class Project(public val name: String, public val root: Path) {
    override fun equals(other: Any?): Boolean = other is Project && other.root == root

    override fun hashCode(): Int = root.hashCode()

    override fun toString(): String = "Project($root)"
}
