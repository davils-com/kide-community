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

package com.davils.kide.engine.core.fixture

import com.davils.katalog.directories.StorageDirectories
import com.davils.katalog.directories.directories
import com.davils.kide.engine.core.app.plugin.enginePlugins
import com.davils.kide.engine.core.domain.model.Product
import com.davils.kiro.application.addon.process.jvm
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.testing.testApplication
import com.davils.knot.testing.RecordingShutdownRuntime
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.matchers.shouldBe
import java.io.File

internal fun placesIn(root: File): StorageDirectories = directories {
    application = Product.ID
    portableRoot = hostPathOf(root)
}

internal suspend fun running(root: File, shared: File? = null, block: suspend (Application) -> Unit) {
    scoped { scope ->
        val application = testApplication(scope) {
            kaddon {
                enginePlugins(
                    process = { jvm(RecordingShutdownRuntime()) },
                    files = { portable(root = root, shared = shared) },
                    places = placesIn(root),
                )
            }
        }
        application.start().failureOrNull() shouldBe null
        block(application)
        application.stop().isClean shouldBe true
    }
}

internal fun File.fileOrNull(name: String): File? = walkTopDown().find { file -> file.isFile && file.name == name }

internal fun File.configFile(name: String): File {
    val config = walkTopDown().first { file -> file.isDirectory && file.name == "config" }
    return config.resolve(name)
}

internal fun File.enforcing(name: String, text: String): File {
    val policy = resolve("policy")
    policy.mkdir() shouldBe true
    policy.resolve(name).writeText(text)
    return this
}
