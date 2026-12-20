// SPDX-License-Identifier: GPL-3.0-or-later
package org.schabi.newpipe.glass

import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import org.schabi.newpipe.R
import org.schabi.newpipe.databinding.GlassPlaybackBarBinding
import org.schabi.newpipe.extractor.stream.StreamInfo
import org.schabi.newpipe.player.Player
import org.schabi.newpipe.player.helper.PlayerHelper.getTimeString

/** Bound to a detail view, while the actual timer and loop live in the playback service. */
class GlassControls(
    private val activity: AppCompatActivity,
    private val binding: GlassPlaybackBarBinding,
    private val player: () -> Player?,
    private val info: () -> StreamInfo?
) : DefaultLifecycleObserver {
    private val moments = MomentLibrary(activity) { update() }
    private var timer: AlertDialog? = null
    private val refresh = Runnable { update() }
    private var resumed = false

    init {
        binding.moments.setOnClickListener { moments.show(info(), player()) }
        binding.loop.setOnClickListener { mark() }
        binding.loop.setOnLongClickListener {
            val tools = player()?.playbackTools ?: return@setOnLongClickListener false
            if (tools.loopStart() < 0) return@setOnLongClickListener false
            tools.clearLoop()
            message(R.string.glass_clear_loop)
            update()
            true
        }
        binding.sleep.setOnClickListener { showTimer() }
    }

    override fun onResume(owner: LifecycleOwner) {
        resumed = true
        update()
    }

    override fun onPause(owner: LifecycleOwner) {
        resumed = false
        binding.root.removeCallbacks(refresh)
    }

    override fun onDestroy(owner: LifecycleOwner) {
        binding.root.removeCallbacks(refresh)
        moments.dismiss()
        timer?.dismiss()
    }

    fun update() {
        if (!resumed) return
        binding.root.removeCallbacks(refresh)
        val tools = player()?.playbackTools
        val loopText = when {
            tools == null || !tools.isCurrent(info()) || tools.loopStart() < 0 -> R.string.glass_loop
            tools.loopEnd() < 0 -> R.string.glass_start_b
            else -> R.string.glass_stop_loop
        }
        binding.loop.setText(loopText)
        val remaining = tools?.remainingMs() ?: 0L
        if (remaining > 0) {
            binding.sleep.text = getTimeString(remaining + 999)
            binding.sleep.contentDescription = activity.getString(R.string.glass_timer_left, binding.sleep.text)
            binding.root.postDelayed(refresh, 1000L)
        } else {
            binding.sleep.setText(R.string.glass_timer)
            binding.sleep.contentDescription = null
        }
    }

    private fun mark() {
        val tools = player()?.playbackTools
        val stream = info()
        when {
            stream == null || tools == null || !tools.canMark(stream) -> message(R.string.glass_seekable)

            tools.loopEnd() >= 0 -> {
                tools.clearLoop()
                message(R.string.glass_clear_loop)
            }

            !tools.markLoop(stream) -> message(R.string.glass_invalid_loop)

            tools.loopEnd() < 0 -> message(R.string.glass_start_a, getTimeString(tools.loopStart()))

            else -> message(R.string.glass_range, getTimeString(tools.loopStart()), getTimeString(tools.loopEnd()))
        }
        update()
    }

    private fun showTimer() {
        val current = player()
        if (current == null || current.isStopped) {
            message(R.string.glass_start_player)
            return
        }
        val tools = current.playbackTools
        val minutes = intArrayOf(5, 15, 30, 45, 60, 90, 120)
        val options = minutes.map { activity.getString(R.string.glass_minutes, it) }.toTypedArray()
        val builder = AlertDialog.Builder(activity)
            .setTitle(R.string.glass_timer)
            .setItems(options) { _, index ->
                if (current === player() && !current.isStopped) {
                    tools.setTimer(minutes[index])
                    message(R.string.glass_timer_on, minutes[index])
                    update()
                } else {
                    message(R.string.glass_start_player)
                }
            }
            .setNegativeButton(R.string.cancel, null)
        if (tools.remainingMs() > 0) {
            builder.setTitle(activity.getString(R.string.glass_timer_left, getTimeString(tools.remainingMs())))
                .setNeutralButton(R.string.glass_cancel_timer) { _, _ ->
                    tools.cancelTimer()
                    message(R.string.glass_timer_off)
                    update()
                }
        }
        timer = builder.show()
    }

    private fun message(res: Int, vararg args: Any) {
        Toast.makeText(activity, activity.getString(res, *args), Toast.LENGTH_LONG).show()
    }
}
