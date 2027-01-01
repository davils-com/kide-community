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

import androidx.compose.ui.graphics.ImageBitmap
import com.davils.kiro.platform.terminal.picture.PictureFormat
import com.davils.kiro.platform.terminal.picture.TerminalPicture
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.withContext

private const val LIMIT: Long = 128L * 1_024 * 1_024

private const val AT_ONCE: Int = 4 * 1_024 * 1_024

private const val PIXEL: Long = 4

internal class PictureBook(
    private val limit: Long = LIMIT,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default,
) {
    private val wanted: Channel<TerminalPicture> = Channel(Channel.UNLIMITED)
    private val asked: MutableSet<Long> = mutableSetOf()
    private val images: MutableMap<Long, ImageBitmap?> = linkedMapOf()
    private var shown: Set<Long> = emptySet()
    private var cost: Long = 0

    fun show(pictures: List<TerminalPicture>) {
        shown = pictures.map { picture -> picture.number }.toSet()
        pictures.forEach { picture ->
            val isNew = picture.number !in images && picture.number !in asked
            val isQuick = picture.format == PictureFormat.Pixels && picture.bytes.size <= AT_ONCE
            if (isNew && isQuick) keep(picture, PictureReader.read(picture))
            if (isNew && !isQuick) ask(picture)
        }
    }

    fun imageOf(picture: TerminalPicture): ImageBitmap? = images[picture.number]

    suspend fun read(onReady: () -> Unit) {
        for (picture in wanted) {
            asked -= picture.number
            if (picture.number in shown) {
                keep(picture, withContext(dispatcher) { PictureReader.read(picture) })
                onReady()
            }
        }
    }

    private fun ask(picture: TerminalPicture) {
        asked += picture.number
        val _ = wanted.trySend(picture)
    }

    private fun keep(picture: TerminalPicture, image: ImageBitmap?) {
        val size = sizeOf(image)
        val old = images.keys.filter { number -> number !in shown }
        old.forEach { number -> if (cost + size > limit) cost -= sizeOf(images.remove(number)) }
        val fitting = image.takeIf { cost + size <= limit }
        images[picture.number] = fitting
        cost += sizeOf(fitting)
    }

    private fun sizeOf(image: ImageBitmap?): Long = image?.run { PIXEL * width * height } ?: 0
}
