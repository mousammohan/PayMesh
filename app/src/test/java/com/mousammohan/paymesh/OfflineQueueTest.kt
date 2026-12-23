package com.mousammohan.paymesh

import com.mousammohan.paymesh.domain.Money
import com.mousammohan.paymesh.domain.PaymentIntent
import com.mousammohan.paymesh.domain.PaymentStatus
import com.mousammohan.paymesh.queue.InMemoryOfflineQueue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineQueueTest {

    @Test fun enqueueQueuesAndFindsByReference() {
        val queue = InMemoryOfflineQueue()
        val saved = queue.enqueue(
            PaymentIntent(payee = "9876543210", amount = Money.ofRupees(250))
        )
        assertEquals(PaymentStatus.QUEUED, saved.status)
        assertEquals(saved, queue.findByReference(saved.reference.lowercase()))
        assertEquals(1, queue.pending().size)
    }


    @Test fun moneyParsingRejectsGarbage() {
        assertEquals(null, Money.parse("abc"))
        assertEquals(100L, Money.parse("1")?.paise)
    }
}
