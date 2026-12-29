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

package com.davils.kide.sdk.gradle.archive

import org.gradle.api.DefaultTask
import org.gradle.api.file.ConfigurableFileCollection
import org.gradle.api.file.RegularFileProperty
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Classpath
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.TaskAction
import org.gradle.workers.WorkerExecutor
import javax.inject.Inject

/**
 * Packs a plugin and the libraries Kide does not provide into one archive, which is the same for the same input.
 *
 * A library of which Kide shares every class is left out. A class in a shared package that Kide does not have fails
 * the task, as it would be missing once the plugin runs. Two libraries with different files of one name fail it too.
 * The licences of the libraries are kept under `META-INF/licenses`.
 *
 * @since 1.0.0
 */
@CacheableTask
public abstract class PackPlugin : DefaultTask() {
    /**
     * The classes and the resources of the plugin.
     *
     * @since 1.0.0
     */
    @get:Classpath
    public abstract val classes: ConfigurableFileCollection

    /**
     * The libraries the plugin runs with.
     *
     * @since 1.0.0
     */
    @get:Classpath
    public abstract val libraries: ConfigurableFileCollection

    /**
     * What Kide provides.
     *
     * @since 1.0.0
     */
    @get:Classpath
    public abstract val provided: ConfigurableFileCollection

    /**
     * The archive, which is not signed yet.
     *
     * @since 1.0.0
     */
    @get:OutputFile
    public abstract val archive: RegularFileProperty

    /**
     * What packs the archive, `kide-sdk-archive`.
     *
     * @since 1.0.0
     */
    @get:Classpath
    public abstract val packaging: ConfigurableFileCollection

    @get:Inject
    internal abstract val workers: WorkerExecutor

    /**
     * Writes the archive.
     *
     * @since 1.0.0
     */
    @TaskAction
    public fun pack() {
        val queue = workers.classLoaderIsolation { spec -> spec.classpath.from(packaging) }
        queue.submit(PackAction::class.java) { parameters ->
            parameters.classes.from(classes)
            parameters.libraries.from(libraries)
            parameters.provided.from(provided)
            parameters.archive.set(archive)
        }
    }
}
