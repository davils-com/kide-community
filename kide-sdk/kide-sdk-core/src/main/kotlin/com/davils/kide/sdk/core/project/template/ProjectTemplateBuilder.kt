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
import com.davils.kide.sdk.core.project.isPortableFileName
import com.davils.kore.core.annotation.DavilsDsl
import kotlinx.io.bytestring.ByteString
import kotlinx.io.bytestring.encodeToByteString

private val RESERVED: Set<String> = setOf(".git", ".kide")

/**
 * Describes the files of a new project.
 *
 * Everything in a project can be checked in to Git, so a template keeps to what every machine reads alike: no absolute
 * paths, no secrets and nothing personal. Git keeps no empty directories, which is why there is no function for one; a
 * directory comes with its first file.
 *
 * Not thread-safe; it lives for one description.
 *
 * @property name the name of the project, as the user typed it.
 * @since 1.0.0
 */
@DavilsDsl
public class ProjectTemplateBuilder internal constructor(public val name: String) {
    private val files: MutableMap<String, ProjectFile> = linkedMapOf()
    private var size: Long = 0

    /**
     * Adds a text file in UTF-8. Its lines end with a line feed, whatever [text] ends them with.
     *
     * @param path the path below the directory of the project, with `/` between the names.
     * @param text what the file holds.
     * @throws IllegalArgumentException if [path] breaks a rule, see [file], or a limit is reached.
     * @since 1.0.0
     */
    public fun text(path: String, text: String) {
        val unix = text.replace(oldValue = "\r\n", newValue = "\n")
        file(path = path, content = unix.encodeToByteString())
    }

    /**
     * Adds a file.
     *
     * @param path the path below the directory of the project, with `/` between the names.
     * @param content what the file holds.
     * @throws IllegalArgumentException if [path] leads out of the project, has a name that not every system takes, lies
     *   in `.git` or `.kide`, or differs from another one in upper and lower case only; or if the project gets more
     *   than [MAX_FILES] files or [MAX_BYTES] bytes.
     * @since 1.0.0
     */
    public fun file(path: String, content: ByteString) {
        val place = requireNotNull(RelativePath.parseOrNull(path)) { "The path of a file stays in the project" }
        val names = place.segments
        require(names.isNotEmpty() && names.all(::isPortableFileName)) { "Not every system takes the path of a file" }
        require(names.first().lowercase() !in RESERVED) { "A template writes nothing to .git and .kide" }
        val key = "$place".lowercase()
        require(files.keys.none { known -> isClash(known, key) }) { "A path is taken by another file" }
        size += content.size
        require(files.size < MAX_FILES && size <= MAX_BYTES) { "A template describes too much" }
        files[key] = ProjectFile(path = place, content = content)
    }

    internal fun build(): List<ProjectFile> = buildList { addAll(files.values) }

    private fun isClash(known: String, path: String): Boolean =
        known == path || known.startsWith("$path/") || path.startsWith("$known/")

    /**
     * The limits of a template.
     *
     * @since 1.0.0
     */
    public companion object {
        /**
         * The most files a template describes.
         *
         * @since 1.0.0
         */
        public const val MAX_FILES: Int = 1_000

        /**
         * The most bytes the files of a template hold together, 16 MiB.
         *
         * @since 1.0.0
         */
        public const val MAX_BYTES: Long = 16_777_216
    }
}
