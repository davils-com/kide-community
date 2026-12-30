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

package com.davils.kide.engine.core.presentation.window.start.composable.onboarding.figure

import com.davils.kiro.ui.motion.art.swarm.SwarmPoint
import kotlin.math.PI
import kotlin.math.asin
import kotlin.math.atan2

private const val COLUMNS: Int = 90
private const val HALF: Float = 0.5f

private val ROWS: List<String> = """
    |
    |
    |                            ###########
    |                             ###########                           #####
    |                               ########                       ####################
    |    ####################       #######           #####   ################################
    |    #####################       ###    ##      ###########################################
    |     ########################                  #######################################
    |    #      ###################             ##  #################################    #
    |             ##################            ## ##################################
    |              ################              ###################################
    |              ##############                ##################################
    |              #############                ##   # ###########################
    |               ###########                   ###     ######################    #
    |                #########                  #######    #####################
    |                 #####  #                 #################################
    |                 ####                    ##################   ############
    |                   ###                   ##################    #### ####
    |                     ##                  #################     ###  ####
    |                       #                 ###############        #    ###   #
    |                        ######            ###############             #    #
    |                         #######             ############                #
    |                         ########              #########             #  ## #
    |                         ##########             #######               #       ###
    |                         ###########            #######                         ##
    |                          ##########            #######
    |                          #########             ####### #                   #####
    |                           ########             ######  #                 ########
    |                           #######              ######  #                 #########
    |                           ######                ####                     #########
    |                           #####                 ###                      #########
    |                           ####                                                ####     #
    |                           ###                                                          #
    |                           ##                                                          #
    |                           #
    |
    |
    |
    |
    |                              #                        #######################
    |                              ##         ##############################################
    |               ##########################################################################
    |##########################################################################################
    |##########################################################################################
    |##########################################################################################
""".trimMargin().lines()

internal fun isLand(point: SwarmPoint, radius: Float): Boolean {
    val latitude = asin((-point.y / radius).coerceIn(minimumValue = -1f, maximumValue = 1f)) / PI.toFloat()
    val longitude = atan2(y = point.x, x = point.z) / TURN
    val row = ((HALF - latitude) * ROWS.size).toInt().coerceIn(ROWS.indices)
    val column = ((HALF + longitude) * COLUMNS).toInt()
    return ROWS[row].getOrNull(column) == '#'
}
