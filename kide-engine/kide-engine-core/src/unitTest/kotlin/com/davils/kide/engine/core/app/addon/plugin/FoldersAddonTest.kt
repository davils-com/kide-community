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

package com.davils.kide.engine.core.app.addon.plugin

import com.davils.kaddon.core.addon.AddonId
import com.davils.katalog.core.path.Path
import com.davils.kide.engine.core.fixture.configFile
import com.davils.kide.engine.core.fixture.running
import com.davils.kide.sdk.core.plugin.DataFolders
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import java.io.File

class FoldersAddonTest : FunSpec({
    context("the folder of a path") {
        test("is the one on the disk, and none for a path of something else") {
            val root = tempdir()
            running(root) { application ->
                val found = application.host.addons.find(AddonId(DataFolders.ADDON), DataFolders::class)
                val folders = found.shouldNotBeNull()
                val folder = folders.folderOf(Path.parse("config://themes")).shouldNotBeNull()
                File(folder).canonicalFile shouldBe root.configFile("themes").canonicalFile
                folders.folderOf(Path.parse("elsewhere://themes")) shouldBe null
            }
        }
    }
})
