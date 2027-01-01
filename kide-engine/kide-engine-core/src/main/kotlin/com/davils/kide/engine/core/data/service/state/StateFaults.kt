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

package com.davils.kide.engine.core.data.service.state

import com.davils.kide.engine.core.data.dto.file.FileFaultRecord
import com.davils.kore.kheck.Logger
import com.davils.kore.kheck.warn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

internal class StateFaults(private val logger: Logger) {
    private val found: MutableStateFlow<Set<FileFaultRecord>> = MutableStateFlow(emptySet())

    val all: StateFlow<Set<FileFaultRecord>> = found.asStateFlow()

    fun tell(record: FileFaultRecord) {
        found.update { known -> known + record }
        logger.warn {
            field(name = "file", value = record.file)
            field(name = "fault", value = record.fault.name)
            "A file of Kide cannot be used as it is"
        }
    }
}
