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

import com.davils.kaddon.core.Host
import com.davils.kide.engine.core.RELEASE
import com.davils.kide.engine.core.app.addon.engineAddons
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.kiro
import com.davils.kore.core.version.SemanticVersion
import kotlinx.coroutines.CompletableDeferred

/**
 * Creates the engine of Kide: the application with its splash screen and its window, tied to the process it runs in.
 *
 * It is not started yet. At most one engine runs in a process.
 *
 * ```
 * val code = engine(arguments.toList()).runToExit()
 * ShutdownRuntime.Platform.exit(code)
 * ```
 *
 * @param arguments what Kide was started with: `--safe-mode` starts it without plugins, and `--allow-unsigned-plugins`
 *   lets it take plugins nobody signed, unless the policy of the administrator forbids that. `--mock` starts a build
 *   that is no release with sample data in folders of its own, which it says in every window.
 * @return the application.
 * @throws IllegalArgumentException if a release is started with `--mock`.
 * @since 1.0.0
 */
public fun engine(arguments: List<String> = emptyList()): Application {
    val options = EngineOptions.of(arguments)
    val host = CompletableDeferred<Host>()
    val application = kiro(arguments = arguments) {
        identity {
            name = options.application
            version = SemanticVersion.parse(RELEASE)
        }
        kaddon { engineAddons(host = host, options = options) }
    }
    val _ = host.complete(application.host)
    return application
}
