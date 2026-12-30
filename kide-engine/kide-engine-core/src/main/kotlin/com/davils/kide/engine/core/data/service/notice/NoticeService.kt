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

package com.davils.kide.engine.core.data.service.notice

import com.davils.kide.engine.core.data.dto.notice.NoticeRecord
import com.davils.kide.engine.core.data.source.notice.NoticeSource
import com.davils.kide.sdk.core.notice.Notice
import com.davils.kiro.application.core.data.Service
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.asLiveValue
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.message.Message
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicLong
import kotlin.time.Clock

private const val MAX_NOTICES: Int = 200

internal class NoticeService(private val log: NoticeLog, private val clock: Clock = Clock.System) :
    NoticeSource,
    Service {
    private val kept: MutableStateFlow<List<NoticeRecord>> = MutableStateFlow(emptyList())
    private val last: AtomicLong = AtomicLong()

    override val records: LiveValue<List<NoticeRecord>> = kept.asLiveValue()

    fun show(notice: Notice, source: String? = null, plugin: String? = null) {
        val record = NoticeRecord(
            id = last.incrementAndGet(),
            title = notice.title,
            text = notice.text,
            level = notice.level,
            shown = clock.now(),
            source = source,
            plugin = plugin,
            route = notice.route,
        )
        kept.update { known -> (listOf(record) + known).take(MAX_NOTICES) }
        log.shown(record)
    }

    fun release(plugin: String, formats: Formats) {
        kept.update { known ->
            known.map { record -> record.takeIf { record.plugin != plugin } ?: record.plain(formats) }
        }
    }

    override suspend fun read() {
        kept.update { known -> known.map { record -> record.copy(isRead = true) } }
    }

    override suspend fun remove(id: Long) {
        kept.update { known -> known.filterNot { record -> record.id == id } }
    }

    override suspend fun clear() {
        kept.value = emptyList()
    }

    private fun NoticeRecord.plain(formats: Formats): NoticeRecord = copy(
        title = Message.of(title.text(formats)),
        text = text?.let { message -> Message.of(message.text(formats)) },
        route = null,
    )
}
