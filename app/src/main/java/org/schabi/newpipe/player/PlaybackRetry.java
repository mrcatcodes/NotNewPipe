// SPDX-License-Identifier: GPL-3.0-or-later
package org.schabi.newpipe.player;

/** Main-thread retry budget. Recreating the media source must not reset this budget. */
final class PlaybackRetry {
    static final long STOP = -1;
    static final long STABLE_PLAYBACK_MS = 30_000;
    private static final int MAX_RETRIES = 4;
    private Object item;
    private int failures;

    long nextDelayMs(final Object failedItem) {
        if (failedItem == null) {
            return STOP;
        }
        // Queue entries are retained across source reloads, even when metadata is cleared.
        if (failedItem != item) {
            reset();
            item = failedItem;
        }
        if (failures >= MAX_RETRIES) {
            return STOP;
        }
        final long delay = 1000L << failures;
        failures++;
        return delay;
    }

    void reset() {
        failures = 0;
        item = null;
    }
}
