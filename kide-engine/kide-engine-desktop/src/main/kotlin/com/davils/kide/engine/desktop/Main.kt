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

package com.davils.kide.engine.desktop

import com.davils.kide.engine.core.app.engine
import com.davils.kide.engine.core.app.runToExit
import com.davils.knot.shutdown.process.ShutdownRuntime

/**
 * Runs Kide until its last window closed or the process is asked to end, and ends the process with the exit code of the
 * shutdown.
 *
 * @since 1.0.0
 */
public suspend fun main(arguments: Array<String>) {
    val code = engine(arguments.toList()).runToExit()
    ShutdownRuntime.Platform.exit(code)
}
