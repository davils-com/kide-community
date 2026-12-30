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

package com.davils.kide.sdk.core

import com.davils.kiro.ui.components.docking.layout.DockEdge

/**
 * The edge of a project a tool window comes to first, and the edges the user may move it to. Every tool window can also
 * be taken out into a window of its own and hidden from its strip. It never becomes a tab.
 *
 * @since 1.0.0
 */
public enum class ToolWindowPlace(internal val edge: DockEdge, internal val edges: Set<DockEdge>) {
    /**
     * At the right of the project first, and at the bottom if the user wants it there.
     *
     * @since 1.0.0
     */
    Right(edge = DockEdge.End, edges = setOf(DockEdge.End, DockEdge.Bottom)),

    /**
     * At the bottom of the project first, and at the right if the user wants it there.
     *
     * @since 1.0.0
     */
    Bottom(edge = DockEdge.Bottom, edges = setOf(DockEdge.End, DockEdge.Bottom)),

    /**
     * At the right of the project and at no other edge, for what needs the height.
     *
     * @since 1.0.0
     */
    RightOnly(edge = DockEdge.End, edges = setOf(DockEdge.End)),

    /**
     * At the bottom of the project and at no other edge, for what needs the width.
     *
     * @since 1.0.0
     */
    BottomOnly(edge = DockEdge.Bottom, edges = setOf(DockEdge.Bottom)),
}
