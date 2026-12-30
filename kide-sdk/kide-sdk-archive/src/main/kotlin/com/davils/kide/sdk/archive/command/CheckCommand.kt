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

package com.davils.kide.sdk.archive.command

import com.davils.kide.sdk.archive.problemsIn
import java.io.File

internal object CheckCommand {
    @JvmStatic
    fun main(arguments: Array<String>) {
        val [archive, version, report] = arguments
        val problems = problemsIn(archive = File(archive), projectVersion = version)
        check(problems.isEmpty()) { problems.joinToString(separator = "\n- ", prefix = "Kide refuses the plugin:\n- ") }
        File(report).writeText("Kide takes this plugin.\n")
    }
}
