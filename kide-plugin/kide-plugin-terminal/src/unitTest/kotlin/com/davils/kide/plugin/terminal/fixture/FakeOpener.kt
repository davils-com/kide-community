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

package com.davils.kide.plugin.terminal.fixture

import com.davils.kide.plugin.terminal.link.PathOpener

internal class FakeOpener : PathOpener {
    val opened: MutableList<String> = mutableListOf()
    val revealed: MutableList<String> = mutableListOf()

    override suspend fun open(path: String) {
        opened += path
    }

    override suspend fun reveal(path: String) {
        revealed += path
    }
}
