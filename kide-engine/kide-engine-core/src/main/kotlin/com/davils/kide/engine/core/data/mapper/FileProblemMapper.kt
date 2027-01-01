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

package com.davils.kide.engine.core.data.mapper

import com.davils.kide.engine.core.data.dto.file.FileFault
import com.davils.kide.engine.core.data.dto.file.FileFaultRecord
import com.davils.kide.engine.core.domain.model.file.FileProblem
import com.davils.kide.engine.core.domain.model.file.FileProblemReason
import com.davils.kiro.application.core.data.ToDomainMapper

internal class FileProblemMapper : ToDomainMapper<FileFaultRecord, FileProblem> {
    override fun toDomain(dto: FileFaultRecord): FileProblem =
        FileProblem(place = dto.file, reason = reasonOf(dto.fault))

    private fun reasonOf(fault: FileFault): FileProblemReason = when (fault) {
        FileFault.Newer -> FileProblemReason.Newer
        FileFault.Invalid -> FileProblemReason.Invalid
        FileFault.Refused -> FileProblemReason.Refused
        FileFault.Unread -> FileProblemReason.Unread
    }
}
