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

package com.davils.kide.engine.core.data.service.project

import com.davils.kide.engine.core.data.dto.project.NewProjectRecord
import com.davils.kide.engine.core.data.dto.project.ProjectFault
import com.davils.kide.engine.core.infrastructure.directoryOf
import com.davils.kide.engine.core.infrastructure.isVacant
import com.davils.kide.engine.core.infrastructure.isWritableDirectory
import com.davils.kide.sdk.core.project.isPortableFileName
import java.nio.file.Path

internal fun placeOf(project: NewProjectRecord): Path? {
    val name = project.name.trim().takeIf(::isPortableFileName) ?: return null
    return directoryOf(project.location)?.resolve(name)
}

internal fun faultOf(project: NewProjectRecord): ProjectFault? {
    val name = project.name.trim()
    val unnamed = ProjectFault.NoName.takeIf { name.isEmpty() }
    val misnamed = ProjectFault.BadName.takeUnless { isPortableFileName(name) }
    val fault = unnamed ?: misnamed
    val location = directoryOf(project.location) ?: return ProjectFault.BadLocation
    return fault ?: faultOf(location = location, name = name)
}

private fun faultOf(location: Path, name: String): ProjectFault? {
    val occupied = ProjectFault.Occupied.takeUnless { location.resolve(name).isVacant() }
    return occupied ?: ProjectFault.NotWritable.takeUnless { location.isWritableDirectory() }
}
