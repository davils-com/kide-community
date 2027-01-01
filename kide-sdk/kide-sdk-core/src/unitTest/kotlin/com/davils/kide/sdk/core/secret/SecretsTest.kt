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

package com.davils.kide.sdk.core.secret

import com.davils.kide.sdk.core.fixture.SharedSecrets
import com.davils.kide.sdk.core.fixture.SharedSecretsAddon
import com.davils.kide.sdk.core.fixture.hosted
import com.davils.kide.sdk.core.fixture.service.SHELF
import com.davils.kide.sdk.core.fixture.service.shelf
import com.davils.kide.sdk.core.service.service
import com.davils.kiro.application.testing.TestNavigation
import com.davils.kore.core.outcome.Outcome
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.engine.spec.tempdir
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain

private const val SECRETS: String = "kide.secrets"
private const val NAME: String = "accounts/work"
private const val FOREIGN: String = "plugins/com.davils.other/accounts/work"
private const val SECRET: String = "correct horse"

private val BROKEN: List<String> = listOf("", "/work", "work/", "../other", "a//b", "a b", "a".repeat(101))

private fun TestNavigation.sharedSecrets(): SharedSecrets {
    val found = host.addons.find(SharedSecretsAddon)
    return found.shouldNotBeNull()
}

class SecretsTest : FunSpec({
    context("the secrets of a plugin") {
        test("are kept below its id, read and deleted") {
            hosted(root = tempdir()) { navigation ->
                val secrets = navigation.shelf(SECRETS) { }.plugin.secrets
                val shared = navigation.sharedSecrets()
                secrets.write(name = NAME, secret = SECRET.toCharArray()) shouldBe Outcome.Success(Unit)
                shared.kept shouldBe mapOf("plugins/$SHELF/$NAME" to SECRET)
                secrets.read(NAME) { secret -> secret.concatToString() } shouldBe Outcome.Success(SECRET)
                secrets.delete(NAME) shouldBe Outcome.Success(true)
                secrets.delete(NAME) shouldBe Outcome.Success(false)
                secrets.read(NAME) { } shouldBe Outcome.Failure(SecretFailure.NotFound)
                "$secrets" shouldBe "Secrets(plugin=$SHELF)"
            }
        }

        test("hide those of another plugin") {
            hosted(root = tempdir()) { navigation ->
                val secrets = navigation.shelf(SECRETS) { }.plugin.service<Secrets>()
                val shared = navigation.sharedSecrets()
                shared.kept[FOREIGN] = SECRET
                secrets.read(FOREIGN) { } shouldBe Outcome.Failure(SecretFailure.NotFound)
                secrets.delete(FOREIGN) shouldBe Outcome.Success(false)
                shared.kept shouldBe mapOf(FOREIGN to SECRET)
            }
        }

        test("refuse a name that breaks the rule") {
            hosted(root = tempdir()) { navigation ->
                val secrets = navigation.shelf(SECRETS) { }.plugin.secrets
                BROKEN.forEach { name -> shouldThrow<IllegalArgumentException> { secrets.delete(name) } }
            }
        }

        test("need the capability") {
            hosted(root = tempdir()) { navigation ->
                val plugin = navigation.shelf { }.plugin
                val refused = shouldThrow<IllegalStateException> { plugin.secrets }
                refused.message shouldContain SECRETS
                shouldThrow<IllegalStateException> { plugin.service<Secrets>() }
            }
        }
    }
})
