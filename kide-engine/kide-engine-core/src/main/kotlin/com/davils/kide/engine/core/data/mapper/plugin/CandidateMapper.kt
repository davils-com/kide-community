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

package com.davils.kide.engine.core.data.mapper.plugin

import com.davils.kide.engine.core.data.dto.plugin.CandidateRecord
import com.davils.kide.engine.core.domain.model.plugin.PluginCandidate
import com.davils.kiro.application.core.data.ToDomainMapper

internal class CandidateMapper(private val publisher: PublisherMapper = PublisherMapper()) :
    ToDomainMapper<CandidateRecord, PluginCandidate> {
    override fun toDomain(dto: CandidateRecord): PluginCandidate = PluginCandidate(
        id = dto.id,
        name = dto.name,
        version = dto.version,
        description = dto.description,
        publisher = dto.publisher?.let(publisher::toDomain),
        capabilities = dto.capabilities.sorted(),
        icon = dto.icon,
        installedVersion = dto.installedVersion,
        isTrusted = dto.isTrusted,
        isOtherPublisher = dto.isOtherPublisher,
    )
}
