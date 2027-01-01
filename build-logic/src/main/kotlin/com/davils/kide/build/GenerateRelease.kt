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

package com.davils.kide.build

import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction

@CacheableTask
abstract class GenerateRelease : DefaultTask() {
    @get:Input
    abstract val release: Property<String>

    @get:Input
    abstract val tagged: Property<Boolean>

    @get:Input
    abstract val packageName: Property<String>

    @get:OutputDirectory
    abstract val directory: DirectoryProperty

    @TaskAction
    fun generate() {
        val path = packageName.get().replace(oldChar = '.', newChar = '/')
        val file = directory.file("$path/Release.kt").get().asFile
        file.parentFile.mkdirs()
        val lines = listOf(
            "package ${packageName.get()}",
            "internal const val RELEASE: String = \"${release.get()}\"",
            "internal const val IS_RELEASE: Boolean = ${tagged.get()}",
        )
        file.writeText(lines.joinToString(separator = "\n\n", postfix = "\n"))
    }
}
