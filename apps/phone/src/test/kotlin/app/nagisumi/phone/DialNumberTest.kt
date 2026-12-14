// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Pourya FA
package app.nagisumi.phone

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DialNumberTest {
    @Test fun validatesSyntheticLocalAndInternationalNumbers() {
        assertEquals("2025550100", ordinaryDialNumber("2025550100"))
        assertEquals("+12025550100", ordinaryDialNumber("+12025550100"))
        assertEquals("012345678901234", ordinaryDialNumber("012345678901234"))
    }

    @Test fun rejectsUrisAndAnythingBeyondDigitsAndOnePrefix() {
        listOf(
            "", "+", "12", "+001", "1234567890123456", "1+2025550100",
            "tel:2025550100", "2025550100#x", "(202)555-0100", "*#0000#",
            "2025550100,1", "2025550100;ext=2", "۲۰۲۵۵۵۰۱۰۰",
            "２０２５５５０１００", "2025550100\n", "2025550100%23",
        ).forEach { assertNull(it, ordinaryDialNumber(it)) }
    }

    @Test fun keypadEnforcesLimitAndRefusesNonDigits() {
        assertEquals("+12", enterDigit("+1", '2'))
        assertEquals("+1", enterDigit("+1", ';'))
        assertEquals("012345678901234", enterDigit("012345678901234", '5'))
        assertEquals("+012345678901234", enterDigit("+012345678901234", '5'))
    }

    @Test fun takingBackAKeyOrEnteringPrefixIsReversible() {
        assertEquals("+", editNumber("", DialKey.Plus))
        assertEquals("123", editNumber("123", DialKey.Plus))
        assertEquals("+12", editNumber("+123", DialKey.Delete))
        assertEquals("", editNumber("+", DialKey.Delete))
        assertEquals("", editNumber("", DialKey.Delete))
    }
}
