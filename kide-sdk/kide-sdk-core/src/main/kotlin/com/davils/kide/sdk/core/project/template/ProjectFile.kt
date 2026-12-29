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

package com.davils.kide.sdk.core.project.template

import com.davils.katalog.core.path.RelativePath
import kotlinx.io.bytestring.ByteString

/**
 * One file of a new project, as a [ProjectTemplate] describes it.
 *
 * Immutable and thread-safe.
 *
 * @property path where the file lies below the directory of the project.
 * @property content what the file holds.
 * @since 1.0.0
 */
public class ProjectFile internal constructor(public val path: RelativePath, public val content: ByteString) {
    override fun equals(other: Any?): Boolean = other is ProjectFile && other.path == path && other.content == content

    override fun hashCode(): Int = listOf(path, content).hashCode()

    override fun toString(): String = "ProjectFile($path, ${content.size} bytes)"
}
