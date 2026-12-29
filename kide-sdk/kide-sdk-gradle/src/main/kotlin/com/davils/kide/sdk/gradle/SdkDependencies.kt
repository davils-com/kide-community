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

import org.gradle.api.Project
import org.gradle.api.artifacts.component.ComponentIdentifier
import org.gradle.api.artifacts.component.ModuleComponentIdentifier
import org.gradle.api.attributes.AttributeContainer
import org.gradle.api.attributes.Category
import org.gradle.api.attributes.LibraryElements
import org.gradle.api.attributes.Usage
import org.gradle.api.attributes.java.TargetJvmEnvironment
import org.gradle.api.file.FileCollection
import org.gradle.api.plugins.JavaPlugin
import org.gradle.api.tasks.SourceSet
import org.gradle.api.tasks.SourceSetContainer
import org.jetbrains.kotlin.gradle.plugin.KotlinPlatformType

private const val GROUP: String = "com.davils"
private const val SDK: String = "kideSdk"
private const val PACKAGING: String = "kidePackaging"
private const val ANNOTATIONS: String = "org.jetbrains:annotations"

internal class SdkDependencies(private val project: Project) {
    private val version: String = SdkDependencies::class.java.`package`.implementationVersion ?: RELEASE

    val provided: FileCollection = classpathOf(scope = SDK, module = "kide-sdk-core")

    val packaging: FileCollection = classpathOf(scope = PACKAGING, module = "kide-sdk-archive")

    val classes: FileCollection = main().output

    val libraries: FileCollection = libraries()

    init {
        val scope = project.configurations.named(SDK)
        val users = listOf(
            JavaPlugin.COMPILE_ONLY_CONFIGURATION_NAME,
            JavaPlugin.TEST_IMPLEMENTATION_CONFIGURATION_NAME,
        )
        users.forEach { name -> project.configurations.named(name) { found -> found.extendsFrom(scope.get()) } }
        val testing = "$GROUP:kide-sdk-testing:$version"
        val _ = project.dependencies.add(JavaPlugin.TEST_IMPLEMENTATION_CONFIGURATION_NAME, testing)
    }

    private fun classpathOf(scope: String, module: String): FileCollection {
        val declared = project.configurations.dependencyScope(scope)
        val _ = project.dependencies.add(scope, "$GROUP:$module:$version")
        val classpath = project.configurations.resolvable("${scope}Classpath") { configuration ->
            configuration.extendsFrom(declared.get())
            configuration.attributes(::describeRuntime)
        }
        return project.files(classpath)
    }

    private fun describeRuntime(attributes: AttributeContainer) {
        val objects = project.objects
        val library = objects.named(Category::class.java, Category.LIBRARY)
        val runtime = objects.named(Usage::class.java, Usage.JAVA_RUNTIME)
        val jar = objects.named(LibraryElements::class.java, LibraryElements.JAR)
        val desktop = objects.named(TargetJvmEnvironment::class.java, TargetJvmEnvironment.STANDARD_JVM)
        attributes.attribute(Category.CATEGORY_ATTRIBUTE, library)
        attributes.attribute(Usage.USAGE_ATTRIBUTE, runtime)
        attributes.attribute(LibraryElements.LIBRARY_ELEMENTS_ATTRIBUTE, jar)
        attributes.attribute(TargetJvmEnvironment.TARGET_JVM_ENVIRONMENT_ATTRIBUTE, desktop)
        attributes.attribute(KotlinPlatformType.attribute, KotlinPlatformType.jvm)
    }

    private fun main(): SourceSet {
        val sets = project.extensions.getByType(SourceSetContainer::class.java)
        return sets.getByName(SourceSet.MAIN_SOURCE_SET_NAME)
    }

    private fun libraries(): FileCollection {
        val classpath = project.configurations.named(JavaPlugin.RUNTIME_CLASSPATH_CONFIGURATION_NAME)
        val files = classpath.map { configuration ->
            val view = configuration.incoming.artifactView { view -> view.componentFilter(::isPacked) }
            view.files
        }
        return project.files(files)
    }

    private fun isPacked(component: ComponentIdentifier): Boolean {
        val module = component as? ModuleComponentIdentifier ?: return true
        return module.moduleIdentifier.toString() != ANNOTATIONS
    }
}
