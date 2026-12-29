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

package com.davils.kide.sdk.archive.internal

import com.davils.kaddon.loader.visibility.SharedPackages
import com.davils.kide.sdk.manifest.SdkPackages
import java.io.File
import java.util.zip.ZipFile

private const val CLASS: String = ".class"

private val PLACES: List<String> = (SharedPackages.DEFAULTS + SdkPackages.ALL).map { name -> "${placeOf(name)}/" }

private fun placeOf(name: String): String = name.replace(oldChar = '.', newChar = '/')

internal fun isClass(name: String): Boolean = name.endsWith(CLASS)

internal fun isShared(name: String): Boolean = isClass(name) && PLACES.any { place -> name.startsWith(place) }

internal class SharedClasses private constructor(private val names: Set<String>) {
    operator fun contains(name: String): Boolean = name in names

    companion object {
        fun of(libraries: Set<File>): SharedClasses {
            val names = libraries.filter(File::isFile).flatMap(::sharedIn)
            return SharedClasses(names.toSet())
        }

        private fun sharedIn(library: File): List<String> = ZipFile(library).use { zip ->
            val names = zip.stream().map { entry -> entry.name }
            names.filter(::isShared).toList()
        }
    }
}
