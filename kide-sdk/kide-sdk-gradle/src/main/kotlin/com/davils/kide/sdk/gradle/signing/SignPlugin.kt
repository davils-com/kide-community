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

import com.davils.kide.sdk.gradle.signing.internal.SigningKey
import jdk.security.jarsigner.JarSigner
import org.gradle.api.DefaultTask
import org.gradle.api.GradleException
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.work.DisableCachingByDefault
import java.util.zip.ZipFile

private const val SIGNER: String = "KIDE"

/**
 * Signs the archive of a plugin, so that Kide can tell who published it and that nobody changed it.
 *
 * Kide refuses a plugin once its certificate has expired, so an expired one is not used here either.
 *
 * @since 1.0.0
 */
@DisableCachingByDefault(because = "A signature belongs to the machine that holds the key")
public abstract class SignPlugin : DefaultTask() {
    /**
     * The archive to sign.
     *
     * @since 1.0.0
     */
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    public abstract val archive: RegularFileProperty

    /**
     * The key store.
     *
     * @since 1.0.0
     */
    @get:InputFile
    @get:Optional
    @get:PathSensitive(PathSensitivity.NONE)
    public abstract val keyStore: RegularFileProperty

    /**
     * The password of the key store.
     *
     * @since 1.0.0
     */
    @get:Internal
    public abstract val password: Property<String>

    /**
     * The name of the key.
     *
     * @since 1.0.0
     */
    @get:Input
    @get:Optional
    public abstract val alias: Property<String>

    /**
     * The password of the key.
     *
     * @since 1.0.0
     */
    @get:Internal
    public abstract val keyPassword: Property<String>

    /**
     * The signed archive, which Kide installs.
     *
     * @since 1.0.0
     */
    @get:OutputFile
    public abstract val signed: RegularFileProperty

    /**
     * Signs the archive.
     *
     * @throws GradleException if there is no usable key.
     * @since 1.0.0
     */
    @TaskAction
    public fun sign() {
        val store = keyStore.orNull ?: throw GradleException(
            "There is no key to sign the plugin with. Name the key store as KIDE_SIGNING_KEYSTORE and its password " +
                "as KIDE_SIGNING_PASSWORD, or set them in kidePlugin { signing { } }.",
        )
        val key = SigningKey.read(
            store = store.asFile,
            password = password.orNull.orEmpty(),
            alias = alias.orNull,
            keyPassword = keyPassword.orNull.orEmpty(),
        )
        val builder = JarSigner.Builder(key.key, key.path)
        val signer = builder.signerName(SIGNER).build()
        val source = archive.get()
        val target = signed.get()
        ZipFile(source.asFile).use { zip ->
            target.asFile.outputStream().use { stream -> signer.sign(zip, stream) }
        }
    }
}
