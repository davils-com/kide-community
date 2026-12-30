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

package com.davils.kide.sdk.testing.internal.page

import com.davils.kide.sdk.core.page.PageAccess
import com.davils.kide.sdk.core.page.log.LogPage
import com.davils.kide.sdk.core.page.log.LogPageState
import com.davils.kide.sdk.testing.page.TestPage
import com.davils.kore.kheck.LogLevel
import kotlinx.coroutines.flow.StateFlow

internal class CalledLogPage(
    private val page: TestPage<LogPageState>,
    private val access: PageAccess,
) : LogPage {
    override val state: StateFlow<LogPageState> get() = page.state

    override fun record(level: LogLevel) {
        page.call(access, "record", level)
    }

    override fun keepFor(days: Int) {
        page.call(access, "keepFor", days)
    }

    override fun keepAtMost(mebibytes: Int) {
        page.call(access, "keepAtMost", mebibytes)
    }
}
