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

package com.davils.kide.engine.core.data.service

import com.davils.kide.engine.core.data.dto.HeadingRecord
import com.davils.kide.engine.core.data.source.HeadingSource
import com.davils.kiro.application.addon.navigation.route.Route
import com.davils.kiro.application.core.data.Service
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.liveValueOf
import com.davils.kiro.translation.core.format.Formats
import com.davils.kiro.translation.core.message.Message
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine

internal class HeadingService(
    pages: LiveValue<Map<Route, List<Message>>>,
    formats: StateFlow<Formats>,
) : HeadingSource,
    Service {
    override val records: LiveValue<List<HeadingRecord>> =
        liveValueOf(changes = combine(pages.changes, formats, ::recordsOf)) {
            recordsOf(pages = pages.current(), formats = formats.value)
        }

    private fun recordsOf(pages: Map<Route, List<Message>>, formats: Formats): List<HeadingRecord> =
        pages.flatMap { [route, labels] ->
            labels.mapIndexed { index, label ->
                HeadingRecord(route = route, label = label, text = label.text(formats), isTitle = index == 0)
            }
        }
}
