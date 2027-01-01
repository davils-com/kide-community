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

package com.davils.kide.plugin.terminal.look

import com.davils.kiro.platform.terminal.process.host.HostFacts
import com.davils.kiro.platform.terminal.process.host.HostFiles

internal class LookFiles(private val facts: HostFacts, private val files: HostFiles) {
    val config: String get() = placeOf(variable = "XDG_CONFIG_HOME", usual = ".config")
    val data: String get() = placeOf(variable = "XDG_DATA_HOME", usual = ".local/share")
    val home: String get() = facts.home

    fun variable(name: String): String? = facts.environment[name]?.takeIf(String::isNotEmpty)

    suspend fun first(places: List<String>): LookFile? {
        for (place in places) files.text(place)?.let { text -> return LookFile(path = place, text = text) }
        return null
    }

    fun beside(file: LookFile, name: String): String {
        val isHome = name.startsWith("~/")
        val isWhole = name.startsWith('/') || name.drop(1).startsWith(":")
        val folder = file.path.substringBeforeLast('/')
        if (isHome) return "$home${name.drop(1)}"
        return name.takeIf { isWhole } ?: "$folder/$name"
    }

    private fun placeOf(variable: String, usual: String): String = variable(variable) ?: "$home/$usual"
}
