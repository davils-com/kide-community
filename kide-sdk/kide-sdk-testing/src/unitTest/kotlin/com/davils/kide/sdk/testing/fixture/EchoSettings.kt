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

package com.davils.kide.sdk.testing.fixture

import com.davils.kaml.document.pointer.JsonPointer
import com.davils.konfig.core.ConfigDefinition
import com.davils.konfig.core.configuration
import kotlinx.serialization.Serializable

internal val echoConfiguration: ConfigDefinition<EchoSettings> = configuration(id = "com-davils-echo") {
    version = 2
    unversioned = 1
    migration(from = 1) {
        up { rename(pointer = JsonPointer.of("word"), key = "phrase") }
        down { rename(pointer = JsonPointer.of("phrase"), key = "word") }
    }
}

@Serializable
internal data class EchoSettings(val phrase: String = "echo")
