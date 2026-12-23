package com.mousammohan.paymesh.queue

import com.mousammohan.paymesh.domain.PaymentIntent
import com.mousammohan.paymesh.domain.PaymentStatus

/**
 * Holds intents until a channel is available. The MVP ships an in-memory
 * implementation; a persistent one (Room/DataStore) can replace it behind
 * this same contract without touching the UI.
 */
interface OfflineQueue {
    fun enqueue(intent: PaymentIntent): PaymentIntent
    fun pending(): List<PaymentIntent>
    fun all(): List<PaymentIntent>
    fun findByReference(reference: String): PaymentIntent?
    fun update(intent: PaymentIntent)
}

class InMemoryOfflineQueue : OfflineQueue {
    private val items = linkedMapOf<String, PaymentIntent>()

    override fun enqueue(intent: PaymentIntent): PaymentIntent {
        val queued = intent.queued()
        items[queued.id] = queued
        return queued
    }

    override fun pending(): List<PaymentIntent> =
        items.values.filter {
            it.isPending
        }

    override fun all(): List<PaymentIntent> =
        items.values.sortedByDescending { it.createdAtMillis }

    override fun findByReference(reference: String): PaymentIntent? =
        items.values.firstOrNull { it.reference.equals(reference, ignoreCase = true) }

    override fun update(intent: PaymentIntent) {
        items[intent.id] = intent
    }
}
