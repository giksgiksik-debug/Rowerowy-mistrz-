package pl.rowerowymistrz.app

import org.junit.Test
import org.junit.Assert.*
import kotlinx.coroutines.flow.MutableStateFlow
import pl.rowerowymistrz.app.domain.education.*

internal class TestShop : android.app.Application(), Store {
    override val state = MutableStateFlow(Access(true))
    override fun refresh() {}
    override fun buy() = error("No real purchases in tests")
    override fun close() {}
}

class AccessTest {
    @Test fun catalogueAndChapters() {
        val free = Access()
        val full = Access(true)
        assertEquals(120,Access.total)
        assertEquals(Access.total / 5,Access.available)
        assertEquals(12,RoadSignLearningCatalog.signs.count { free.sign(it.code) })
        assertTrue(RoadSignLearningCatalog.signs.all { full.sign(it.code) })
        assertEquals(3,free.poses.size)
        assertEquals(9,full.poses.size)
        GameCourseCatalog.chapters.forEach { ch ->
            assertEquals(ch.order == 1,free.chapter(ch.order))
            ch.stages.forEach {
                assertEquals(ch.order == 1,free.stage(it.id))
                assertTrue(full.stage(it.id))
            }
        }
        assertFalse(free.stage("unknown"))
        assertTrue(free.sign("B-20"))
        assertFalse(free.sign("B-9"))
    }

    @Test fun grantOnlyAfterSignaturePaymentAndAcknowledgement() {
        for (verified in listOf(false,true)) for (paid in listOf(false,true))
            for (pending in listOf(false,true)) for (ack in listOf(false,true)) {
                val status = receipt(verified,paid,pending,ack)
                assertEquals(verified && paid && !pending && ack,reconcile(false,status))
            }
        assertTrue(reconcile(true,null))
        assertFalse(reconcile(false,null))
        assertFalse(reconcile(true,Receipt.ABSENT))
        assertFalse(reconcile(true,Receipt.INVALID))
    }
}
