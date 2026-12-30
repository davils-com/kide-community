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

package com.davils.kide.sdk.core.plugin.internal

import com.davils.kide.sdk.core.notice.Notice
import com.davils.kide.sdk.core.notice.Notices
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

private const val WAITING: Int = 64

internal class NoticeChannel : Notices {
    private val channel: Channel<Notice> = Channel(capacity = WAITING, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    val shown: Flow<Notice> = channel.receiveAsFlow()

    override fun show(notice: Notice) {
        val _ = channel.trySend(notice)
    }

    fun close() {
        val _ = channel.close()
    }
}
