package com.mousammohan.paymesh

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.mousammohan.paymesh.data.PayMeshRepository
import com.mousammohan.paymesh.domain.*
import com.mousammohan.paymesh.sms.SmsIngestion
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.IOException

class StoreRaceTest {
    @get:Rule val folder = TemporaryFolder()

    private fun runStore(block: suspend (PayMeshRepository) -> Unit) = runBlocking {
        val job = SupervisorJob()
        val storage = PreferenceDataStoreFactory.create(scope = CoroutineScope(job + Dispatchers.IO)) {
            File(folder.root, "test.preferences_pb")
        }
        // Exercise the real DataStore transaction boundaries without requiring Android Keystore.
        try { block(PayMeshRepository(storage, { it }, { it })) }
        finally { job.cancelAndJoin() }
    }

    private fun draft() = PaymentIntent(payee = "9876543210",amount=Money.ofRupees(50))

    @Test fun incomingNeedsConsentAndCannotProveSettlement() = runStore { repo ->
        val body = "Rs 50 debited to 9876543210 RRN 612345678901"
        val payment = draft().copy(bankName = "HDFC Bank")
        val row = repo.begin(payment)!!
        repo.handoff(row.id, true, true)
        val time = repo.currentIntents().single().updatedAtMillis
        suspend fun receive(sender: String, message: String = body, sent: Long = time) =
            SmsIngestion.incoming(repo, row.id, sender, message, sent)
        assertNull(receive("VM-SBIINB"))
        assertNull(receive("AD-HDFCBK-P"))
        assertNull(receive("AD-HDFCBK", sent = time - 1))
        assertNull(receive("AD-HDFCBK", body.replace("9876543210", "8765432109")))
        assertNull(receive("AD-HDFCBK", body.replace("Rs 50", "Rs 51")))
        assertNull(receive("AD-HDFCBK", body + " OTP"))
        assertEquals(row.id, repo.smsWindowIntentId())
        val result = receive("AD-HDFCBK")!!
        assertTrue(result.receivedSmsMatch)
        assertEquals(PaymentStatus.MESSAGE_MATCHED, result.displayStatus)
        assertNull(repo.smsWindowIntentId())
        val second = repo.begin(draft().copy(bankName = "HDFC Bank"))!!
        repo.handoff(second.id, true, true)
        assertNull(SmsIngestion.incoming(repo, second.id, "AD-HDFCBK", body, System.currentTimeMillis()))
        repo.stopMatching(second.id)
        assertNull(SmsIngestion.incoming(repo, second.id, "AD-HDFCBK",
            body.replace("8901", "8902"), System.currentTimeMillis()))
        assertTrue(repo.currentIntents().first { it.id == second.id }.isPending)
    }

    @Test fun noConsentNeverOpensWindow() = runStore { repo ->
        val row = repo.begin(draft().copy(bankName = "HDFC Bank"))!!
        repo.handoff(row.id, true, false)
        assertNull(repo.smsWindowIntentId())
        assertNull(SmsIngestion.incoming(repo, row.id, "AD-HDFCBK",
            "Rs 50 debited to 9876543210 RRN 612345678901", System.currentTimeMillis()))
    }

    @Test fun concurrentSettings() = runStore { repo ->
        coroutineScope {
            repeat(20) { launch(Dispatchers.Default) { repo.updateSettings { it.copy(launchCount=it.launchCount+1) } } }
        }
        assertEquals(20,repo.currentSettings().launchCount)
    }

    @Test fun oneSessionAndOneWinner() = runStore { repo ->
        val row = coroutineScope {
            List(8) { async(Dispatchers.Default) { repo.begin(draft()) } }.awaitAll().filterNotNull().single()
        }
        assertNull(repo.smsWindowIntentId())
        repo.handoff(row.id,true,true)
        repo.finish("unrelated") { it.cancelled() }
        assertEquals(row.id,repo.smsWindowIntentId())
        val text = "Rs 50 debited to 9876543210 RRN 612345678901"
        val matches = coroutineScope {
            List(8) { async(Dispatchers.Default) { SmsIngestion.match(repo,row.id,"AD-HDFCBK",text) } }
                .awaitAll().filterNotNull()
        }
        assertEquals(PaymentStatus.MESSAGE_MATCHED,matches.single().status)
        assertNull(repo.smsWindowIntentId())
        assertNull(repo.finish(row.id) { it.cancelled() })
        val second = repo.begin(draft())!!
        repo.handoff(second.id,true,true)
        assertNull(SmsIngestion.match(repo,second.id,"AD-HDFCBK",text))
        assertEquals(2,repo.currentIntents().size)
    }

    @Test fun handoffFailure() = runStore { repo ->
        val row = repo.begin(draft())!!
        repo.handoff(row.id,false,true)
        assertNull(repo.smsWindowIntentId())
        assertEquals(PaymentStatus.NEEDS_REVIEW, repo.currentIntents().single().status)
    }

    @Test fun writeFailureRollsBack() = runBlocking {
        val job = SupervisorJob()
        val storage = PreferenceDataStoreFactory.create(scope=CoroutineScope(job + Dispatchers.IO)) {
            File(folder.root, "error.preferences_pb")
        }
        val key = stringPreferencesKey("history_enc_v1")
        val original = """{"schema":1,"intents":[]}"""
        try {
            storage.edit { it[key] = original }
            for (repo in listOf(PayMeshRepository(storage,{null},{it}),
                    PayMeshRepository(storage,{it},{throw IOException("key missing")}))) {
                try { repo.begin(draft()); fail("Expected storage error") } catch (_: IOException) {}
            }
            storage.edit { assertEquals(original,it[key]) }
        } finally { job.cancelAndJoin() }
        Unit
    }
}
