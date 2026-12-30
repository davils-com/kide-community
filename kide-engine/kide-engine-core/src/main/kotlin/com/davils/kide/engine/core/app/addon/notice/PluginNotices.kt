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

package com.davils.kide.engine.core.app.addon.notice

import com.davils.kaddon.core.extension.Extension
import com.davils.kide.engine.core.data.service.notice.NoticeService
import com.davils.kide.sdk.core.plugin.PluginHandle
import com.davils.kiro.translation.core.format.Formats
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

internal class PluginNotices(private val service: NoticeService, private val formats: () -> Formats) {
    suspend fun follow(handles: StateFlow<List<Extension<PluginHandle>>>) {
        coroutineScope {
            val heard = mutableSetOf<PluginHandle>()
            handles.collect { extensions ->
                val loaded = extensions.map { extension -> extension.value }
                heard.retainAll(loaded.toSet())
                loaded.filter(heard::add).forEach { handle -> launch { hear(handle) } }
            }
        }
    }

    private suspend fun hear(handle: PluginHandle) {
        handle.notices.collect { notice -> service.show(notice = notice, source = handle.name, plugin = handle.id) }
        service.release(plugin = handle.id, formats = formats())
    }
}
