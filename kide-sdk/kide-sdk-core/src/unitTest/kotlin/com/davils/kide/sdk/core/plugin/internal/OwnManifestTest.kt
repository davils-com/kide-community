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

import com.davils.kide.sdk.manifest.PluginManifests
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.string.shouldContain
import java.net.URLClassLoader

class OwnManifestTest : FunSpec({
    context("the manifest a plugin carries") {
        test("must be there and valid") {
            val root = tempdir()
            URLClassLoader(arrayOf(root.toURI().toURL()), null).use { loader ->
                val missing = shouldThrow<IllegalStateException> { manifestOf(loader) }
                missing.message shouldContain "has no ${PluginManifests.PATH}"
                val file = root.resolve(PluginManifests.PATH)
                val _ = file.parentFile.mkdirs()
                file.writeText("id: com.davils.probe")
                val invalid = shouldThrow<IllegalStateException> { manifestOf(loader) }
                invalid.message shouldContain "has no valid ${PluginManifests.PATH}"
            }
        }
    }
})
