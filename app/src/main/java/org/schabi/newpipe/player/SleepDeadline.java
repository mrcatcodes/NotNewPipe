// SPDX-License-Identifier: GPL-3.0-or-later
package org.schabi.newpipe.player;

import java.util.concurrent.TimeUnit;

/** Uses elapsed real time so changing the wall clock does not extend the timer. */
final class SleepDeadline {
    private long deadline;

    void schedule(final long now, final int minutes) {
        if (minutes < 1 || minutes > 240) {
            throw new IllegalArgumentException("Choose 1 to 240 minutes");
        }
        deadline = now + TimeUnit.MINUTES.toMillis(minutes);
    }

    void cancel() {
        deadline = 0;
    }

    long remaining(final long now) {
        return Math.max(0, deadline - now);
    }

    boolean consumeIfDue(final long now) {
        if (deadline == 0 || now < deadline) {
            return false;
        }
        cancel();
        return true;
    }
}
