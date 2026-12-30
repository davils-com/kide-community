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

package com.davils.kide.sdk.testing.page

import com.davils.kide.sdk.core.page.PageAccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * A page of Kide in a test. It shows what the test says and remembers what the plugin does; nothing else happens, so
 * [state] changes with [show] only.
 *
 * Thread-safe.
 *
 * @param S what the page shows.
 * @since 1.0.0
 */
public class TestPage<S : Any> internal constructor(initial: S) {
    private val states: MutableStateFlow<S> = MutableStateFlow(initial)
    private val made: MutableStateFlow<List<PageCall>> = MutableStateFlow(emptyList())

    /**
     * What the page shows now.
     *
     * @since 1.0.0
     */
    public val state: StateFlow<S> = states.asStateFlow()

    /**
     * What the plugin did so far, in order. What it did without the capability `kide.pages` is missing, because it
     * failed.
     *
     * @since 1.0.0
     */
    public val calls: List<PageCall> get() = made.value

    /**
     * Lets the page show something else.
     *
     * @param state what the plugin reads from now on.
     * @since 1.0.0
     */
    public fun show(state: S) {
        states.value = state
    }

    internal fun call(access: PageAccess, action: String, vararg values: Any?) {
        access.change { made.update { calls -> calls + PageCall(action, *values) } }
    }
}
