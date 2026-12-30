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

package com.davils.kide.engine.core.data.service.project

import com.davils.katalog.core.FileSystem
import com.davils.katalog.core.exists
import com.davils.katalog.core.file.getOrNull
import com.davils.katalog.core.writeText
import com.davils.kide.engine.core.fixture.project.withFiles
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.shouldBe
import kotlin.time.Clock
import kotlin.time.Duration
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.hours

private const val LISTED: String = "listed"
private const val STRAY: String = "stray"
private const val RECENT: String = "recent"

private fun clockIn(time: Duration): Clock = object : Clock {
    override fun now() = Clock.System.now() + time
}

private suspend fun ProjectStates.filled(files: FileSystem): ProjectStates {
    listOf(LISTED, STRAY, RECENT).forEach { key ->
        val _ = files.writeText(path = placeOf(key).child("lock"), text = "")
    }
    return this
}

private suspend fun ProjectStates.left(files: FileSystem): List<String> =
    listOf(LISTED, STRAY, RECENT).filter { key -> files.exists(placeOf(key)).getOrNull() == true }

class ProjectStatesTest : FunSpec({
    context("what Kide keeps for a project beside it") {
        test("goes when no project on the list needs it any more") {
            withFiles(tempdir()) { files, _ ->
                val states = ProjectStates(files = files, clock = clockIn(2.days)).filled(files)
                states.sweep(setOf(LISTED))
                states.left(files) shouldBe listOf(LISTED, RECENT)
            }
        }

        test("stays for a day, as another Kide may be about to need it") {
            withFiles(tempdir()) { files, _ ->
                val states = ProjectStates(files = files, clock = clockIn(2.hours)).filled(files)
                states.sweep(emptySet())
                states.left(files) shouldBe listOf(LISTED, STRAY, RECENT)
            }
        }

        test("goes at once when the user takes the project off the list") {
            withFiles(tempdir()) { files, _ ->
                val states = ProjectStates(files).filled(files)
                states.drop(STRAY)
                states.left(files) shouldBe listOf(LISTED, RECENT)
            }
        }
    }
})
