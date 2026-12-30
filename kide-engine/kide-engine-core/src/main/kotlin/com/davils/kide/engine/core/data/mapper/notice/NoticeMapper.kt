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

package com.davils.kide.engine.core.data.mapper.notice

import com.davils.kide.engine.core.data.dto.notice.NoticeRecord
import com.davils.kide.engine.core.domain.model.notice.ShownNotice
import com.davils.kiro.application.core.data.ToDomainMapper

internal class NoticeMapper : ToDomainMapper<NoticeRecord, ShownNotice> {
    override fun toDomain(dto: NoticeRecord): ShownNotice = ShownNotice(
        id = dto.id,
        title = dto.title,
        text = dto.text,
        level = dto.level,
        shown = dto.shown,
        source = dto.source,
        route = dto.route,
        isRead = dto.isRead,
    )
}
