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

package com.davils.kide.sdk.testing.internal

import com.davils.kaddon.core.addon.Addon
import com.davils.kaddon.core.addon.Unconfigured
import com.davils.kaddon.core.addon.UnconfiguredBuilder
import com.davils.kaddon.core.addon.createAddon
import com.davils.kide.sdk.core.notice.Notice
import com.davils.kide.sdk.core.plugin.PluginHandles
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal val CollectedNotices: Addon<UnconfiguredBuilder, Unconfigured, StateFlow<List<Notice>>> =
    createAddon(id = "com.davils.kide.notices") {
        val handles = declare(PluginHandles)
        start {
            val shown = MutableStateFlow(emptyList<Notice>())
            scope.launch {
                val seen = mutableSetOf<Any>()
                handles.values.collect { extensions ->
                    val fresh = extensions.map { extension -> extension.value }.filter(seen::add)
                    fresh.forEach { handle ->
                        scope.launch { handle.notices.collect { notice -> shown.update { all -> all + notice } } }
                    }
                }
            }
            shown.asStateFlow()
        }
    }
