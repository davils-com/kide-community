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

package com.davils.kide.engine.core.presentation.composable

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.davils.kide.engine.core.domain.model.product.Product
import com.davils.kide.engine.core.domain.model.product.ProductDetails
import com.davils.kide.engine.core.resources.Res
import com.davils.kide.engine.core.resources.phoenix
import com.davils.kide.engine.core.texts.EngineTexts
import com.davils.kiro.ui.components.button.Button
import com.davils.kiro.ui.components.copyfield.CopyButton
import com.davils.kiro.ui.components.copyfield.copyButtonStyle
import com.davils.kiro.ui.components.dialog.Dialog
import com.davils.kiro.ui.components.dialog.DialogDescription
import com.davils.kiro.ui.components.dialog.DialogFooter
import com.davils.kiro.ui.components.dialog.DialogHeader
import com.davils.kiro.ui.components.dialog.DialogTitle
import com.davils.kiro.ui.components.text.Text
import com.davils.kiro.ui.core.Theme
import com.davils.kiro.ui.core.spacing.invoke
import com.davils.kiro.ui.core.translation.text
import org.jetbrains.compose.resources.painterResource

private val LOGO: Dp = 48.dp

@Composable
internal fun AboutDialog(isShown: Boolean, details: ProductDetails, onClose: () -> Unit) {
    val texts = EngineTexts.about
    val spacing = Theme.current.spacing
    Dialog(open = isShown, onOpenChange = { onClose() }) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(spacing(steps = 4f)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Image(
                painter = painterResource(Res.drawable.phoenix),
                contentDescription = null,
                modifier = Modifier.size(LOGO),
            )
            DialogHeader {
                DialogTitle(details.name)
                DialogDescription(texts.version(details.version).text())
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(spacing(steps = 1f))) {
            Text(texts.java(details.java).text())
            Text(texts.system(details.system).text())
            Text(EngineTexts.splash.copyright(year = Product.COPYRIGHT_YEAR, vendor = Product.VENDOR).text())
        }
        DialogFooter {
            CopyButton(value = details.summary, style = copyButtonStyle().copy(copyLabel = texts.copy.text()))
            Button(onClick = onClose) { Text(texts.close.text()) }
        }
    }
}
