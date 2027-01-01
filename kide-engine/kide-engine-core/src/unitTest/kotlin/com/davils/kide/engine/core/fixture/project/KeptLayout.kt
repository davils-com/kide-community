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

package com.davils.kide.engine.core.fixture.project

import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.exists
import com.davils.katalog.core.file.getOrNull
import com.davils.katalog.core.file.getOrThrow
import com.davils.katalog.core.path.Path
import com.davils.katalog.core.readText
import com.davils.katalog.core.writeText
import com.davils.kide.engine.core.data.dto.project.LayoutFault
import com.davils.kide.engine.core.data.service.project.ProjectLayout
import com.davils.kide.engine.core.data.service.project.ProjectLayouts
import com.davils.kide.engine.core.data.service.project.ProjectStates
import io.kotest.core.TestConfiguration
import io.kotest.engine.spec.tempdir

private const val KEY: String = "nori"

internal class KeptLayout(
    val files: FileSystem,
    val place: Path,
    val faults: List<LayoutFault?>,
    val layout: () -> ProjectLayout,
) {
    suspend fun write(name: String, text: String) {
        val written = files.writeText(place.child(name), text)
        val _ = written.getOrThrow()
    }

    suspend fun textOf(name: String): String = files.readText(place.child(name)).getOrThrow()

    suspend fun has(name: String): Boolean? = files.exists(place.child(name)).getOrNull()
}

internal suspend fun TestConfiguration.keptLayout(block: suspend KeptLayout.() -> Unit) {
    withFiles(tempdir()) { files, scope ->
        val faults = mutableListOf<LayoutFault?>()
        val layouts = ProjectLayouts(files = files, scope = scope)
        val place = ProjectStates(files).placeOf(KEY)
        val kept = KeptLayout(files = files, place = place, faults = faults) { layouts.of(KEY, faults::add) }
        kept.block()
    }
}
