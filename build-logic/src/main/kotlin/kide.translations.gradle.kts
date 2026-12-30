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

import com.davils.kide.build.moduleBundle
import com.davils.kide.build.modulePackage
import com.davils.kiro.application.gradle.translation.Visibility

plugins {
    id("kide.base")
    id("com.davils.kiro.application")
}

val reviewed: List<String> = listOf("de")
val drafts: List<String> = listOf("fr", "es", "it", "nl", "pl", "tr", "ar")

kiroApplication {
    translations {
        packageName = "$modulePackage.texts"
        visibility = Visibility.Internal
        runtime = false
        languagesName = "${moduleBundle.replaceFirstChar(Char::uppercase)}Languages"
        languages(*reviewed.toTypedArray())
        drafts.forEach { tag ->
            language(tag) {
                draft = true
            }
        }
        bundle(moduleBundle)
    }
}
