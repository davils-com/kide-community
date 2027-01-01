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

package com.davils.kide.engine.core.fixture

import com.davils.kiro.ui.transfer.TransferRefusal
import com.davils.kiro.ui.transfer.content.TransferFile
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.size.DataSize
import com.davils.kore.core.size.bytes

internal class TextFile(override val name: String, text: String) : TransferFile {
    private val content: ByteArray = text.encodeToByteArray()

    override val size: DataSize get() = content.size.bytes

    override suspend fun readBytes(limit: DataSize): Outcome<ByteArray, TransferRefusal> {
        if (size > limit) return Outcome.Failure(TransferRefusal.TooLarge)
        return Outcome.Success(content)
    }
}
