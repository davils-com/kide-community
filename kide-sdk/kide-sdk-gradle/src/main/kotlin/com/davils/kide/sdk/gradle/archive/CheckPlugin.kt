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
import org.gradle.api.provider.Property
import org.gradle.api.tasks.CacheableTask
import org.gradle.api.tasks.Classpath
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.InputFile
import org.gradle.api.tasks.Optional
import org.gradle.api.tasks.OutputFile
import org.gradle.api.tasks.PathSensitive
import org.gradle.api.tasks.PathSensitivity
import org.gradle.api.tasks.TaskAction
import org.gradle.workers.WorkerExecutor
import javax.inject.Inject

/**
 * Checks the archive of a plugin as Kide does before it installs it: its limits, its manifest, its icon, its entry
 * point and the versions of the SDK it runs with.
 *
 * @since 1.0.0
 */
@CacheableTask
public abstract class CheckPlugin : DefaultTask() {
    /**
     * The archive.
     *
     * @since 1.0.0
     */
    @get:InputFile
    @get:PathSensitive(PathSensitivity.NONE)
    public abstract val archive: RegularFileProperty

    /**
     * The version of the project, which the manifest repeats; absent if the project has none.
     *
     * @since 1.0.0
     */
    @get:Input
    @get:Optional
    public abstract val projectVersion: Property<String>

    /**
     * What was checked.
     *
     * @since 1.0.0
     */
    @get:OutputFile
    public abstract val report: RegularFileProperty

    /**
     * What checks the archive, `kide-sdk-archive`.
     *
     * @since 1.0.0
     */
    @get:Classpath
    public abstract val packaging: ConfigurableFileCollection

    @get:Inject
    internal abstract val workers: WorkerExecutor

    /**
     * Checks the archive and fails if Kide would refuse it.
     *
     * @since 1.0.0
     */
    @TaskAction
    public fun check() {
        val queue = workers.classLoaderIsolation { spec -> spec.classpath.from(packaging) }
        queue.submit(CheckAction::class.java) { parameters ->
            parameters.archive.set(archive)
            parameters.projectVersion.set(projectVersion)
            parameters.report.set(report)
        }
    }
}
