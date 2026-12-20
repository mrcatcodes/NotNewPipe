// SPDX-License-Identifier: GPL-3.0-or-later
package org.schabi.newpipe.player;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class PlaybackRetryTest {
    private final PlaybackRetry retry = new PlaybackRetry();
    private final Object item = new Object();

    @Test
    public void expiredSourceHasFiniteBackoff() {
        for (final long expected : new long[]{1000, 2000, 4000, 8000}) {
            assertEquals(expected, retry.nextDelayMs(item));
        }
        for (int i = 0; i < 1000; i++) {
            assertEquals(PlaybackRetry.STOP, retry.nextDelayMs(item));
        }
    }

    @Test
    public void changedQueueEntryHasItsOwnBudget() {
        retry.nextDelayMs(item);
        assertEquals(1000, retry.nextDelayMs(new Object()));
    }

    @Test
    public void stablePlaybackResetsBudget() {
        retry.nextDelayMs(item);
        retry.reset();
        assertEquals(1000, retry.nextDelayMs(item));
    }

    @Test
    public void emptyQueueCannotScheduleRetries() {
        assertEquals(PlaybackRetry.STOP, retry.nextDelayMs(null));
    }
}
