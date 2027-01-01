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
import com.davils.kide.sdk.core.page.theme.ThemesPage
import com.davils.kide.sdk.core.page.theme.ThemesPageState
import com.davils.kide.sdk.testing.page.TestPage
import com.davils.kiro.ui.core.scheme.ColorScheme
import kotlinx.coroutines.flow.StateFlow

internal class CalledThemesPage(private val page: TestPage<ThemesPageState>, private val access: PageAccess) :
    ThemesPage {
    override val state: StateFlow<ThemesPageState> get() = page.state

    override fun choose(id: String) {
        page.call(access, "choose", id)
    }

    override fun create(scheme: ColorScheme) {
        page.call(access, "create", scheme)
    }

    override fun change(id: String, scheme: ColorScheme) {
        page.call(access, "change", id, scheme)
    }

    override fun remove(id: String) {
        page.call(access, "remove", id)
    }
}
