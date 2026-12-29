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

import org.gradle.api.Project
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.provider.Property
import org.gradle.api.provider.Provider

/**
 * The key a plugin is signed with, which never belongs into the repository.
 *
 * Every value comes from the environment or from the properties of Gradle unless the build sets it: `keyStore` from
 * `KIDE_SIGNING_KEYSTORE` or `kide.signing.keystore`, `password` from `KIDE_SIGNING_PASSWORD` or
 * `kide.signing.password`, `alias` from `KIDE_SIGNING_ALIAS` or `kide.signing.alias`, and `keyPassword` from
 * `KIDE_SIGNING_KEY_PASSWORD` or `kide.signing.keyPassword`.
 *
 * @since 1.0.0
 */
public abstract class SigningSpec {
    /**
     * The key store, PKCS 12 or JKS.
     *
     * @since 1.0.0
     */
    public abstract val keyStore: RegularFileProperty

    /**
     * The password of the key store.
     *
     * @since 1.0.0
     */
    public abstract val password: Property<String>

    /**
     * The name of the key; may be left out if the key store has one key.
     *
     * @since 1.0.0
     */
    public abstract val alias: Property<String>

    /**
     * The password of the key; the one of the key store by default.
     *
     * @since 1.0.0
     */
    public abstract val keyPassword: Property<String>

    internal fun conventions(project: Project) {
        val place = project.secretOf(variable = "KEYSTORE", property = "keystore")
        keyStore.convention(project.layout.file(place.map(project::file)))
        password.convention(project.secretOf(variable = "PASSWORD", property = "password"))
        alias.convention(project.secretOf(variable = "ALIAS", property = "alias"))
        val own = project.secretOf(variable = "KEY_PASSWORD", property = "keyPassword")
        keyPassword.convention(own.orElse(password))
    }

    private fun Project.secretOf(variable: String, property: String): Provider<String> {
        val environment = providers.environmentVariable("KIDE_SIGNING_$variable")
        return environment.orElse(providers.gradleProperty("kide.signing.$property"))
    }
}
