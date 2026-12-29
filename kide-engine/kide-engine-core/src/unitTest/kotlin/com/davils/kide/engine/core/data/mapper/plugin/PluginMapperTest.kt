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

package com.davils.kide.engine.core.data.mapper.plugin

import com.davils.kide.engine.core.data.dto.plugin.FaultKind
import com.davils.kide.engine.core.data.dto.plugin.PluginFault
import com.davils.kide.engine.core.domain.model.plugin.PluginStatus
import com.davils.kide.engine.core.domain.model.plugin.Publisher
import com.davils.kide.engine.core.domain.model.plugin.Refusal
import com.davils.kide.engine.core.domain.model.plugin.RefusalReason
import com.davils.kide.engine.core.fixture.PingCandidate
import com.davils.kide.engine.core.fixture.PingRecord
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

private val mapper: PluginMapper = PluginMapper()

class PluginMapperTest : FunSpec({
    context("an installed plugin") {
        test("runs, waits, is switched off or failed") {
            mapper.toDomain(PingRecord).status shouldBe PluginStatus.Running
            mapper.toDomain(PingRecord.copy(isRunning = false)).status shouldBe PluginStatus.Waiting
            mapper.toDomain(PingRecord.copy(isRunning = false, isEnabled = false)).status shouldBe PluginStatus.Disabled
            val failed = mapper.toDomain(PingRecord.copy(fault = PluginFault(FaultKind.Failed)))
            failed.status shouldBe PluginStatus.Failed
            failed.refusal shouldBe Refusal(RefusalReason.Failed)
        }

        test("shows the fingerprint of its publisher in groups that are easy to compare") {
            mapper.toDomain(PingRecord).publisher shouldBe Publisher(name = "ACME", fingerprint = "A1B2 C3D4")
        }

        test("may come without a publisher") {
            mapper.toDomain(PingRecord.copy(publisher = null)).publisher shouldBe null
            CandidateMapper().toDomain(PingCandidate.copy(publisher = null)).publisher shouldBe null
        }
    }

    context("a fault") {
        test("has a reason of its own and keeps the plugins it names") {
            val refusal = RefusalMapper()
            val reasons = FaultKind.entries.map { kind -> refusal.toDomain(PluginFault(kind, plugins = listOf("a.b"))) }
            reasons.map(Refusal::reason) shouldBe RefusalReason.entries
            reasons.all { found -> found.plugins == listOf("a.b") } shouldBe true
        }
    }
})
