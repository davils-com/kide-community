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

package com.davils.kide.sdk.core

import com.davils.kore.core.version.SemanticVersion

/**
 * The plugin SDK this engine offers.
 *
 * Immutable and safe to use from every thread.
 *
 * @since 1.0.0
 */
public object Sdk {
    /**
     * The version of the SDK. A packaged plugin names the versions it runs with as `api` in the manifest of its Kaddon
     * archive, such as `^1.0`. It is the version of the release a build belongs to, so a snapshot of `1.0.0` offers
     * `1.0.0`.
     *
     * @since 1.0.0
     */
    public val version: SemanticVersion = SemanticVersion.parse(RELEASE)
}
