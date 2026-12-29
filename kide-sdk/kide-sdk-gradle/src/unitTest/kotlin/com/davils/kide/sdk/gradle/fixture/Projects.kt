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

package com.davils.kide.sdk.gradle.fixture

import com.davils.kide.sdk.gradle.SdkPlugin
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.testfixtures.ProjectBuilder
import java.io.File
import kotlin.reflect.KClass

internal fun projectIn(directory: File, name: String = "ping"): Project {
    val named = ProjectBuilder.builder().withName(name)
    val project = named.withProjectDir(directory).build()
    project.extensions.extraProperties["kotlin.stdlib.default.dependency"] = "false"
    project.pluginManager.apply(SdkPlugin::class.java)
    project.pluginManager.apply("org.jetbrains.kotlin.jvm")
    return project
}

internal fun <T : Task> Project.task(name: String, type: KClass<T>): T = tasks.named(name, type.java).get()
