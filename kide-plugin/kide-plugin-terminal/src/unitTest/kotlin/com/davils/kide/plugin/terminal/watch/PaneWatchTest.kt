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

package com.davils.kide.plugin.terminal.watch

import com.davils.kide.plugin.terminal.fixture.PaneBench
import com.davils.kide.plugin.terminal.fixture.paneOf
import io.kotest.assertions.nondeterministic.continually
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val PROMPT: String = "\u001B]133;A\u0007$ \u001B]133;B\u0007"

private const val COMMAND: String = "$PROMPT\u001B]133;C\u0007out\r\n\u001B]133;D;3\u0007"

private const val TOLD: String = "\u001B]777;notify;Build;ready\u0007"

private val LONGEST = 5.seconds

private val SHORT = 100.milliseconds

private suspend fun watching(
    patience: Duration? = Duration.ZERO,
    block: suspend (bench: PaneBench, watch: PaneWatch, news: List<String>) -> Unit,
) {
    val bench = paneOf("ready")
    val watch = PaneWatch(session = bench.pane.session, patience = { patience }, quiet = SHORT)
    val news = CopyOnWriteArrayList<String>()
    coroutineScope {
        val running = launch { watch.run { told -> news += "$told" } }
        delay(SHORT)
        block(bench, watch, news)
        running.cancel()
    }
}

class PaneWatchTest : FunSpec({
    context("a terminal nobody looks at") {
        test("tells the end of a command that took long enough, and words of a program once in a while") {
            watching { bench, _, news ->
                bench.say("$COMMAND$TOLD$TOLD")
                eventually(LONGEST) { news shouldBe listOf("Ended(3)", "Told(length=10)") }
            }
            listOf(1.hours, null).forEach { patience ->
                watching(patience) { bench, _, news ->
                    bench.say(COMMAND)
                    continually(SHORT) { news shouldBe emptyList() }
                }
            }
        }

        test("keeps the bell until it is looked at") {
            watching { bench, watch, _ ->
                bench.say("\u0007")
                eventually(LONGEST) { watch.bell.value shouldBe true }
                watch.see(true)
                watch.bell.value shouldBe false
            }
        }

        test("tells once that something new came, or that nothing comes any more") {
            watching { bench, watch, news ->
                watch.choose(WatchMode.Activity)
                delay(SHORT)
                bench.say("more")
                eventually(LONGEST) { news shouldBe listOf("Active") }
                eventually(LONGEST) { watch.mode.value shouldBe WatchMode.None }
                watch.choose(WatchMode.Silence)
                delay(SHORT)
                bench.say("more")
                eventually(LONGEST) { news shouldBe listOf("Active", "Silent") }
            }
        }
    }

    context("a terminal the user looks at") {
        test("tells nothing") {
            watching { bench, watch, news ->
                watch.see(true)
                bench.say("$COMMAND$TOLD\u0007")
                continually(SHORT) { news shouldBe emptyList() }
                watch.bell.value shouldBe false
            }
        }
    }
})
