package com.spacejump.app.billing

/** Developer-only plan preview. Does not confer any online entitlement or collect a payment. */
internal object BillingTestPlans {
    private const val DAY = 86_400_000L
    data class Pass(val sku: String, val name: String, val days: Int, val paise: Int) {
        val label: String get() = "$name • ₹${paise / 100} / $days days"
        fun expiry(now: Long): Long = Math.addExact(now, days * DAY)
    }
    val passes = listOf(
        Pass("plus15", "ARROW Plus", 15, 1500),
        Pass("plus30", "ARROW Plus", 30, 3000),
        Pass("pro15", "ARROW Pro", 15, 3000),
        Pass("pro30", "ARROW Pro", 30, 6000)
    )
    fun current(sku: String?, expires: Long, now: Long): Pass? =
        passes.find { it.sku == sku }?.takeIf { expires > now }
}
