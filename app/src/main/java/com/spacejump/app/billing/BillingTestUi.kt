package com.spacejump.app.billing

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.spacejump.app.BuildConfig

/** Local demonstration only. No payment SDK, payment URI, bank data, or network access. */
internal object BillingTestUi {
    fun show(activity: AppCompatActivity) {
        check(BuildConfig.BILLING_TEST)
        val prefs = activity.getSharedPreferences("arrow_demo_plans_only", Context.MODE_PRIVATE)
        val current = BillingTestPlans.current(
            prefs.getString("sku", null), prefs.getLong("expires", 0L), System.currentTimeMillis()
        )
        val active = current?.let {
            "${it.name} — simulated until " + java.text.DateFormat.getDateTimeInstance().format(java.util.Date(prefs.getLong("expires", 0L)))
        } ?: "ARROW Basic — ₹0"
        val labels = arrayOf("ARROW Basic • Free", *BillingTestPlans.passes.map { it.label }.toTypedArray())
        MaterialAlertDialogBuilder(activity)
            .setTitle("ARROW Plans — TEST MODE")
            .setItems(labels) { _, index ->
                if (index == 0) {
                    prefs.edit().clear().apply()
                    show(activity)
                } else {
                    val pass = BillingTestPlans.passes[index - 1]
                    MaterialAlertDialogBuilder(activity)
                        .setTitle(pass.label)
                        .setMessage("Simulate a one-time payment and ${pass.days}-day pass. No money is collected. No actual cloud quota, AI model, or feature access changes. No automatic renewal.")
                        .setNegativeButton("Cancel") { _, _ -> show(activity) }
                        .setPositiveButton("Simulate success") { _, _ ->
                            prefs.edit().putString("sku", pass.sku)
                                .putLong("expires", pass.expiry(System.currentTimeMillis())).apply()
                            MaterialAlertDialogBuilder(activity)
                                .setTitle("TEST payment successful")
                                .setMessage("${pass.name} • ${pass.days} days\n₹${pass.paise / 100} simulated. Actual amount charged: ₹0.")
                                .setPositiveButton("OK") { _, _ -> show(activity) }.show()
                        }.show()
                }
            }
            .setNeutralButton("Test status") { _, _ ->
                MaterialAlertDialogBuilder(activity).setTitle("TEST account")
                    .setMessage("$active\n\nBasic: existing public AI quota and supported phone actions.\nPlus / Pro: paid-plan placeholders; real benefits and capacity not enabled. This is not a real purchase or activation.")
                    .setPositiveButton("Back") { _, _ -> show(activity) }.show()
            }
            .setNegativeButton("Close", null).show()
    }
}
