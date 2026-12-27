package com.spacejump.app.ui

/**
 * Guesses when the phone's own island is busy with a song or a call, so ARROW's island moves
 * below it. Apps can't see that island itself; Android only tells them that something plays and
 * whether a call is on. ARROW's own voice also plays, so it never counts. A change must hold
 * for [STEADY] checks in a row, so a short sound doesn't make the island jump.
 */
class PhoneIsland {
    companion object {
        const val STEADY = 2
    }

    /** True while ARROW's island should sit below the phone's own island. */
    var busy = false
        private set
    private var streak = 0

    /**
     * One check, about once a second. [mediaPlaying]: another app plays music or video (not
     * speech); [inCall]: a phone or internet call is on; [weSpeak]: ARROW itself is talking.
     * Returns true when [busy] changed.
     */
    fun check(mediaPlaying: Boolean, inCall: Boolean, weSpeak: Boolean): Boolean {
        val now = inCall || (mediaPlaying && !weSpeak)
        if (now == busy) {
            streak = 0
            return false
        }
        streak++
        if (streak < STEADY) return false
        streak = 0
        busy = now
        return true
    }
}
