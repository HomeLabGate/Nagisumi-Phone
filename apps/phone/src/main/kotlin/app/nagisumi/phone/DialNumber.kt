// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagisumi.phone

internal const val MAX_PHONE_DIGITS = 15
private const val MIN_PHONE_DIGITS = 3

/** Only ASCII digits and a leading plus leave this app. No short codes or URI parameters. */
internal fun ordinaryDialNumber(value: String): String? {
    val international = value.startsWith('+')
    val digits = if (international) value.drop(1) else value
    if (digits.length !in MIN_PHONE_DIGITS..MAX_PHONE_DIGITS ||
        digits.any { it !in '0'..'9' } ||
        (international && digits.startsWith('0'))
    ) return null
    return value
}

internal enum class DialKey { Plus, Delete }

/** The localized keypad displays locale digits, while the internal value is canonical ASCII. */
internal fun enterDigit(number: String, digit: Char): String {
    if (digit !in '0'..'9' || number.count { it in '0'..'9' } >= MAX_PHONE_DIGITS) return number
    return number + digit
}

internal fun editNumber(number: String, key: DialKey): String = when (key) {
    DialKey.Plus -> if (number.isEmpty()) "+" else number
    DialKey.Delete -> number.dropLast(1)
}
