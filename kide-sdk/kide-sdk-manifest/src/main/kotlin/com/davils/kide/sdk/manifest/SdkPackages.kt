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

package com.davils.kide.sdk.manifest

/**
 * The packages Kide shares with its plugins, besides those every addon of Kaddon shares.
 *
 * A plugin takes the classes of these packages from Kide and never brings its own, so both agree on every type they
 * exchange.
 *
 * @since 1.0.0
 */
public object SdkPackages {
    /**
     * The names of the packages, each of which stands for the packages under it too.
     *
     * @since 1.0.0
     */
    public val ALL: Set<String> = setOf(
        "androidx.compose",
        "androidx.compose.runtime.internal",
        "com.davils.kaddon.manifest",
        "com.davils.kaml",
        "com.davils.katalog",
        "com.davils.kide.sdk",
        "com.davils.kiro",
        "com.davils.konfig",
        "io.ktor",
        "kotlinx.io",
        "kotlinx.serialization",
        "kotlinx.serialization.internal",
        "org.jetbrains.compose.resources",
        "org.jetbrains.skia",
        "org.jetbrains.skiko",
        "org.slf4j",
    )
}
