package com.spacejump.app

import com.spacejump.app.service.OffReason
import org.junit.Assert.*
import org.junit.Test

class Android10LegacySafetyTest {
    @Test fun freshInstallOrUpdateIsNotAnError() {
        assertFalse(OffReason.uncleanLegacyRestart(0, 0, 0, 10))
        assertFalse(OffReason.uncleanLegacyRestart(10, 0, 0, 20))
    }

    @Test fun explicitlyStoppedOrCleanlyUnboundIsNotAnError() {
        assertFalse(OffReason.uncleanLegacyRestart(20, 21, 0, 10))
        assertFalse(OffReason.uncleanLegacyRestart(20, 0, 21, 10))
    }

    @Test fun uncleanLegacyRestartFailsClosed() {
        assertTrue(OffReason.uncleanLegacyRestart(20, 19, 18, 10))
    }
}
