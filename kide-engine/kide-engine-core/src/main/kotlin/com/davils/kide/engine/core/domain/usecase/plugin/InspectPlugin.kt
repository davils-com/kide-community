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

package com.davils.kide.engine.core.domain.usecase.plugin

import com.davils.kide.engine.core.data.repository.plugin.PluginRepository
import com.davils.kide.engine.core.domain.model.plugin.PluginCandidate
import com.davils.kide.engine.core.domain.model.plugin.Refusal
import com.davils.kiro.application.core.domain.UseCase
import com.davils.kore.core.outcome.Outcome
import kotlinx.io.bytestring.ByteString

internal class InspectPlugin(private val repository: PluginRepository) :
    UseCase<ByteString, Outcome<PluginCandidate, Refusal>> {
    override suspend fun invoke(input: ByteString): Outcome<PluginCandidate, Refusal> = repository.inspect(input)
}
