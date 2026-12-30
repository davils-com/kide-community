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
import com.davils.kide.sdk.core.page.language.LanguagePage
import com.davils.kide.sdk.core.page.language.LanguagePageState
import com.davils.kide.sdk.testing.page.TestPage
import kotlinx.coroutines.flow.StateFlow

internal class CalledLanguagePage(
    private val page: TestPage<LanguagePageState>,
    private val access: PageAccess,
) : LanguagePage {
    override val state: StateFlow<LanguagePageState> get() = page.state

    override fun speak(tag: String?) {
        page.call(access, "speak", tag)
    }
}
