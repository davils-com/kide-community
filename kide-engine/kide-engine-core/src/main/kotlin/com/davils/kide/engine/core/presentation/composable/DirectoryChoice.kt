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

package com.davils.kide.engine.core.presentation.composable

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import com.davils.kiro.ui.transfer.content.path
import com.davils.kiro.ui.transfer.picker.DirectoryRequest
import com.davils.kiro.ui.transfer.picker.FilePickerFailure
import com.davils.kiro.ui.transfer.picker.LocalFilePicker
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex

@Composable
internal fun rememberDirectoryChoice(
    title: String,
    start: String,
    onChoose: (String) -> Unit,
    onUnavailable: () -> Unit,
): () -> Unit {
    val picker = LocalFilePicker.current
    val scope = rememberCoroutineScope()
    val chosen by rememberUpdatedState(onChoose)
    val unavailable by rememberUpdatedState(onUnavailable)
    val turn = remember { Mutex() }
    return {
        if (turn.tryLock()) {
            val choice = scope.launch {
                val picked = picker.pickDirectory(DirectoryRequest(title = title, start = start))
                picked.getOrNull()?.path?.let { path -> chosen("$path") }
                if (picked.failureOrNull() == FilePickerFailure.Unavailable) unavailable()
            }
            val _ = choice.invokeOnCompletion { _ -> turn.unlock() }
        }
    }
}
