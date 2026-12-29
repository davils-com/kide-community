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

package com.davils.kide.engine.core.data.mock

import com.davils.kide.engine.core.data.dto.HeadingRecord
import com.davils.kide.engine.core.data.source.HeadingSource
import com.davils.kiro.application.core.data.Mock
import com.davils.kiro.application.core.domain.LiveValue
import com.davils.kiro.application.core.domain.asLiveValue
import kotlinx.coroutines.flow.MutableStateFlow

internal class HeadingMock(headings: List<HeadingRecord> = emptyList()) : HeadingSource, Mock {
    val kept: MutableStateFlow<List<HeadingRecord>> = MutableStateFlow(headings)

    override val records: LiveValue<List<HeadingRecord>> = kept.asLiveValue()
}
