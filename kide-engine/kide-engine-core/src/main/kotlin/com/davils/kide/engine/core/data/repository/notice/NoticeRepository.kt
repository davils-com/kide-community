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

package com.davils.kide.engine.core.data.repository.notice

import com.davils.kide.engine.core.data.mapper.notice.NoticeMapper
import com.davils.kide.engine.core.data.source.notice.NoticeSource
import com.davils.kide.engine.core.domain.model.notice.ShownNotice
import com.davils.kiro.application.core.data.Repository
import com.davils.kiro.application.core.data.toDomainList
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.map

internal class NoticeRepository(source: NoticeSource, mapper: NoticeMapper = NoticeMapper()) :
    Repository<NoticeSource>(source) {
    val notices: LiveValue<List<ShownNotice>> = source.records.map(mapper::toDomainList)

    suspend fun read() {
        source.read()
    }

    suspend fun remove(id: Long) {
        source.remove(id)
    }

    suspend fun clear() {
        source.clear()
    }
}
