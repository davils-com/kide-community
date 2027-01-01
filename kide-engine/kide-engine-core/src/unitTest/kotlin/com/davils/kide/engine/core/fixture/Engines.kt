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

import com.davils.kaddon.core.Host
import com.davils.katalog.directories.StorageDirectories
import com.davils.katalog.directories.directories
import com.davils.kide.engine.core.app.EngineOptions
import com.davils.kide.engine.core.app.addon.engineAddons
import com.davils.kide.engine.core.domain.model.product.Product
import com.davils.kiro.application.addon.process.jvm
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.kontext.Kontext
import com.davils.kiro.application.testing.KeychainMock
import com.davils.kiro.application.testing.testApplication
import com.davils.knot.testing.RecordingShutdownRuntime
import com.davils.kontext.core.Container
import com.davils.kore.core.outcome.failureOrNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import java.io.File

internal fun placesIn(root: File): StorageDirectories = directories {
    application = Product.ID
    portableRoot = hostPathOf(root)
}

internal val Application.container: Container
    get() {
        val addons = host.addons
        return addons.find(Kontext).shouldNotBeNull()
    }

internal fun engineIn(
    scope: CoroutineScope,
    root: File,
    shared: File? = null,
    options: EngineOptions = EngineOptions(),
    keychain: KeychainMock = KeychainMock(),
): Application {
    val host = CompletableDeferred<Host>()
    val application = testApplication(scope) {
        kaddon {
            engineAddons(
                host = host,
                options = options,
                process = { jvm(RecordingShutdownRuntime()) },
                files = { portable(root = root, shared = shared) },
                secrets = { this.keychain = keychain },
                places = placesIn(root),
            )
        }
    }
    val _ = host.complete(application.host)
    return application
}

internal suspend fun running(
    root: File,
    shared: File? = null,
    options: EngineOptions = EngineOptions(),
    keychain: KeychainMock = KeychainMock(),
    block: suspend (Application) -> Unit,
) {
    scoped { scope ->
        val application = engineIn(
            scope = scope,
            root = root,
            shared = shared,
            options = options,
            keychain = keychain,
        )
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
