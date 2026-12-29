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

import com.davils.kide.sdk.gradle.archive.CheckPlugin
import com.davils.kide.sdk.gradle.archive.PackPlugin
import com.davils.kide.sdk.gradle.signing.SignPlugin
import org.gradle.api.GradleException
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.tasks.TaskProvider
import org.gradle.language.base.plugins.LifecycleBasePlugin

private const val EXTENSION: String = "kidePlugin"
private const val GROUP: String = "kide"
private const val PLACE: String = "kide"
private const val KOTLIN: String = "org.jetbrains.kotlin.jvm"

/**
 * The plugin `com.davils.kide.plugin`, which builds a plugin of Kide.
 *
 * It adds the SDK to a project with `org.jetbrains.kotlin.jvm`, which the build applies itself, together with
 * `org.jetbrains.kotlin.plugin.compose` for pages and `org.jetbrains.kotlin.plugin.serialization` for settings. The
 * manifest `META-INF/kide/plugin.yaml` lies in the resources of the project. Three tasks lead to the archive:
 *
 * - `packPlugin` puts the plugin and the libraries Kide does not provide into one archive.
 * - `checkPlugin` reads that archive as Kide does and fails where Kide would refuse it. It is a part of `check`.
 * - `signPlugin` signs it with the key of [PluginExtension.signing]. It is a part of `assemble` once there is a key.
 *
 * @since 1.0.0
 */
public class SdkPlugin : Plugin<Project> {
    override fun apply(project: Project) {
        val extension = project.extensions.create(EXTENSION, PluginExtension::class.java)
        extension.conventions(project)
        project.pluginManager.withPlugin(KOTLIN) { _ -> wire(project, extension) }
        project.afterEvaluate { evaluated ->
            if (!evaluated.pluginManager.hasPlugin(KOTLIN)) {
                throw GradleException("A plugin of Kide needs id(\"$KOTLIN\") among the plugins of its build")
            }
        }
    }

    private fun wire(project: Project, extension: PluginExtension) {
        project.targetKide()
        val sdk = SdkDependencies(project)
        val pack = project.packing(extension, sdk)
        val check = project.checking(pack, sdk)
        val sign = project.signing(extension = extension, pack = pack, check = check)
        project.tasks.named(LifecycleBasePlugin.CHECK_TASK_NAME) { task -> task.dependsOn(check) }
        project.tasks.named(LifecycleBasePlugin.ASSEMBLE_TASK_NAME) { task ->
            task.dependsOn(project.provider { sign.takeIf { extension.signing.keyStore.isPresent } ?: pack })
        }
    }

    private fun Project.packing(extension: PluginExtension, sdk: SdkDependencies): TaskProvider<PackPlugin> =
        tasks.register("packPlugin", PackPlugin::class.java) { task ->
            task.group = GROUP
            task.description = "Packs the plugin and its libraries into one archive."
            task.classes.from(sdk.classes)
            task.libraries.from(sdk.libraries)
            task.provided.from(sdk.provided)
            task.packaging.from(sdk.packaging)
            val name = extension.fileName.map { name -> "$PLACE/$name-unsigned.jar" }
            task.archive.convention(layout.buildDirectory.file(name))
        }

    private fun Project.checking(pack: TaskProvider<PackPlugin>, sdk: SdkDependencies): TaskProvider<CheckPlugin> =
        tasks.register("checkPlugin", CheckPlugin::class.java) { task ->
            task.group = GROUP
            task.description = "Checks the archive of the plugin as Kide does."
            task.archive.convention(pack.flatMap { packed -> packed.archive })
            task.packaging.from(sdk.packaging)
            task.projectVersion.convention(
                provider { version.toString().takeUnless { found -> found == Project.DEFAULT_VERSION } },
            )
            task.report.convention(layout.buildDirectory.file("$PLACE/check.txt"))
        }

    private fun Project.signing(
        extension: PluginExtension,
        pack: TaskProvider<PackPlugin>,
        check: TaskProvider<CheckPlugin>,
    ): TaskProvider<SignPlugin> = tasks.register("signPlugin", SignPlugin::class.java) { task ->
        task.group = GROUP
        task.description = "Signs the archive of the plugin, which Kide installs."
        task.dependsOn(check)
        task.archive.convention(pack.flatMap { packed -> packed.archive })
        task.keyStore.convention(extension.signing.keyStore)
        task.password.convention(extension.signing.password)
        task.alias.convention(extension.signing.alias)
        task.keyPassword.convention(extension.signing.keyPassword)
        task.signed.convention(layout.buildDirectory.file(extension.fileName.map { name -> "$PLACE/$name.jar" }))
    }
}
