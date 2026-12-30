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

import com.davils.kide.engine.core.fixture.PluginArchives
import com.davils.kide.engine.core.fixture.plugins
import com.davils.kide.engine.core.fixture.project.contributions
import com.davils.kide.engine.core.fixture.running
import com.davils.kide.sdk.core.page.PageAccess
import io.kotest.matchers.shouldBe
import java.io.File

internal suspend fun granted(root: File, block: suspend (access: PageAccess) -> Unit) {
    val archives = PluginArchives.create()
    val archive = archives.unsigned(entry = AddingPlugin::class, capabilities = "kide.pages")
    running(root) { application ->
        application.plugins.install(archive = archives.signed(archive), isTrusting = true) shouldBe null
        val added = application.contributions.current().first()
        block(added.injection.access)
    }
}
