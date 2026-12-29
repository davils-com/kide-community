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

package com.davils.kide.sdk.gradle.fixture

import java.io.File

internal const val PASSWORD: String = "only for this test"

internal fun File.key(alias: String = "acme", options: List<String> = listOf("-validity", "30")): File {
    val tool = File(System.getProperty("java.home")).resolve("bin/keytool")
    val store = resolve("acme.p12")
    val command = listOf(
        tool.path, "-genkeypair", "-alias", alias, "-keyalg", "EC", "-groupname", "secp256r1", "-dname", "CN=ACME",
        "-keystore", store.path, "-storetype", "PKCS12", "-storepass", PASSWORD,
        "-ext", "KeyUsage=digitalSignature", "-ext", "ExtendedKeyUsage=codeSigning",
    )
    val builder = ProcessBuilder(command + options)
    val process = builder.redirectErrorStream(true).start()
    val output = process.inputReader().use { reader -> reader.readText() }
    check(process.waitFor() == 0) { output }
    return store
}
