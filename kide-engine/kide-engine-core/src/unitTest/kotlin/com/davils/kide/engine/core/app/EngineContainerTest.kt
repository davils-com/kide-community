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

import com.davils.kide.engine.core.data.service.project.ProjectService
import com.davils.kide.engine.core.data.source.project.ProjectSource
import com.davils.kide.engine.core.fixture.project.engine
import com.davils.kide.engine.core.fixture.running
import com.davils.kide.sdk.core.project.Projects
import com.davils.kiro.application.core.kontext.Profiles
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.types.shouldBeInstanceOf
import io.kotest.matchers.types.shouldBeSameInstanceAs

class EngineContainerTest : FunSpec({
    context("the container of the engine") {
        test("has nothing to offer before the start") {
            val engine = EngineContainer()
            val failure = shouldThrow<IllegalStateException> { engine.get<Projects>() }
            failure.message.orEmpty() shouldContain "not started"
            "$engine" shouldBe "EngineContainer(scopes=0)"
        }

        test("offers the services, one of each") {
            running(tempdir()) { application ->
                val engine = application.engine
                engine.current.profile shouldBe Profiles.LIVE
                val service = engine.get<ProjectSource>().shouldBeInstanceOf<ProjectService>()
                engine.get<Projects>() shouldBeSameInstanceAs service
            }
        }
    }
})
