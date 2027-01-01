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

plugins {
    id("kide.plugin")
}

kreate {
    project {
        description = "Mail in Kide: reads over IMAP and sends over SMTP, for several accounts."
    }
}

dependencies {
    packed(libs.kourier.imap)
    packed(libs.kourier.smtp)
}

configurations.matching { configuration -> configuration.name == "unitTestImplementation" }.configureEach {
    dependencies.add(project.dependencies.create(libs.kourier.testing.get()))
    dependencies.add(project.dependencies.create(libs.kiro.application.testing.get()))
}

tasks.withType<Test>().configureEach {
    jvmArgs("--enable-native-access=ALL-UNNAMED")
    val packed = files(tasks.named("packPlugin"))
    inputs.files(packed).withPropertyName("archive").withPathSensitivity(PathSensitivity.NONE)
    jvmArgumentProviders += CommandLineArgumentProvider { listOf("-Dkide.archive=${packed.singleFile.path}") }
}
