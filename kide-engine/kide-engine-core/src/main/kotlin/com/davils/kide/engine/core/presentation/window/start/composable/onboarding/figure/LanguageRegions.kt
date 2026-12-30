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

private val REGIONS: Map<String, LanguageRegion> = mapOf(
    "ar" to LanguageRegion(longitude = 35f, latitude = 24f, symbols = "ابتثجحخدذرزسشصضطظعغفقكلمنهوي"),
    "de" to LanguageRegion(longitude = 10f, latitude = 51f, symbols = "ABCDEFGHIKLMNOPRSTUVWZÄÖÜßäöü"),
    "en" to LanguageRegion(longitude = -62f, latitude = 40f, symbols = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"),
    "es" to LanguageRegion(longitude = -52f, latitude = 10f, symbols = "ABCDEFGHIJLMNÑOPQRSTUVYZÁÉÍÓÚ¿¡"),
    "fr" to LanguageRegion(longitude = 2f, latitude = 40f, symbols = "ABCDEFGHIJLMNOPQRSTUVÀÂÇÉÈÊËÎÏÔŒ"),
    "it" to LanguageRegion(longitude = 12f, latitude = 42f, symbols = "ABCDEFGHILMNOPQRSTUVZÀÈÉÌÒÙ"),
    "nl" to LanguageRegion(longitude = 5f, latitude = 52f, symbols = "ABCDEFGHIJKLMNOPRSTUVWZËÏÉ"),
    "pl" to LanguageRegion(longitude = 19f, latitude = 52f, symbols = "ABCDEFGHIJKLMNOPRSTUWYZĄĆĘŁŃÓŚŹŻ"),
    "tr" to LanguageRegion(longitude = 35f, latitude = 39f, symbols = "ABCÇDEFGĞHIİJKLMNOÖPRSŞTUÜVYZ"),
)

internal fun regionOf(tag: String?): LanguageRegion? = REGIONS[tag?.substringBefore(delimiter = '-')]
