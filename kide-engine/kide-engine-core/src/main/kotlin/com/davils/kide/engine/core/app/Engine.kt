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

import com.davils.kide.engine.core.RELEASE
import com.davils.kide.engine.core.app.plugin.enginePlugins
import com.davils.kide.engine.core.domain.model.Product
import com.davils.kiro.application.core.Application
import com.davils.kiro.application.core.kiro
import com.davils.kore.core.version.SemanticVersion

/**
 * Creates the engine of Kide: the application with its splash screen and its window, tied to the process it runs in.
 *
 * It is not started yet. At most one engine runs in a process.
 *
 * ```
 * val code = engine().runToExit()
 * ShutdownRuntime.Platform.exit(code)
 * ```
 *
 * @return the application.
 * @since 1.0.0
 */
public fun engine(): Application = kiro {
    identity {
        name = Product.ID
        version = SemanticVersion.parse(RELEASE)
    }
    kaddon { enginePlugins() }
}
