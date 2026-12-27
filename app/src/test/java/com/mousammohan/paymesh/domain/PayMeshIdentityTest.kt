package com.mousammohan.paymesh.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PayMeshIdentityTest {
    @Test
    fun generatedIdMatchesFormat() {
        val id = PayMeshIdentity.generateReceiveId()
        assertTrue("Expected PM-XXXX-XXXX format, got $id", PayMeshIdentity.isValidId(id))
    }

    @Test
    fun roundTripWithMobile() {
        val identity = PayMeshIdentity("PM-ABCD-2345", "Rajesh Kumar", "9876543210")
        val payload = identity.encodeQrPayload()
        val parsed = PayMeshIdentity.parse(payload)
        assertTrue(parsed is PayMeshIdentity.ParseResult.Valid)
        val valid = (parsed as PayMeshIdentity.ParseResult.Valid).identity
        assertEquals("PM-ABCD-2345", valid.receiveId)
        assertEquals("Rajesh Kumar", valid.displayName)
        assertEquals("9876543210", valid.mobileDigits)
    }

    @Test
    fun roundTripWithoutMobile() {
        val identity = PayMeshIdentity("PM-WXYZ-6789", "Sharma Chai Stall")
        val parsed = PayMeshIdentity.parse(identity.encodeQrPayload())
        assertTrue(parsed is PayMeshIdentity.ParseResult.Valid)
        val valid = (parsed as PayMeshIdentity.ParseResult.Valid).identity
        assertEquals("", valid.mobileDigits)
    }

    @Test
    fun detectsOrdinaryUpiQrAsComingSoon() {
        val parsed = PayMeshIdentity.parse("upi://pay?pa=shop@okaxis&pn=Shop&am=100")
        assertTrue(parsed is PayMeshIdentity.ParseResult.OrdinaryUpiQr)
    }

    @Test
    fun rejectsMalformedQr() {
        val parsed = PayMeshIdentity.parse("paymesh://v1?id=BAD&name=Test")
        assertTrue(parsed is PayMeshIdentity.ParseResult.Invalid)
    }

    @Test
    fun rejectsInvalidMobileInQr() {
        val parsed = PayMeshIdentity.parse("paymesh://v1?id=PM-ABCD-2345&name=Test&num=12345")
        assertTrue(parsed is PayMeshIdentity.ParseResult.Invalid)
    }

    @Test
    fun featureFlagsKeepPendingRailsSafe() {
        assertTrue(FeatureFlags.PAYMESH_QR_RECEIVE_ENABLED)
        assertTrue(FeatureFlags.CALL_TO_PAY_ENABLED)
        assertTrue(!FeatureFlags.USSD_RUNNER_ENABLED)
        assertTrue(!FeatureFlags.UPI_ID_PAY_ENABLED)
        assertTrue(!FeatureFlags.ORDINARY_UPI_QR_ENABLED)
    }
}
