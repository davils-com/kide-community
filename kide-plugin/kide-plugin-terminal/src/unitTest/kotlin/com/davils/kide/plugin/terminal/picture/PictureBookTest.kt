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

package com.davils.kide.plugin.terminal.picture

import com.davils.kide.plugin.terminal.fixture.pictureOf
import com.davils.kide.plugin.terminal.fixture.sentFile
import com.davils.kide.plugin.terminal.fixture.sentPixels
import com.davils.kide.plugin.terminal.fixture.terminalWith
import com.davils.kiro.platform.terminal.picture.TerminalPicture
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest

private const val SIDE: Int = 8

private const val ROOM_FOR_ONE: Long = 300

private fun both(): List<TerminalPicture> {
    val terminal = terminalWith("${sentPixels(SIDE)}${sentPixels(SIDE)}")
    return terminal.frame().pictures.map { shown -> shown.picture }
}

@OptIn(ExperimentalCoroutinesApi::class)
class PictureBookTest : FunSpec({
    test("small pixels are there at once") {
        val book = PictureBook()
        val picture = pictureOf(sentPixels(SIDE))
        book.imageOf(picture).shouldBeNull()
        book.show(listOf(picture))
        book.imageOf(picture).shouldNotBeNull()
    }

    test("a file is read beside the screen and told when it is ready") {
        runTest {
            val book = PictureBook(dispatcher = StandardTestDispatcher(testScheduler))
            val picture = pictureOf(sentFile(SIDE))
            val ready = mutableListOf<Boolean>()
            val reading = launch { book.read { ready += true } }
            repeat(2) { book.show(listOf(picture)) }
            book.imageOf(picture).shouldBeNull()
            runCurrent()
            book.imageOf(picture).shouldNotBeNull()
            ready.size shouldBe 1
            reading.cancel()
        }
    }

    test("a file that is gone from the screen is not read") {
        runTest {
            val book = PictureBook(dispatcher = StandardTestDispatcher(testScheduler))
            val picture = pictureOf(sentFile(SIDE))
            val reading = launch { book.read { error("Nothing is ready") } }
            book.show(listOf(picture))
            book.show(emptyList())
            runCurrent()
            book.imageOf(picture).shouldBeNull()
            reading.cancel()
        }
    }

    test("only as many are kept as there is room for, and those on the screen stay") {
        val book = PictureBook(limit = ROOM_FOR_ONE)
        val [first, second] = both()
        book.show(listOf(first, second))
        book.imageOf(first).shouldNotBeNull()
        book.imageOf(second).shouldBeNull()
        val other = PictureBook(limit = ROOM_FOR_ONE)
        listOf(first, second).forEach { picture -> other.show(listOf(picture)) }
        other.imageOf(first).shouldBeNull()
        other.imageOf(second).shouldNotBeNull()
    }
})
