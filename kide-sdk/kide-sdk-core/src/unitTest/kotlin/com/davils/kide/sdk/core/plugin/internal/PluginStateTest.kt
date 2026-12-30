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

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.Snapshot
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private const val TEXT: String = "Nori"

class PluginStateTest : FunSpec({
    context("a plugin that loads while a window is drawn") {
        test("shows nothing in the frame that began before, and what it holds in the next one") {
            val before = Snapshot.takeSnapshot()
            val state = PluginState<MutableState<String>>()
            val _ = state.open { mutableStateOf(TEXT) }
            before.enter { state.visible?.value } shouldBe null
            before.dispose()
            val next = Snapshot.takeSnapshot()
            next.enter { state.visible?.value } shouldBe TEXT
            next.dispose()
        }

        test("shows nothing any more once it is closed") {
            val state = PluginState<String>()
            val _ = state.open { TEXT }
            val stopped = mutableListOf<String>()
            state.close { found -> stopped += found }
            state.visible shouldBe null
            stopped shouldBe listOf(TEXT)
        }
    }
})
