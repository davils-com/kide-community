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

package com.davils.kide.sdk.gradle

import com.davils.kide.sdk.gradle.signing.SigningSpec
import org.gradle.api.Action
import org.gradle.api.Project
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Nested

/**
 * What a build says about its plugin as `kidePlugin { }`. Everything has a default.
 *
 * ```
 * kidePlugin {
 *     signing { keyStore = file("/secure/place/acme.p12") }
 * }
 * ```
 *
 * @since 1.0.0
 */
public abstract class PluginExtension {
    /**
     * The name of the archive without `.jar`; the name of the project and its version by default.
     *
     * @since 1.0.0
     */
    public abstract val fileName: Property<String>

    /**
     * The key the archive is signed with.
     *
     * @since 1.0.0
     */
    @get:Nested
    public abstract val signing: SigningSpec

    /**
     * Describes the key the archive is signed with.
     *
     * @param action describes the key.
     * @since 1.0.0
     */
    public fun signing(action: Action<SigningSpec>) {
        action.execute(signing)
    }

    internal fun conventions(project: Project) {
        val version = project.provider { project.version.toString() }
        val suffix = version.map { found -> "-$found".takeUnless { found == Project.DEFAULT_VERSION }.orEmpty() }
        fileName.convention(suffix.map { found -> project.name + found })
        signing.conventions(project)
    }
}
