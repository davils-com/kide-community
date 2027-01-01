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

package com.davils.kide.engine.core.fixture.plugin

import com.davils.katalog.core.write
import com.davils.kide.sdk.core.plugin.Plugin
import com.davils.kide.sdk.core.secret.secrets
import com.davils.kore.core.outcome.getOrNull
import kotlinx.io.bytestring.encodeToByteString

internal class KeeperPlugin : Plugin<Unit>({
    start {
        val read = secrets.read("token") { secret -> secret.concatToString() }
        val known = read.getOrNull() ?: "nothing"
        val _ = files.write(data.resolve("token.txt"), known.encodeToByteString())
        val _ = secrets.write(name = "token", secret = "token of ${manifest.id}".toCharArray())
    }
})
