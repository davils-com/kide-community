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

import com.davils.kide.engine.core.app.addon.plugin.PluginOptions
import com.davils.kide.engine.core.data.repository.plugin.PluginRepository
import com.davils.kide.engine.core.domain.model.Setting
import com.davils.kide.engine.core.domain.model.plugin.InstalledPlugin
import com.davils.kide.engine.core.domain.model.plugin.PluginCandidate
import com.davils.kide.engine.core.domain.model.plugin.PluginStatus
import com.davils.kide.engine.core.domain.model.plugin.Refusal
import com.davils.kide.engine.core.domain.model.plugin.RefusalReason
import com.davils.kide.engine.core.domain.model.plugin.UnsignedPlugins
import com.davils.kide.engine.core.fixture.PluginArchives
import com.davils.kide.engine.core.fixture.await
import com.davils.kide.engine.core.fixture.configFile
import com.davils.kide.engine.core.fixture.enforcing
import com.davils.kide.engine.core.fixture.fileOrNull
import com.davils.kide.engine.core.fixture.installed
import com.davils.kide.engine.core.fixture.plugin.FailingPlugin
import com.davils.kide.engine.core.fixture.plugins
import com.davils.kide.engine.core.fixture.policyOf
import com.davils.kide.engine.core.fixture.running
import com.davils.kore.core.outcome.failureOrNull
import com.davils.kore.core.outcome.getOrNull
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.io.bytestring.ByteString
import kotlinx.io.bytestring.encodeToByteString
import java.io.File

private const val POLICY: String = "plugins.yaml"
private const val DATA: String = "note.txt"
private const val OTHER: String = "com.davils.other"

private suspend fun PluginRepository.trusting(archive: ByteString): Refusal? =
    install(archive = archive, isTrusting = true)

private suspend fun PluginRepository.offered(archive: ByteString): PluginCandidate {
    val inspected = inspect(archive)
    return inspected.getOrNull().shouldNotBeNull()
}

private suspend fun PluginRepository.refusalOf(archive: ByteString): RefusalReason? {
    val inspected = inspect(archive)
    val installed = install(archive = archive, isTrusting = false)
    inspected.failureOrNull()?.reason shouldBe installed?.reason
    return installed?.reason
}

private fun PluginRepository.only(): InstalledPlugin = installed.single()

private fun File.archives(): Int = walkTopDown().count { file -> file.extension == "jar" }

class PluginServiceTest : FunSpec({
    context("a signed plugin") {
        test("is offered with its publisher, runs once the user trusts them and is back after a restart") {
            val root = tempdir()
            val archives = PluginArchives.create()
            running(root) { application ->
                val plugins = application.plugins
                val offer = plugins.offered(archives.signed())
                offer.name shouldBe "Note"
                offer.isTrusted shouldBe false
                offer.publisher.shouldNotBeNull().name shouldBe "kaddon test signer trusted"
                offer.icon.shouldNotBeNull()
                offer.capabilities shouldBe listOf("kide.files")
                val refusal = plugins.install(archive = archives.signed(), isTrusting = false)
                refusal?.reason shouldBe RefusalReason.Untrusted
                plugins.installed shouldBe emptyList()
                plugins.trusting(archives.signed()) shouldBe null
                plugins.only().status shouldBe PluginStatus.Running
            }
            root.fileOrNull(DATA).shouldNotBeNull()
            running(root) { application ->
                val plugins = application.plugins
                val started = plugins.await { found -> found.any { plugin -> plugin.status == PluginStatus.Running } }
                started.single().id shouldBe PluginArchives.NOTE
            }
        }

        test("stays off once it is switched off, and runs again once it is switched on") {
            val root = tempdir()
            val archives = PluginArchives.create()
            running(root) { application ->
                val plugins = application.plugins
                plugins.trusting(archives.signed()) shouldBe null
                plugins.enable(id = PluginArchives.NOTE, isEnabled = false) shouldBe null
                plugins.only().status shouldBe PluginStatus.Disabled
            }
            running(root) { application ->
                val plugins = application.plugins
                plugins.await { found -> found.isNotEmpty() }.single().status shouldBe PluginStatus.Disabled
                plugins.enable(id = PluginArchives.NOTE, isEnabled = true) shouldBe null
                plugins.only().status shouldBe PluginStatus.Running
            }
        }

        test("keeps its files apart from those of every other plugin") {
            val root = tempdir()
            val archives = PluginArchives.create()
            running(root) { application ->
                val plugins = application.plugins
                plugins.trusting(archives.signed()) shouldBe null
                plugins.trusting(archives.signed(archives.unsigned(id = OTHER))) shouldBe null
                val notes = root.walkTopDown().filter { file -> file.name == DATA }
                notes.map { file -> file.readText() }.toSet() shouldBe setOf(PluginArchives.NOTE, OTHER)
            }
        }
    }

    context("an update") {
        test("replaces the version that runs and its archive") {
            val root = tempdir()
            val archives = PluginArchives.create()
            running(root) { application ->
                val plugins = application.plugins
                plugins.trusting(archives.signed()) shouldBe null
                val update = archives.signed(archives.unsigned(version = "1.1.0"))
                val offer = plugins.offered(update)
                offer.installedVersion shouldBe "1.0.0"
                offer.isTrusted shouldBe true
                offer.isOtherPublisher shouldBe false
                plugins.trusting(update) shouldBe null
                plugins.only().version shouldBe "1.1.0"
                root.archives() shouldBe 1
            }
        }

        test("falls back to the version before when it does not start") {
            val root = tempdir()
            val archives = PluginArchives.create()
            running(root) { application ->
                val plugins = application.plugins
                plugins.trusting(archives.signed()) shouldBe null
                val broken = archives.signed(archives.unsigned(version = "2.0.0", entry = FailingPlugin::class))
                plugins.trusting(broken)?.reason shouldBe RefusalReason.Failed
                plugins.only().version shouldBe "1.0.0"
                plugins.only().status shouldBe PluginStatus.Running
                root.archives() shouldBe 1
            }
        }

        test("names another publisher than the one of the version before") {
            val archives = PluginArchives.create()
            running(tempdir()) { application ->
                val plugins = application.plugins
                plugins.trusting(archives.signed()) shouldBe null
                val offer = plugins.offered(archives.foreign())
                offer.isOtherPublisher shouldBe true
                offer.isTrusted shouldBe false
            }
        }
    }

    context("an uninstalled plugin") {
        test("leaves its data where the user keeps it, but no trust in its publisher") {
            val root = tempdir()
            val archives = PluginArchives.create()
            running(root) { application ->
                val plugins = application.plugins
                plugins.trusting(archives.signed()) shouldBe null
                plugins.uninstall(id = PluginArchives.NOTE, isErasing = false) shouldBe null
                plugins.installed shouldBe emptyList()
                root.archives() shouldBe 0
                root.fileOrNull(DATA).shouldNotBeNull()
                plugins.refusalOf(archives.expired()) shouldBe RefusalReason.Expired
                val offer = plugins.offered(archives.signed())
                offer.isTrusted shouldBe false
            }
        }

        test("leaves nothing where the user removes everything") {
            val root = tempdir()
            val archives = PluginArchives.create()
            running(root) { application ->
                val plugins = application.plugins
                plugins.trusting(archives.signed()) shouldBe null
                root.configFile("com-davils-note.yaml").writeText("text: second\n")
                plugins.uninstall(id = PluginArchives.NOTE, isErasing = true) shouldBe null
                root.fileOrNull(DATA) shouldBe null
                root.fileOrNull("com-davils-note.yaml") shouldBe null
            }
        }
    }

    context("an archive") {
        test("is refused without a signature, once it was changed and when it is no plugin") {
            val archives = PluginArchives.create()
            running(tempdir()) { application ->
                val plugins = application.plugins
                plugins.refusalOf(archives.unsigned()) shouldBe RefusalReason.Unsigned
                plugins.refusalOf(archives.altered()) shouldBe RefusalReason.Altered
                plugins.refusalOf("no archive".encodeToByteString()) shouldBe RefusalReason.NoPlugin
                plugins.installed shouldBe emptyList()
            }
        }

        test("is refused for another version of the SDK, without the plugin it needs and when it does not start") {
            val root = tempdir()
            val archives = PluginArchives.create()
            running(root) { application ->
                val plugins = application.plugins
                val later = archives.unsigned(lines = listOf("sdk: ^9.0"))
                plugins.trusting(archives.signed(later))?.reason shouldBe RefusalReason.Incompatible
                val needs = "dependencies: [{ id: com.davils.git, range: ^1.0 }]"
                val needy = archives.unsigned(lines = listOf("sdk: ^1.0", needs))
                val missing = plugins.trusting(archives.signed(needy)).shouldNotBeNull()
                missing shouldBe Refusal(RefusalReason.MissingPlugin, plugins = listOf("com.davils.git"))
                val failing = archives.unsigned(entry = FailingPlugin::class)
                plugins.trusting(archives.signed(failing))?.reason shouldBe RefusalReason.Failed
                plugins.installed shouldBe emptyList()
                root.archives() shouldBe 0
                plugins.offered(archives.signed()).isTrusted shouldBe false
            }
        }

        test("is refused when its settings would share a file with those of another plugin") {
            val archives = PluginArchives.create()
            running(tempdir()) { application ->
                val plugins = application.plugins
                plugins.trusting(archives.signed(archives.unsigned(id = "com.davils.my-note"))) shouldBe null
                val rival = archives.signed(archives.unsigned(id = "com.davils.my.note"))
                plugins.trusting(rival)?.reason shouldBe RefusalReason.Conflict
            }
        }

        test("does not run once somebody changed it on the disk") {
            val root = tempdir()
            val archives = PluginArchives.create()
            running(root) { application -> application.plugins.trusting(archives.signed()) shouldBe null }
            val stored = root.walkTopDown().single { file -> file.extension == "jar" }
            stored.writeBytes(archives.signed(archives.unsigned(version = "6.6.6")).toByteArray())
            running(root) { application ->
                val found = application.plugins.await { plugins -> plugins.isNotEmpty() }
                found.single().refusal?.reason shouldBe RefusalReason.Altered
                found.single().status shouldBe PluginStatus.Failed
            }
        }
    }

    context("the policy of the administrator") {
        test("trusts a publisher without asking and leaves the user no choice") {
            val archives = PluginArchives.create()
            val policy = policyOf(archives.authority, lines = listOf("userTrust: false"))
            running(root = tempdir(), shared = tempdir().enforcing(name = POLICY, text = policy)) { application ->
                val plugins = application.plugins
                plugins.offered(archives.signed()).isTrusted shouldBe true
                plugins.install(archive = archives.signed(), isTrusting = false) shouldBe null
                plugins.refusalOf(archives.expired()) shouldBe RefusalReason.Expired
                plugins.refusalOf(archives.foreign()) shouldBe RefusalReason.Untrusted
                plugins.trusting(archives.foreign())?.reason shouldBe RefusalReason.Untrusted
            }
        }

        test("blocks a plugin and forbids unsigned ones in spite of the switch") {
            val archives = PluginArchives.create()
            val lines = listOf("blockedPlugins: [${PluginArchives.NOTE}]", "unsigned: false")
            val shared = tempdir().enforcing(name = POLICY, text = policyOf(archives.authority, lines))
            val options = PluginOptions(isUnsignedAllowed = true)
            running(root = tempdir(), shared = shared, options = options) { application ->
                val plugins = application.plugins
                plugins.overview.current().unsigned shouldBe UnsignedPlugins(choice = Setting(false, isEnforced = true))
                plugins.refusalOf(archives.signed()) shouldBe RefusalReason.Blocked
                plugins.refusalOf(archives.unsigned(id = OTHER)) shouldBe RefusalReason.Unsigned
                plugins.allowUnsigned(true) shouldBe null
                plugins.refusalOf(archives.unsigned(id = OTHER)) shouldBe RefusalReason.Unsigned
            }
        }

        test("is not taken from the file of the user") {
            val root = tempdir()
            val archives = PluginArchives.create()
            running(root) { application -> application.plugins.trusting(archives.signed()) shouldBe null }
            root.configFile(POLICY).appendText(policyOf(archives.authority))
            running(root) { application ->
                val plugins = application.plugins
                val _ = plugins.await { found -> found.isNotEmpty() }
                plugins.uninstall(id = PluginArchives.NOTE, isErasing = true) shouldBe null
                plugins.offered(archives.signed()).isTrusted shouldBe false
            }
        }
    }

    context("an unsigned plugin") {
        test("runs once the user allows it, also after a restart, and stops when that ends") {
            val root = tempdir()
            val archives = PluginArchives.create()
            running(root) { application ->
                val plugins = application.plugins
                plugins.refusalOf(archives.unsigned()) shouldBe RefusalReason.Unsigned
                plugins.allowUnsigned(true) shouldBe null
                val overview = plugins.overview.current()
                overview.unsigned.choice shouldBe Setting(true)
                plugins.install(archive = archives.unsigned(), isTrusting = false) shouldBe null
                plugins.only().status shouldBe PluginStatus.Running
            }
            running(root) { application ->
                val plugins = application.plugins
                val _ = plugins.await { found -> found.any { plugin -> plugin.status == PluginStatus.Running } }
                plugins.allowUnsigned(false) shouldBe null
                plugins.only().status shouldBe PluginStatus.Failed
                plugins.only().refusal shouldBe Refusal(RefusalReason.Unsigned)
                plugins.enable(id = PluginArchives.NOTE, isEnabled = true)?.reason shouldBe RefusalReason.Unsigned
                plugins.allowUnsigned(true) shouldBe null
                plugins.only().status shouldBe PluginStatus.Running
            }
        }

        test("stops those that need it as well, and brings them back") {
            val archives = PluginArchives.create()
            running(tempdir()) { application ->
                val plugins = application.plugins
                plugins.allowUnsigned(true) shouldBe null
                plugins.install(archive = archives.unsigned(), isTrusting = false) shouldBe null
                val needs = "dependencies: [{ id: ${PluginArchives.NOTE}, range: ^1.0 }]"
                val needy = archives.unsigned(id = OTHER, lines = listOf("sdk: ^1.0", needs))
                plugins.trusting(archives.signed(needy)) shouldBe null
                val needed = Refusal(RefusalReason.StillNeeded, plugins = listOf(OTHER))
                plugins.enable(id = PluginArchives.NOTE, isEnabled = false) shouldBe needed
                plugins.allowUnsigned(false) shouldBe null
                val refusals = plugins.installed.associate { plugin -> plugin.id to plugin.refusal }
                refusals shouldBe mapOf(
                    PluginArchives.NOTE to Refusal(RefusalReason.Unsigned),
                    OTHER to Refusal(RefusalReason.MissingPlugin, plugins = listOf(PluginArchives.NOTE)),
                )
                plugins.allowUnsigned(true) shouldBe null
                val states = plugins.installed.map { plugin -> plugin.status }
                states.toSet() shouldBe setOf(PluginStatus.Running)
            }
        }

        test("leaves the signed ones alone") {
            val archives = PluginArchives.create()
            running(tempdir()) { application ->
                val plugins = application.plugins
                plugins.trusting(archives.signed()) shouldBe null
                listOf(true, false).forEach { isAllowed -> plugins.allowUnsigned(isAllowed) shouldBe null }
                plugins.only().status shouldBe PluginStatus.Running
            }
        }
    }

    context("the start of Kide") {
        test("takes unsigned plugins with its switch only") {
            val archives = PluginArchives.create()
            running(tempdir(), options = PluginOptions(isUnsignedAllowed = true)) { application ->
                val plugins = application.plugins
                plugins.install(archive = archives.unsigned(), isTrusting = false) shouldBe null
                plugins.only().publisher shouldBe null
            }
        }

        test("runs no plugin in safe mode") {
            val root = tempdir()
            val archives = PluginArchives.create()
            running(root) { application -> application.plugins.trusting(archives.signed()) shouldBe null }
            running(root, options = PluginOptions(isSafeMode = true)) { application ->
                val plugins = application.plugins
                plugins.overview.current().isSafeMode shouldBe true
                plugins.await { found -> found.isNotEmpty() }.single().status shouldBe PluginStatus.Waiting
            }
        }
    }
})
