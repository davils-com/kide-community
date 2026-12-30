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

package com.davils.kide.engine.core.fixture.plugin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import java.util.concurrent.atomic.AtomicBoolean

internal class Fuse(val name: String) {
    private val isLit: AtomicBoolean = AtomicBoolean()

    var count: Int by mutableIntStateOf(0)
        private set

    fun light() {
        isLit.set(true)
        count += 1
    }

    fun burn() {
        check(!isLit.getAndSet(false)) { "The secret of the user" }
    }
}
