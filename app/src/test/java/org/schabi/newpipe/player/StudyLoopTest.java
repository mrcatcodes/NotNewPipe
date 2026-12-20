// SPDX-License-Identifier: GPL-3.0-or-later
package org.schabi.newpipe.player;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class StudyLoopTest {
    private final StudyLoop loop = new StudyLoop();
    private final Object item = new Object();

    @Test
    public void invalidBoundaryKeepsFirstPoint() {
        assertTrue(loop.mark(item, 3200, 8000));
        assertFalse(loop.mark(item, 2100, 8000));
        assertFalse(loop.mark(item, 4199, 8000));
        assertFalse(loop.mark(item, 8000, 8000));
        assertEquals(3200, loop.start());
        assertEquals(StudyLoop.UNSET, loop.end());
        assertTrue(loop.mark(item, 4200, 8000));
        assertEquals(4200, loop.end());
    }

    @Test
    public void cannotSetLoopOnUnusableTimeRanges() {
        assertFalse(loop.mark(null, 0, 5000));
        assertFalse(loop.mark(item, -1, 5000));
        assertFalse(loop.mark(item, 0, -1));
        assertFalse(loop.mark(item, 4999, 5000));
        assertFalse(loop.mark(item, 0, 1000));
        assertEquals(StudyLoop.UNSET, loop.start());
    }

    @Test
    public void loopCannotLeakToNextTrack() {
        assertTrue(loop.mark(item, 0, 10000));
        assertTrue(loop.mark(item, 9000, 10000));
        loop.sync(item);
        assertEquals(0, loop.start());
        assertEquals(9000, loop.end());
        loop.sync(new Object());
        assertEquals(StudyLoop.UNSET, loop.start());
        assertEquals(StudyLoop.UNSET, loop.end());
    }

    @Test
    public void canClearAndRestart() {
        assertTrue(loop.mark(item, 0, 5000));
        assertTrue(loop.mark(item, 2000, 5000));
        assertFalse(loop.mark(item, 3000, 5000));
        loop.clear();
        assertTrue(loop.mark(item, 3000, 5000));
        assertEquals(3000, loop.start());
        assertEquals(StudyLoop.UNSET, loop.end());
    }
}
