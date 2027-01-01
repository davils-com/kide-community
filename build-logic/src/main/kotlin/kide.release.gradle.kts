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

import com.davils.kide.build.GenerateRelease
import com.davils.kide.build.modulePackage

plugins {
    id("org.jetbrains.kotlin.jvm")
    id("kide.base")
}

private val SNAPSHOT: String = "-SNAPSHOT"

val generateRelease: TaskProvider<GenerateRelease> = tasks.register<GenerateRelease>("generateRelease") {
    group = "build"
    description = "Generates the constants with the version of the release this build belongs to and whether it is one."
    release = providers.gradleProperty("version")
    tagged = provider { !project.version.toString().endsWith(SNAPSHOT) }
    packageName = modulePackage
    directory = layout.buildDirectory.dir("generated/release/kotlin")
}

kotlin {
    sourceSets.named("main") {
        kotlin.srcDir(generateRelease)
    }
}
