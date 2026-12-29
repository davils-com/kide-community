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

private const val MAX_NAME_BYTES: Int = 255
private const val FORBIDDEN: String = "<>:\"/\\|?*"
private val DEVICES: Set<String> = buildSet {
    addAll(listOf("CON", "PRN", "AUX", "NUL"))
    for (number in 0..9) addAll(listOf("COM$number", "LPT$number"))
}

/**
 * Whether a file or a directory can have the name [name] on every system Kide runs on, so that a project somebody
 * checks out on another one is complete.
 *
 * Refused are an empty name, one with more than 255 bytes, control characters, the characters Windows forbids, a blank
 * at the start, a blank or a dot at the end and the names of the devices of Windows, such as `NUL` or `con.txt`.
 *
 * @param name the name, without a path.
 * @return whether every system takes it.
 * @since 1.0.0
 */
public fun isPortableFileName(name: String): Boolean {
    val isLong = name.toByteArray().size > MAX_NAME_BYTES
    val isFramed = name.startsWith(' ') || name.endsWith(' ') || name.endsWith('.')
    val isForbidden = name.any { char -> char in FORBIDDEN || char.isISOControl() }
    val base = name.substringBefore('.').trim()
    val isDevice = base.uppercase() in DEVICES
    return name.isNotEmpty() && listOf(isLong, isFramed, isForbidden, isDevice).none { isBroken -> isBroken }
}
