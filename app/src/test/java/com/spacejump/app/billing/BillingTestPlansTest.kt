package com.spacejump.app.billing

import org.junit.Assert.*
import org.junit.Test

class BillingTestPlansTest {
    @Test fun pricesAndTerms() {
        assertEquals(listOf(1500, 3000, 3000, 6000), BillingTestPlans.passes.map { it.paise })
        assertEquals(listOf(15, 30, 15, 30), BillingTestPlans.passes.map { it.days })
        assertEquals(4, BillingTestPlans.passes.map { it.sku }.distinct().size)
    }
    @Test fun expiryUsesExactDays() {
        val now = 12_345L
        for (p in BillingTestPlans.passes) assertEquals(now + p.days * 86_400_000L, p.expiry(now))
    }
    @Test fun expiredAndUnknownStayBasic() {
        assertNull(BillingTestPlans.current("pro15", 100, 100))
        assertNull(BillingTestPlans.current("bogus", 200, 100))
        assertNull(BillingTestPlans.current(null, 200, 100))
    }
    @Test fun currentPassIdentified() {
        assertEquals("pro30", BillingTestPlans.current("pro30", 101, 100)?.sku)
    }
}
