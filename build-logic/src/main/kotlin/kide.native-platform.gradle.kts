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

plugins {
    id("kide.base")
}

val nativeModule: String = "kiro-platform-foreign"
val nativePlatforms: List<String> = listOf(
    "linux-x86_64",
    "linux-aarch64",
    "macos-x86_64",
    "macos-aarch64",
    "windows-x86_64",
    "windows-aarch64",
)
val systems: Map<String, String> = mapOf("Linux" to "linux", "Mac" to "macos", "Windows" to "windows")
val architectures: Map<String, String> = mapOf("amd64" to "x86_64", "x86_64" to "x86_64", "aarch64" to "aarch64")
val systemName: String = providers.systemProperty("os.name").get()
val system: String? = systems.entries.firstOrNull { (prefix, _) -> systemName.startsWith(prefix) }?.value
val architecture: String? = architectures[providers.systemProperty("os.arch").get()]
val foreignPlatforms: List<String> = nativePlatforms - "$system-$architecture"

configurations.configureEach {
    foreignPlatforms.forEach { platform -> exclude(group = "com.davils", module = "$nativeModule-$platform") }
}

dependencyLocking {
    ignoredDependencies.add("com.davils:$nativeModule-*")
}
