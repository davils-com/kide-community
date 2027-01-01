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

package com.davils.kide.engine.core.data.service.plugin

import com.davils.kide.sdk.core.secret.SecretFailure
import com.davils.kiro.application.addon.secret.SecretFailure as VaultFailure

internal fun failureOf(failure: VaultFailure): SecretFailure = when (failure) {
    VaultFailure.NotFound,
    VaultFailure.Expired,
    -> SecretFailure.NotFound

    VaultFailure.TooLarge -> SecretFailure.TooLarge

    VaultFailure.Locked -> SecretFailure.Locked

    VaultFailure.Denied -> SecretFailure.Denied

    VaultFailure.NoPrompt,
    VaultFailure.Refused,
    -> SecretFailure.NoKeychain

    VaultFailure.NotText,
    VaultFailure.KeyLost,
    VaultFailure.KeyUnknown,
    VaultFailure.Vanished,
    VaultFailure.Rollback,
    VaultFailure.Damaged,
    -> SecretFailure.Lost

    VaultFailure.AuditUnavailable,
    VaultFailure.Unavailable,
    VaultFailure.Closed,
    -> SecretFailure.Unavailable
}
