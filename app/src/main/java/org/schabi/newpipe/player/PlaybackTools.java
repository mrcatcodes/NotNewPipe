// SPDX-License-Identifier: GPL-3.0-or-later
package org.schabi.newpipe.player;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import androidx.annotation.Nullable;

import com.google.android.exoplayer2.ExoPlayer;
import com.google.android.exoplayer2.PlayerMessage;
import com.google.android.exoplayer2.SeekParameters;

import org.schabi.newpipe.extractor.stream.StreamInfo;
import org.schabi.newpipe.player.playqueue.PlayQueueItem;

/** Owned by the playback service. Never retain an Activity, Fragment or view here. */
public final class PlaybackTools {
    private final Player player;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final SleepDeadline sleep = new SleepDeadline();
    private final StudyLoop loop = new StudyLoop();
    private final Runnable checkTimer = this::onTick;
    @Nullable private PlayerMessage boundary;
    private long loopGeneration;

    PlaybackTools(final Player player) {
        this.player = player;
    }

    public void setTimer(final int minutes) {
        cancelTimer();
        sleep.schedule(SystemClock.elapsedRealtime(), minutes);
        onTick();
    }

    public void cancelTimer() {
        handler.removeCallbacks(checkTimer);
        sleep.cancel();
    }

    public long remainingMs() {
        return sleep.remaining(SystemClock.elapsedRealtime());
    }

    private void onTick() {
        if (sleep.consumeIfDue(SystemClock.elapsedRealtime())) {
            player.pause();
        } else {
            // Bound the delay after deep sleep without requesting an exact alarm or wake lock.
            handler.postDelayed(checkTimer, Math.min(remainingMs(), 15_000L));
        }
    }

    public boolean isCurrent(@Nullable final StreamInfo info) {
        if (info == null || player.isStopped()) {
            return false;
        }
        return player.getCurrentStreamInfo().filter(stream ->
                stream.getServiceId() == info.getServiceId()
                        && stream.getUrl().equals(info.getUrl())).isPresent();
    }

    public boolean canMark(@Nullable final StreamInfo info) {
        return isCurrent(info) && player.getCurrentItem() != null
                && player.getExoPlayer().isCurrentMediaItemSeekable()
                && !player.getExoPlayer().isCurrentMediaItemLive()
                && player.getExoPlayer().getDuration() > 0;
    }

    public long loopStart() {
        return loop.start();
    }

    public long loopEnd() {
        return loop.end();
    }

    public void clearLoop() {
        loopGeneration++;
        if (boundary != null) {
            boundary.cancel();
            boundary = null;
        }
        loop.clear();
    }

    void syncItem(@Nullable final PlayQueueItem item) {
        loop.sync(item);
        if (loop.end() == StudyLoop.UNSET && boundary != null) {
            clearLoop();
        }
    }

    public boolean markLoop(final StreamInfo info) {
        if (!canMark(info)) {
            return false;
        }
        final ExoPlayer exo = player.getExoPlayer();
        final PlayQueueItem item = player.getCurrentItem();
        if (!loop.mark(item, exo.getCurrentPosition(), exo.getDuration())) {
            return false;
        }
        if (loop.end() != StudyLoop.UNSET) {
            // Media-time delivery follows playback speed and buffering without polling.
            final long generation = loopGeneration;
            boundary = exo.createMessage((type, payload) -> {
                if (generation == loopGeneration && boundary != null
                        && item == player.getCurrentItem() && exo == player.getExoPlayer()
                        && !player.isStopped() && exo.getCurrentPosition() >= loop.end()) {
                    seekExact(loop.start());
                }
            }).setLooper(Looper.getMainLooper())
                    .setPosition(loop.end())
                    .setDeleteAfterDelivery(false)
                    .send();
            seekExact(loop.start());
        }
        return true;
    }

    public void seekExact(final long position) {
        final ExoPlayer exo = player.getExoPlayer();
        final SeekParameters previous = exo.getSeekParameters();
        exo.setSeekParameters(SeekParameters.EXACT);
        try {
            player.seekTo(position);
        } finally {
            exo.setSeekParameters(previous);
        }
    }
}
