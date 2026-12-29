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

package com.davils.kide.sdk.gradle.signing

import com.davils.kaddon.archive.Archive
import com.davils.kaddon.archive.ArchiveSource
import com.davils.kaddon.archive.archiveReader
import com.davils.kaddon.archive.verification.SignedArchiveVerifier
import com.davils.kide.sdk.gradle.PluginExtension
import com.davils.kide.sdk.gradle.fixture.PASSWORD
import com.davils.kide.sdk.gradle.fixture.PLUGIN
import com.davils.kide.sdk.gradle.fixture.jar
import com.davils.kide.sdk.gradle.fixture.key
import com.davils.kide.sdk.gradle.fixture.projectIn
import com.davils.kide.sdk.gradle.fixture.task
import com.davils.kide.sdk.manifest.PluginManifests
import com.davils.kide.sdk.manifest.YamlManifestCodec
import com.davils.kore.core.outcome.getOrNull
import com.davils.krypt.primitive.Crypto
import com.davils.krypt.x509.Certificate
import com.davils.krypt.x509.Certificates
import com.davils.krypt.x509.path.TrustAnchor
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import kotlinx.io.bytestring.ByteString
import org.gradle.api.GradleException
import java.io.File
import java.security.KeyStore

private fun File.signed(store: File?, configure: SigningSpec.() -> Unit = {}): File {
    val project = projectIn(this)
    val extension = project.extensions.getByType(PluginExtension::class.java)
    extension.signing { spec ->
        store?.let { found -> spec.keyStore.set(found) }
        spec.password.set(PASSWORD)
        spec.configure()
    }
    val task = project.task("signPlugin", SignPlugin::class)
    task.archive.set(jar(name = "unsigned.jar", entries = PLUGIN))
    val target = resolve("signed.jar")
    task.signed.set(target)
    task.sign()
    return target
}

private fun certificateIn(store: File): Certificate {
    val opened = KeyStore.getInstance(store, PASSWORD.toCharArray())
    val certificate = opened.getCertificate("acme")
    val certificates = Certificates(Crypto())
    val decoded = certificates.decode(ByteString(certificate.encoded))
    return decoded.getOrNull().shouldNotBeNull()
}

private suspend fun archiveIn(file: File): Archive {
    val reader = archiveReader {
        manifest = PluginManifests.PATH
        codec = YamlManifestCodec()
    }
    val read = reader.read(ArchiveSource.of(ByteString(file.readBytes())))
    return read.getOrNull().shouldNotBeNull()
}

class SignPluginTest : FunSpec({
    context("a signed archive") {
        test("proves its publisher to Kide") {
            val root = tempdir()
            val store = root.key()
            val anchor = TrustAnchor.of(certificateIn(store))
            val verifier = SignedArchiveVerifier(anchors = { listOf(anchor) }, revocation = null)
            val verification = verifier.verify(archiveIn(root.signed(store))).getOrNull()
            verification.shouldNotBeNull().signers.size shouldBe 1
        }
    }

    context("a key") {
        test("is asked for where there is none") {
            val failure = shouldThrow<GradleException> { tempdir().signed(store = null) }
            failure.message shouldContain "KIDE_SIGNING_KEYSTORE"
        }

        test("is refused with a wrong password, an unknown name or an expired certificate") {
            val root = tempdir()
            val store = root.key()
            val locked = shouldThrow<GradleException> { root.signed(store) { password.set("wrong") } }
            locked.message shouldContain "cannot be opened with this password"
            val unknown = shouldThrow<GradleException> { root.signed(store) { alias.set("other") } }
            unknown.message shouldBe "The key store has no key other"
            val old = tempdir()
            val expired = old.key(options = listOf("-validity", "1", "-startdate", "-10d"))
            val outdated = shouldThrow<GradleException> { old.signed(expired) }
            outdated.message shouldContain "The certificate of acme is valid from"
        }

        test("is named where the key store has several") {
            val root = tempdir()
            val _ = root.key()
            val store = root.key(alias = "second")
            val failure = shouldThrow<GradleException> { root.signed(store) }
            failure.message shouldBe "Name the key to sign with as alias, one of [acme, second]"
            root.signed(store) { alias.set("second") }.isFile shouldBe true
        }
    }
})
