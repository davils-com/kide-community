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

package com.davils.kide.engine.core.data.service.plugin

import com.davils.kide.engine.core.domain.model.plugin.PluginStatus
import com.davils.kide.engine.core.fixture.PluginArchives
import com.davils.kide.engine.core.fixture.await
import com.davils.kide.engine.core.fixture.container
import com.davils.kide.engine.core.fixture.installed
import com.davils.kide.engine.core.fixture.plugin.KeeperPlugin
import com.davils.kide.engine.core.fixture.plugins
import com.davils.kide.engine.core.fixture.running
import com.davils.kide.sdk.core.secret.SecretFailure
import com.davils.kide.sdk.core.secret.Secrets
import com.davils.kiro.application.addon.secret.keychain.KeychainFailure
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.testing.KeychainMock
import com.davils.kore.core.outcome.Outcome
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.collections.shouldNotBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import kotlinx.io.bytestring.ByteString
import java.io.File

private const val OTHER: String = "com.davils.other"
private const val TOKEN: String = "token.txt"

private val Application.secrets: Secrets get() = container.get()

private suspend fun Application.tokenOf(id: String): String? {
    val read = secrets.read("plugins/$id/token") { secret -> secret.concatToString() }
    return read.getOrNull()
}

private suspend fun PluginArchives.keeper(id: String = PluginArchives.NOTE): ByteString =
    signed(unsigned(id = id, entry = KeeperPlugin::class, capabilities = "kide.files, kide.secrets"))

private fun File.tokens(): Set<String> {
    val files = walkTopDown().filter { file -> file.name == TOKEN }
    return files.map { file -> file.readText() }.toSet()
}

private fun File.holds(text: String): Boolean {
    val files = walkTopDown().filter { file -> file.isFile }
    return files.any { file -> text in file.readText(Charsets.ISO_8859_1) }
}

class PluginSecretsTest : FunSpec({
    context("the secrets of plugins") {
        test("outlive a restart, encrypted and apart from each other") {
            val root = tempdir()
            val keychain = KeychainMock()
            val archives = PluginArchives.create()
            running(root, keychain = keychain) { application ->
                val plugins = application.plugins
                plugins.install(archive = archives.keeper(), isTrusting = true) shouldBe null
                plugins.install(archive = archives.keeper(OTHER), isTrusting = true) shouldBe null
                root.tokens() shouldBe setOf("nothing")
            }
            root.holds("token of ") shouldBe false
            running(root, keychain = keychain) { application ->
                val plugins = application.plugins
                val _ = plugins.await { found ->
                    found.size == 2 && found.all { plugin -> plugin.status == PluginStatus.Running }
                }
                root.tokens() shouldBe setOf("token of ${PluginArchives.NOTE}", "token of $OTHER")
            }
        }

        test("go with the plugin when the user removes everything, and only then") {
            val archives = PluginArchives.create()
            running(tempdir()) { application ->
                val plugins = application.plugins
                listOf(PluginArchives.NOTE, OTHER).forEach { id ->
                    plugins.install(archive = archives.keeper(id), isTrusting = true) shouldBe null
                }
                plugins.uninstall(id = PluginArchives.NOTE, isErasing = true) shouldBe null
                application.tokenOf(PluginArchives.NOTE) shouldBe null
                plugins.uninstall(id = OTHER, isErasing = false) shouldBe null
                application.tokenOf(OTHER) shouldBe "token of $OTHER"
            }
        }

        test("keep the plugin installed while they cannot be deleted") {
            val root = tempdir()
            val keychain = KeychainMock()
            val archives = PluginArchives.create()
            running(root, keychain = keychain) { application ->
                application.plugins.install(archive = archives.keeper(), isTrusting = true) shouldBe null
            }
            keychain.fail(KeychainFailure.Locked)
            running(root, keychain = keychain) { application ->
                val plugins = application.plugins
                val _ = plugins.await { found -> found.any { plugin -> plugin.status == PluginStatus.Running } }
                plugins.uninstall(id = PluginArchives.NOTE, isErasing = true) shouldNotBe null
                plugins.installed.single().status shouldBe PluginStatus.Running
            }
        }
    }

    context("the keychain") {
        test("is not touched before a plugin keeps something") {
            val keychain = KeychainMock()
            val archives = PluginArchives.create()
            running(tempdir(), keychain = keychain) { application ->
                val plugins = application.plugins
                plugins.install(archive = archives.signed(), isTrusting = true) shouldBe null
                plugins.uninstall(id = PluginArchives.NOTE, isErasing = true) shouldBe null
                keychain.entries shouldBe emptySet()
                application.secrets.write(name = "a", secret = charArrayOf('b')) shouldBe Outcome.Success(Unit)
                keychain.entries.shouldNotBeEmpty()
            }
        }

        test("is needed, and its absence and its lock are told") {
            val told = mapOf(
                KeychainFailure.Absent to SecretFailure.NoKeychain,
                KeychainFailure.Locked to SecretFailure.Locked,
                KeychainFailure.Denied to SecretFailure.Denied,
            )
            told.forEach { (failure, answer) ->
                running(tempdir(), keychain = KeychainMock(failure)) { application ->
                    val written = application.secrets.write(name = "a", secret = charArrayOf('b'))
                    written shouldBe Outcome.Failure(answer)
                }
            }
        }
    }
})
