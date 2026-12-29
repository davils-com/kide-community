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

import java.io.File
import java.util.SortedMap
import java.util.TreeMap
import java.util.zip.ZipFile

private const val META_INF: String = "META-INF/"
private const val SERVICES: String = "META-INF/services/"
private const val MODULE: String = "module-info.class"
private const val SHOWN: Int = 5

private val DROPPED: List<Regex> = listOf(
    Regex("META-INF/MANIFEST\\.MF"),
    Regex("META-INF/INDEX\\.LIST"),
    Regex("META-INF/[^/]+\\.(SF|RSA|DSA|EC)"),
    Regex("META-INF/(versions|maven|proguard|com\\.android\\.tools)/.*"),
    Regex("META-INF/[^/]+\\.kotlin_module"),
)

private val LEGAL: Regex = Regex("(?i)(META-INF/)?(LICENSE|LICENCE|NOTICE|COPYING|AL2\\.0|LGPL2\\.1)[^/]*")

internal class PluginEntries(private val shared: SharedClasses) {
    private val entries: SortedMap<String, PluginEntry> = TreeMap()

    fun addDirectory(directory: File) {
        val files = directory.walk().filter(File::isFile)
        files.forEach { file ->
            val name = file.relativeTo(directory).invariantSeparatorsPath
            add(name = name, entry = PluginEntry(origin = "the plugin", content = file.readBytes()))
        }
    }

    fun addLibrary(library: File) {
        ZipFile(library).use { zip ->
            val entries = zip.entries().toList()
            val files = entries.filterNot { entry -> entry.isDirectory || isDropped(entry.name) }
            val names = files.map { entry -> entry.name }
            refuseMissing(library = library.name, names = names)
            val classes = names.filter(::isClass)
            if (classes.isNotEmpty() && classes.all(::isShared)) return
            files.filterNot { entry -> isShared(entry.name) }.forEach { entry ->
                val content = zip.getInputStream(entry).use { stream -> stream.readAllBytes() }
                val name = nameOf(entry = entry.name, library = library)
                add(name = name, entry = PluginEntry(origin = library.name, content = content))
            }
        }
    }

    fun complete(): Map<String, ByteArray> = entries.mapValues { (_, entry) -> entry.content }

    private fun refuseMissing(library: String, names: List<String>) {
        val missing = names.filter { name -> isShared(name) && name !in shared }
        if (missing.isEmpty()) return
        val shown = missing.take(SHOWN).joinToString()
        error(
            "$library has classes in packages a plugin takes from Kide, but Kide does not have them: $shown. The " +
                "plugin would fail once it needs them. Remove the library or use what the SDK offers.",
        )
    }

    private fun add(name: String, entry: PluginEntry) {
        val present = entries[name]
        entries[name] = present?.let { found -> joined(name = name, present = found, added = entry) } ?: entry
    }

    private fun joined(name: String, present: PluginEntry, added: PluginEntry): PluginEntry {
        if (present.content.contentEquals(added.content)) return present
        if (name.startsWith(SERVICES)) return present.followedBy(added)
        error("$name is in ${present.origin} and in ${added.origin}, and they differ")
    }

    private fun isDropped(name: String): Boolean =
        name.endsWith(MODULE) || DROPPED.any { pattern -> pattern.matches(name) }

    private fun nameOf(entry: String, library: File): String {
        if (!LEGAL.matches(entry)) return entry
        return "${META_INF}licenses/${library.nameWithoutExtension}/${entry.removePrefix(META_INF)}"
    }
}
