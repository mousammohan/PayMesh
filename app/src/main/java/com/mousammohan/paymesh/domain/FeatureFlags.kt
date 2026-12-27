package com.mousammohan.paymesh.domain

/**
 * Single source of truth for feature availability across PayMesh.
 * Unavailable features remain visible with a subtle COMING SOON label and
 * preserved source code so they can be enabled cleanly once authorised/verified.
 */
object FeatureFlags {
    const val PAYMESH_QR_RECEIVE_ENABLED = true
    const val CALL_TO_PAY_ENABLED = true

    // Pending research / carrier reliability / external PSP or NPCI authorisation.
    const val USSD_RUNNER_ENABLED = false
    const val UPI_ID_PAY_ENABLED = false
    const val ORDINARY_UPI_QR_ENABLED = false
}
