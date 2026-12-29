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

import org.gradle.api.Project
import java.io.File

internal fun File.publish(notation: String): File {
    val (group, name, version) = notation.split(":")
    val repository = resolve("repository")
    val module = repository.resolve("${group.replace(oldChar = '.', newChar = '/')}/$name/$version")
    val identity = "<groupId>$group</groupId><artifactId>$name</artifactId><version>$version</version>"
    val pom = "<project><modelVersion>4.0.0</modelVersion>$identity</project>"
    val _ = module.tree(mapOf("$name-$version.pom" to pom))
    val _ = module.jar(name = "$name-$version.jar", entries = mapOf("$name.class" to name))
    return repository
}

internal fun Project.published(notation: String) {
    val repository = projectDir.publish(notation)
    repositories.maven { found -> found.url = repository.toURI() }
}

internal fun Project.library(notation: String) {
    published(notation)
    val _ = dependencies.add("implementation", notation)
}

internal val Iterable<File>.names: List<String> get() = map { file -> file.name }
