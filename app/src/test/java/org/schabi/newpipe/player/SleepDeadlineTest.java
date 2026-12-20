// SPDX-License-Identifier: GPL-3.0-or-later
package org.schabi.newpipe.player;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class SleepDeadlineTest {
    private final SleepDeadline timer = new SleepDeadline();

    @Test
    public void firesOnceAtTheDeadline() {
        assertFalse(timer.consumeIfDue(1));
        timer.schedule(100, 5);
        assertEquals(300000, timer.remaining(100));
        assertFalse(timer.consumeIfDue(300099));
        assertTrue(timer.consumeIfDue(300100));
        assertEquals(0, timer.remaining(300101));
        assertFalse(timer.consumeIfDue(400101));
    }

    @Test
    public void firesAfterDeviceSleep() {
        timer.schedule(0, 15);
        assertTrue(timer.consumeIfDue(2_000_000L));
    }

    @Test
    public void canReplaceAndCancel() {
        timer.schedule(0, 15);
        timer.schedule(5000, 120);
        assertFalse(timer.consumeIfDue(900_000));
        assertEquals(6_305_000, timer.remaining(900_000));
        timer.cancel();
        assertEquals(0, timer.remaining(900_001));
        assertFalse(timer.consumeIfDue(9_000_000));
    }

    @Test
    public void rejectsInvalidMinutes() {
        assertThrows(IllegalArgumentException.class, () -> timer.schedule(0, -1));
        assertThrows(IllegalArgumentException.class, () -> timer.schedule(0, 241));
    }
}
