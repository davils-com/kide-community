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

package com.davils.kide.sdk.core.page

import kotlinx.coroutines.flow.StateFlow

/**
 * A page of Kide as a plugin sees it: what the user sees there, and what the user can do there.
 *
 * Every plugin may read [state]. Each function of a page that changes something needs the capability `kide.pages` and
 * runs through the same checks as a click of the user, so it changes nothing where the user could not either. It
 * returns at once, and the result shows in [state].
 *
 * A page lives as long as Kide shows it. Afterwards [state] keeps its last value and the functions change nothing.
 *
 * Thread-safe.
 *
 * @param S what the page shows, immutable.
 * @since 1.0.0
 */
public interface Page<out S : Any> {
    /**
     * What the page shows now.
     *
     * @since 1.0.0
     */
    public val state: StateFlow<S>
}
