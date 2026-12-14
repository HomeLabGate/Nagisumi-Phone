// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagisumi.phone

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.telecom.TelecomManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import app.nagisumi.core.design.theme.NagisumiTheme
import app.nagisumi.core.design.theme.NgColors
import app.nagisumi.core.design.theme.NgRadius
import app.nagisumi.core.design.theme.NgSpace
import app.nagisumi.core.design.theme.NgType
import java.text.DecimalFormatSymbols

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setRecentsScreenshotEnabled(false)
        setContent { NagisumiTheme { PhoneScreen(onOpenPhone = ::openCurrentPhoneApp) } }
    }

    /** Explicit tap delegates dialing UI; this app never asks Telecom to place a call. */
    private fun openCurrentPhoneApp(untrusted: String): Boolean {
        val number = ordinaryDialNumber(untrusted) ?: return false
        return try {
            val dialer = getSystemService(TelecomManager::class.java)?.defaultDialerPackage
            if (dialer.isNullOrBlank() || dialer == packageName) return false
            val intent = Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", number, null))
                .setPackage(dialer)
            startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }
}

private val KeyMinHeight = 66.dp
private val PadMaxWidth = 420.dp

@Composable
private fun PhoneScreen(onOpenPhone: (String) -> Boolean) {
    // Do not use rememberSaveable: never write a dialed number to Activity/Compose saved state.
    var number by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    var aboutOpen by remember { mutableStateOf(false) }
    val locale = LocalConfiguration.current.locales[0]
    val zero = remember(locale) { DecimalFormatSymbols.getInstance(locale).zeroDigit }
    val localNumber = remember(number, zero) {
        number.map { if (it in '0'..'9') zero + (it - '0') else it }.joinToString("")
    }
    val valid = ordinaryDialNumber(number) != null

    Box(
        modifier = Modifier.fillMaxSize().background(NgColors.Background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier.widthIn(max = PadMaxWidth).fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = NgSpace.screenH, vertical = NgSpace.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(NgSpace.l),
        ) {
            Text(
                stringResource(R.string.phone_title),
                modifier = Modifier.fillMaxWidth(),
                style = NgType.largeTitle,
                color = NgColors.TextPrimary,
            )
            Text(
                if (number.isEmpty()) stringResource(R.string.phone_empty_number) else localNumber,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                color = if (number.isEmpty()) NgColors.TextSecondary else NgColors.TextPrimary,
                style = NgType.title.copy(textDirection = if (number.isEmpty()) {
                    TextDirection.Content
                } else {
                    TextDirection.Ltr
                }),
            )
            PhoneKeypad(
                localizedZero = zero,
                plusEnabled = number.isEmpty(),
                deleteEnabled = number.isNotEmpty(),
                digitsEnabled = number.count { it in '0'..'9' } < MAX_PHONE_DIGITS,
                onDigit = {
                    number = enterDigit(number, it)
                    error = false
                },
                onEdit = {
                    number = editNumber(number, it)
                    error = false
                },
            )
            Button(
                modifier = Modifier.fillMaxWidth(),
                shape = NgRadius.Pill,
                enabled = valid,
                onClick = {
                    val success = onOpenPhone(number)
                    error = !success
                    if (success) number = ""
                },
            ) { Text(stringResource(R.string.phone_handoff)) }
            Text(
                text = stringResource(
                    when {
                        error -> R.string.phone_unavailable
                        number.isNotEmpty() && !valid -> R.string.phone_number_rules
                        else -> R.string.phone_handoff_hint
                    },
                ),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                color = if (error) NgColors.Danger else NgColors.TextSecondary,
                style = NgType.body,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                TextButton(
                    modifier = Modifier.weight(1f),
                    enabled = number.isNotEmpty(),
                    onClick = { number = ""; error = false },
                ) { Text(stringResource(R.string.phone_clear)) }
                TextButton(
                    modifier = Modifier.weight(1f),
                    onClick = { aboutOpen = true },
                ) { Text(stringResource(R.string.phone_about)) }
            }
        }
    }

    if (aboutOpen) {
        AlertDialog(
            onDismissRequest = { aboutOpen = false },
            title = { Text(stringResource(R.string.phone_about)) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(NgSpace.s),
                ) {
                    Text(stringResource(R.string.phone_about_scope))
                    Text(stringResource(R.string.phone_credit))
                    Text(stringResource(R.string.phone_license))
                }
            },
            confirmButton = {
                TextButton(onClick = { aboutOpen = false }) {
                    Text(stringResource(android.R.string.ok))
                }
            },
        )
    }
}

@Composable
private fun PhoneKeypad(
    localizedZero: Char,
    plusEnabled: Boolean,
    deleteEnabled: Boolean,
    digitsEnabled: Boolean,
    onDigit: (Char) -> Unit,
    onEdit: (DialKey) -> Unit,
) {
    // Keep the familiar phone keypad arrangement in RTL; labels and digits still localize.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Column(verticalArrangement = Arrangement.spacedBy(NgSpace.s)) {
            for (row in listOf("123", "456", "789", "+0−")) {
                Row(horizontalArrangement = Arrangement.spacedBy(NgSpace.s)) {
                    for (key in row) {
                        val action = when (key) {
                            '+' -> DialKey.Plus
                            '−' -> DialKey.Delete
                            else -> null
                        }
                        val glyph = when (action) {
                            DialKey.Plus -> "+"
                            DialKey.Delete -> "⌫"
                            null -> (localizedZero + (key - '0')).toString()
                        }
                        val label = when (action) {
                            DialKey.Plus -> stringResource(R.string.phone_key_plus)
                            DialKey.Delete -> stringResource(R.string.phone_key_delete)
                            null -> glyph
                        }
                        OutlinedButton(
                            modifier = Modifier.weight(1f).heightIn(min = KeyMinHeight)
                                .semantics { contentDescription = label },
                            shape = NgRadius.Card,
                            enabled = when (action) {
                                DialKey.Plus -> plusEnabled
                                DialKey.Delete -> deleteEnabled
                                null -> digitsEnabled
                            },
                            onClick = {
                                if (action == null) onDigit(key) else onEdit(action)
                            },
                        ) {
                            Text(
                                glyph,
                                modifier = Modifier.clearAndSetSemantics {},
                                style = NgType.title,
                            )
                        }
                    }
                }
            }
        }
    }
}
