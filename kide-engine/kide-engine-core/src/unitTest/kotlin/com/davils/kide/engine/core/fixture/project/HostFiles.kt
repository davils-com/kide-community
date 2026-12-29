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

package com.davils.kide.engine.core.fixture.project

import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.fileSystem
import com.davils.katalog.local.storage
import com.davils.kide.engine.core.fixture.placesIn
import com.davils.kide.engine.core.fixture.scoped
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import java.io.File

internal suspend fun withFiles(root: File, block: suspend (files: FileSystem, scope: CoroutineScope) -> Unit) {
    scoped { scope ->
        val files = fileSystem(scope) { storage(placesIn(root)) }
        try {
            block(files, scope)
        } finally {
            withContext(NonCancellable) { files.close() }
        }
    }
}

internal fun File.tree(): Map<String, String> {
    val files = walkTopDown().filter(File::isFile)
    return files.associate { file -> file.relativeTo(this).invariantSeparatorsPath to file.readText() }
}
