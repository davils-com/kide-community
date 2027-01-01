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

@file:Suppress("UnstableApiUsage")

import org.gradle.api.tasks.PathSensitivity.RELATIVE

plugins {
    id("kide.engine")
    id("kide.coverage")
    id("kide.translations")
}

val catalog: VersionCatalog = the<VersionCatalogsExtension>().named("libs")
val sdkScope = configurations.dependencyScope("kideSdk")
val sdkClasspath = configurations.resolvable("kideSdkClasspath") {
    extendsFrom(sdkScope.get())
    attributes.addAllLater(configurations.runtimeClasspath.get().attributes)
}
val packedScope = configurations.dependencyScope("packed")
val packedClasspath = configurations.resolvable("packedClasspath") {
    extendsFrom(packedScope.get())
    attributes.addAllLater(configurations.runtimeClasspath.get().attributes)
    shouldResolveConsistentlyWith(configurations.runtimeClasspath.get())
    exclude(group = "org.jetbrains", module = "annotations")
}
val packagingScope = configurations.dependencyScope("kidePackaging")
val packagingClasspath = configurations.resolvable("kidePackagingClasspath") {
    extendsFrom(packagingScope.get())
    attributes.addAllLater(configurations.runtimeClasspath.get().attributes)
}

configurations.implementation { extendsFrom(sdkScope.get(), packedScope.get()) }

configurations.matching { configuration -> configuration.name == "unitTestImplementation" }.configureEach {
    dependencies.add(project.dependencies.project(":kide-sdk:kide-sdk-testing"))
}

dependencies {
    sdkScope(project(":kide-sdk:kide-sdk-core"))
    sdkScope(catalog.findLibrary("kiro-application-core").get())
    packagingScope(project(":kide-sdk:kide-sdk-archive"))
}

val release: Provider<String> = providers.gradleProperty("version")
val fileName: Provider<String> =
    base.archivesName.zip(release) { name, version -> "kide/$name-$version-unsigned.jar" }
val archive: Provider<RegularFile> = layout.buildDirectory.file(fileName)
val commands: String = "com.davils.kide.sdk.archive.command"

val packPlugin: TaskProvider<JavaExec> = tasks.register<JavaExec>("packPlugin") {
    group = "kide"
    description = "Packs the plugin and its libraries into one archive."
    classpath = files(packagingClasspath)
    mainClass = "$commands.PackCommand"
    val classes = files(sourceSets.main.get().output)
    val provided = files(sdkClasspath)
    val libraries = files(packedClasspath)
    val undeclared = configurations.runtimeClasspath.get() - provided - libraries
    val target = archive
    inputs.files(classes).withPropertyName("classes").withNormalizer(ClasspathNormalizer::class)
    inputs.files(libraries).withPropertyName("libraries").withNormalizer(ClasspathNormalizer::class)
    inputs.files(provided).withPropertyName("provided").withNormalizer(ClasspathNormalizer::class)
    outputs.file(target).withPropertyName("archive")
    doFirst {
        val names = undeclared.files.map { file -> file.name }
        check(names.isEmpty()) { "Declare what the plugin brings with packed(...), as Kide does not provide $names" }
    }
    argumentProviders += object : CommandLineArgumentProvider {
        override fun asArguments(): Iterable<String> =
            listOf(target.get().asFile.path, classes.asPath, libraries.asPath, provided.asPath)
    }
}

val checkPlugin: TaskProvider<JavaExec> = tasks.register<JavaExec>("checkPlugin") {
    group = "kide"
    description = "Checks the archive of the plugin as Kide does."
    classpath = files(packagingClasspath)
    mainClass = "$commands.CheckCommand"
    val packed = files(packPlugin)
    val version = release
    val report = layout.buildDirectory.file("kide/check.txt")
    inputs.files(packed).withPropertyName("archive").withPathSensitivity(RELATIVE)
    inputs.property("version", version)
    outputs.file(report).withPropertyName("report")
    argumentProviders += object : CommandLineArgumentProvider {
        override fun asArguments(): Iterable<String> =
            listOf(packed.singleFile.path, version.get(), report.get().asFile.path)
    }
}

tasks.assemble { dependsOn(packPlugin) }
tasks.check { dependsOn(checkPlugin) }
