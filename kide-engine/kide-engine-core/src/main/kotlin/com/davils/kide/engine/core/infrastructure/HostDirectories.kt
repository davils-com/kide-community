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

package com.davils.kide.engine.core.infrastructure

import com.davils.kore.core.failure.isolated
import java.nio.file.LinkOption
import java.nio.file.Path
import java.security.MessageDigest
import kotlin.io.path.exists
import kotlin.io.path.isDirectory
import kotlin.io.path.isWritable
import kotlin.io.path.useDirectoryEntries

private const val HOME: String = "~"
private const val KEY_LENGTH: Int = 16

internal val homeDirectory: Path get() = Path.of(System.getProperty("user.home"))

internal fun directoryOf(text: String): Path? {
    val trimmed = text.trim()
    val isBelowHome = trimmed == HOME || trimmed.startsWith("$HOME/") || trimmed.startsWith("$HOME\\")
    val full = "$homeDirectory${trimmed.removePrefix(HOME)}".takeIf { isBelowHome } ?: trimmed
    val parsed = isolated { Path.of(full) }
    val path = parsed.getOrNull()?.takeIf(Path::isAbsolute)
    return path?.normalize()
}

internal fun existingDirectoryOf(text: String): Path? {
    val real = directoryOf(text)?.realOrNull()
    return real?.takeIf(Path::isDirectory)
}

internal fun Path.realOrNull(): Path? {
    val real = isolated { toRealPath() }
    return real.getOrNull()
}

internal fun Path.isVacant(): Boolean {
    if (!exists(LinkOption.NOFOLLOW_LINKS)) return true
    val entries = isolated { useDirectoryEntries { found -> found.none() } }
    return isDirectory() && entries.getOrNull() == true
}

internal fun Path.isWritableDirectory(): Boolean {
    val existing = generateSequence(this, Path::getParent).firstOrNull { place -> place.exists() }
    return existing != null && existing.isDirectory() && existing.isWritable()
}

internal fun Path.missingDirectories(): List<Path> {
    val parents = generateSequence(this, Path::getParent)
    return parents.takeWhile { place -> !place.exists() }.toList()
}

internal fun Path.stableKey(): String {
    val digest = MessageDigest.getInstance("SHA-256").digest("$this".toByteArray())
    return digest.toHexString().take(KEY_LENGTH)
}
