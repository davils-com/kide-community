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

package com.davils.kide.sdk.core.plugin.internal

import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.JvmResourceReader
import org.jetbrains.compose.resources.ResourceReader

@OptIn(ExperimentalResourceApi::class)
internal class PluginResourceReader(private val loader: ClassLoader) : ResourceReader {
    private val own = JvmResourceReader(loader)

    private val shared = JvmResourceReader(JvmResourceReader::class.java.classLoader)

    override suspend fun read(path: String): ByteArray = readerOf(path).read(path)

    override suspend fun readPart(path: String, offset: Long, size: Long): ByteArray =
        readerOf(path).readPart(path = path, offset = offset, size = size)

    override fun getUri(path: String): String = readerOf(path).getUri(path)

    private fun readerOf(path: String): ResourceReader = own.takeIf { loader.getResource(path) != null } ?: shared
}
