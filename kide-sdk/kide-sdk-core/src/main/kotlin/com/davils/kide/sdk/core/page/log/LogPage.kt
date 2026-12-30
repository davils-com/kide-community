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

package com.davils.kide.sdk.core.page.log

import com.davils.kide.sdk.core.page.Page
import com.davils.kore.kheck.LogLevel

/**
 * The page with the log in the settings.
 *
 * What a plugin changes here waits like a change of the user until the user applies it, and a value the administrator
 * decided stays as it is.
 *
 * @since 1.0.0
 */
public interface LogPage : Page<LogPageState> {
    /**
     * Chooses which entries Kide writes.
     *
     * @param level the least important entries.
     * @throws IllegalStateException if the manifest does not name the capability `kide.pages`.
     * @since 1.0.0
     */
    public fun record(level: LogLevel)

    /**
     * Limits how long a file of the log is kept.
     *
     * @param days the days, at least one; what the page refuses from the user changes nothing.
     * @throws IllegalStateException if the manifest does not name the capability `kide.pages`.
     * @since 1.0.0
     */
    public fun keepFor(days: Int)

    /**
     * Limits how large the files of the log become together.
     *
     * @param mebibytes the size, at least one; what the page refuses from the user changes nothing.
     * @throws IllegalStateException if the manifest does not name the capability `kide.pages`.
     * @since 1.0.0
     */
    public fun keepAtMost(mebibytes: Int)
}
