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

import com.davils.kide.engine.core.IS_RELEASE
import com.davils.kide.engine.core.RELEASE
import com.davils.kide.engine.core.domain.model.product.Product
import com.davils.kiro.application.core.kontext.Profiles
import com.davils.kontext.core.Profile

private const val SAFE_MODE: String = "--safe-mode"

private const val ALLOW_UNSIGNED: String = "--allow-unsigned-plugins"

private const val MOCK: String = "--mock"

private const val MOCK_ID: String = "${Product.ID}-mock"

private const val MOCK_NAME: String = "Mock"

private const val DOT: String = " · "

internal data class EngineOptions(
    val isSafeMode: Boolean = false,
    val isUnsignedAllowed: Boolean = false,
    val isMocked: Boolean = false,
) {
    val profile: Profile get() = Profiles.MOCK.takeIf { isMocked } ?: Profiles.LIVE

    val application: String get() = MOCK_ID.takeIf { isMocked } ?: Product.ID

    val edition: String get() = listOfNotNull(Product.edition.label, MOCK_NAME.takeIf { isMocked }).joinToString(DOT)

    companion object {
        fun of(arguments: List<String>, isRelease: Boolean = IS_RELEASE): EngineOptions {
            val isMocked = MOCK in arguments
            require(!isMocked || !isRelease) { "${Product.NAME} $RELEASE is a release and does not start with $MOCK" }
            return EngineOptions(
                isSafeMode = SAFE_MODE in arguments,
                isUnsignedAllowed = ALLOW_UNSIGNED in arguments,
                isMocked = isMocked,
            )
        }
    }
}
