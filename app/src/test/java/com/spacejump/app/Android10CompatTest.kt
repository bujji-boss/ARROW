package com.spacejump.app

import android.content.Context
import android.os.Build
import com.spacejump.app.phone.DisplayCompat
import com.spacejump.app.service.AccessRecord
import com.spacejump.app.service.OffReason
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [29])
class Android10CompatTest {
    private val context: Context = RuntimeEnvironment.getApplication()

    @Test fun api29DisplayHasRealPositiveBounds() {
        assertEquals(29, Build.VERSION.SDK_INT)
        val area = DisplayCompat.area(context)
        assertTrue(area.bounds.width() > 0)
        assertTrue(area.bounds.height() > 0)
        assertEquals(0, area.bounds.left)
        assertEquals(0, area.bounds.top)
        assertTrue(area.top >= 0)
        assertTrue(area.bottom >= 0)
    }

    @Test fun exitHistoryDoesNotCrashWhenUnavailable() {
        assertTrue(AccessRecord.exits(context).isEmpty())
        assertFalse(AccessRecord.brokeJustNow(context))
    }

    @Test fun failSafeRecordStillExplainsErrors() {
        AccessRecord.connected(context)
        AccessRecord.selfOff(context, OffReason.SelfOffWhy.ERROR, "")
        assertEquals("turned off after an error", AccessRecord.explain(context)?.kind)
    }
}
