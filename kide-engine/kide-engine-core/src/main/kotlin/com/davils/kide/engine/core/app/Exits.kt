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

package com.davils.kide.engine.core.app

import com.davils.kiro.application.core.Application
import com.davils.knot.shutdown.exit.ExitCode
import com.davils.kore.core.outcome.getOrNull

/**
 * Runs the application until its shutdown ended, such as after its last window closed.
 *
 * The application gives its process back with its shutdown, so the caller ends the process with the result.
 *
 * @return the exit code of the shutdown, or [ExitCode.FAILURE] if the application did not start.
 * @since 1.0.0
 */
public suspend fun Application.runToExit(): ExitCode {
    val report = run().getOrNull() ?: return ExitCode.FAILURE
    return report.exitCode
}
