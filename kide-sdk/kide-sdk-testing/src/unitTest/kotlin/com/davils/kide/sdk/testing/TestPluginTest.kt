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

package com.davils.kide.sdk.testing

import com.davils.kide.sdk.testing.fixture.EchoPlugin
import com.davils.kide.sdk.testing.fixture.EchoRoute
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import io.ktor.client.engine.mock.respondOk
import io.ktor.http.HttpStatusCode

class TestPluginTest : FunSpec({
    context("a plugin in a test") {
        test("runs with its defaults, its page and answers that no server gives") {
            testPlugin(EchoPlugin()) {
                state.word shouldBe "echo"
                state.ask() shouldBe HttpStatusCode.NotFound
                requests.map { request -> request.url.encodedPath } shouldBe listOf("/echo")
                open(EchoRoute) shouldBe true
            }
        }

        test("takes the settings and the answers of the test") {
            testPlugin(EchoPlugin(), http = { _ -> respondOk() }, settings = "word: hello\n") {
                state.word shouldBe "hello"
                state.ask() shouldBe HttpStatusCode.OK
            }
        }

        test("goes without a trace") {
            testPlugin(EchoPlugin()) {
                unload() shouldBe true
                unload() shouldBe false
                open(EchoRoute) shouldBe false
                val installed = navigation.host.addons.toString()
                installed shouldNotContain "com.davils.echo"
            }
        }

        test("says why it does not start") {
            val failure = shouldThrow<IllegalStateException> { testPlugin(EchoPlugin(isBroken = true)) { } }
            failure.message shouldContain "The plugin com.davils.echo does not start"
        }
    }
})
