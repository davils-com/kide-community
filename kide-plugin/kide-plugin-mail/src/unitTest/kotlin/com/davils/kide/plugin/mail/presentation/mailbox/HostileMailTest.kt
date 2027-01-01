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

package com.davils.kide.plugin.mail.presentation.mailbox

import com.davils.kiro.platform.web.engine.WebOptions
import com.davils.kiro.platform.web.engine.systemWebEngine
import com.davils.kiro.platform.web.page.WebContent
import com.davils.kiro.platform.web.policy.webPolicy
import com.davils.kore.core.outcome.Outcome
import com.sun.net.httpserver.HttpServer
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeout
import java.net.InetAddress
import java.net.InetSocketAddress
import java.util.concurrent.atomic.AtomicInteger
import kotlin.time.Duration.Companion.seconds

private const val NO_CONTENT: Int = 204

private val isEngineTest: Boolean
    get() = System.getenv("KIRO_SYSTEM_TESTS") == "true" && systemWebEngine().capabilities.isAvailable

private fun hostile(port: Int): String {
    val site = "http://127.0.0.1:$port"
    val lines = listOf(
        """<html><head><link rel="stylesheet" href="$site/style"><link rel="prefetch" href="$site/prefetch">""",
        """<meta http-equiv="refresh" content="0;url=$site/refresh"><style>@import url($site/import);""",
        "body { background: url($site/background) }</style></head>",
        """<body onload="fetch('$site/load')"><img src="$site/pixel"><iframe src="$site/frame"></iframe>""",
        """<script>fetch("$site/script")</script><video src="$site/video" autoplay></video></body></html>""",
    )
    return lines.joinToString("")
}

private suspend fun requestsOf(optionsOf: (site: String) -> WebOptions): Int {
    val asked = AtomicInteger()
    val server = HttpServer.create(InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0)
    val _ = server.createContext("/") { exchange ->
        val _ = asked.incrementAndGet()
        exchange.sendResponseHeaders(NO_CONTENT, -1)
        exchange.close()
    }
    server.start()
    try {
        val port = server.address.port
        val opened = systemWebEngine().open(optionsOf("http://127.0.0.1:$port"))
        val page = (opened as? Outcome.Success).shouldNotBeNull().value
        val before = page.state.value
        page.load(WebContent.Text(hostile(port)))
        val _ = withTimeout(20.seconds) { page.state.first { state -> state !== before && !state.isLoading } }
        delay(3.seconds)
        page.close()
        return asked.get()
    } finally {
        server.stop(0)
    }
}

class HostileMailTest : FunSpec({
    context("a hostile page in a mail") {
        test("reaches no server").config(enabled = isEngineTest) {
            requestsOf { lockedOptions() } shouldBe 0
        }

        test("would reach one without the lock").config(enabled = isEngineTest) {
            val open = requestsOf { site ->
                WebOptions(policy = webPolicy { resources { allowInsecure(site) } })
            }
            open shouldBeGreaterThan 0
        }
    }
})
