// SPDX-License-Identifier: GPL-3.0-or-later
package org.schabi.newpipe.player;

/** A pending start or a complete interval, tied to a single entry in the queue. */
final class StudyLoop {
    static final long UNSET = -1;
    private Object owner;
    private long start = UNSET;
    private long end = UNSET;

    void sync(final Object item) {
        if (owner != item) {
            clear();
        }
    }

    void clear() {
        owner = null;
        start = UNSET;
        end = UNSET;
    }

    boolean mark(final Object item, final long position, final long duration) {
        sync(item);
        if (item == null || position < 0 || position >= duration || end != UNSET) {
            return false;
        }
        if (start == UNSET) {
            if (duration - position <= 1000) {
                return false;
            }
            owner = item;
            start = position;
        } else if (position - start >= 1000) {
            end = position;
        } else {
            return false;
        }
        return true;
    }

    long start() {
        return start;
    }

    long end() {
        return end;
    }
}
