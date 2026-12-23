package com.mousammohan.paymesh

import com.mousammohan.paymesh.domain.IvrCallString
import com.mousammohan.paymesh.domain.Money
import com.mousammohan.paymesh.domain.Rails
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DialpadTest {
    @Test fun prefilledMobile() {
        assertEquals("*99*1*1*9876543210*250#",
            Rails.prefilledMobileShortcut("9876543210", Money.ofRupees(250)))
        assertEquals("*99*1*1*9876543210*250#",
            Rails.prefilledMobileShortcut("+91 98765 43210", Money.ofRupees(250)))
    }

    @Test fun prefilledMobileRejectsUnsafe() {
        assertNull(Rails.prefilledMobileShortcut("12345", Money.ofRupees(250)))
        assertNull(Rails.prefilledMobileShortcut("9876543210", Money(25050))) // paise
        assertNull(Rails.prefilledMobileShortcut("9876543210", Money.ofRupees(5001)))
        assertNull(Rails.prefilledMobileShortcut("9876543210", Money.ofRupees(0)))
    }

    @Test fun prefilledUpi() {
        assertEquals("*99*1*3*kirana@okhdfc*250#",
            Rails.prefilledUpiShortcut("kirana@okhdfc", Money.ofRupees(250)))
        assertEquals("*99*1*3*kirana@okhdfc*250.50#",
            Rails.prefilledUpiShortcut("kirana@okhdfc", Money(25050)))
    }

    @Test fun prefilledUpiRejectsUnsafe() {
        assertNull(Rails.prefilledUpiShortcut("not a vpa", Money.ofRupees(250)))
        assertNull(Rails.prefilledUpiShortcut("kirana@okhdfc#evil", Money.ofRupees(250)))
        assertNull(Rails.prefilledUpiShortcut("kirana@okhdfc", Money.ofRupees(5001)))
    }

    @Test fun ivrPrefillStopsBeforeConfirmation() {
        assertEquals("08045163666,,1,9876543210,,250",
            IvrCallString.build("08045163666", "9876543210", Money.ofRupees(250)))
        assertNull(IvrCallString.build("08045163666", "9876543210", Money.ofRupees(5000)))
    }
}
