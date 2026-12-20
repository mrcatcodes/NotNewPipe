// SPDX-License-Identifier: GPL-3.0-or-later
package org.schabi.newpipe.glass

import android.content.Context
import android.text.InputFilter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import org.schabi.newpipe.R
import org.schabi.newpipe.databinding.DialogEditTextBinding
import org.schabi.newpipe.extractor.stream.StreamInfo
import org.schabi.newpipe.extractor.stream.StreamInfoItem
import org.schabi.newpipe.extractor.stream.StreamType
import org.schabi.newpipe.player.Player
import org.schabi.newpipe.player.helper.PlayerHelper.getTimeString
import org.schabi.newpipe.player.helper.PlayerHolder
import org.schabi.newpipe.player.playqueue.SinglePlayQueue
import org.schabi.newpipe.util.NavigationHelper

/** One instance per open sheet. Dismiss the sheet when the owning view goes away. */
class MomentLibrary @JvmOverloads constructor(
    private val activity: AppCompatActivity,
    private val onJump: () -> Unit = {}
) {
    private val prefs = activity.getSharedPreferences("notnewpipe.moments", Context.MODE_PRIVATE)
    private var dialog: AlertDialog? = null

    fun dismiss() {
        dialog?.dismiss()
        dialog = null
    }

    fun show(info: StreamInfo?, player: Player?) {
        dismiss()
        val moments = Moment.select(prefs.all.values, info?.serviceId, info?.url)
        val builder = AlertDialog.Builder(activity)
            .setTitle(if (info == null) R.string.glass_my_moments else R.string.glass_moments)
            .setNegativeButton(R.string.close, null)
        if (moments.isEmpty()) {
            builder.setMessage(R.string.glass_none)
        } else {
            val labels = moments.map {
                val caption = it.note.ifBlank { it.title }
                val source = if (info == null && it.note.isNotBlank()) "\n${it.title}" else ""
                "${getTimeString(it.position)}  ·  $caption$source"
            }
            builder.setItems(labels.toTypedArray()) { _, index -> actions(moments[index], info, player) }
        }
        if (info != null && player != null && player.playbackTools.canMark(info)) {
            // Capture the tap, not the time at which the user finishes writing the note.
            val position = player.exoPlayer.currentPosition
            val moment = Moment(
                info.serviceId,
                info.url,
                info.name,
                info.streamType.name,
                position,
                System.currentTimeMillis()
            )
            builder.setPositiveButton(activity.getString(R.string.glass_here, getTimeString(position))) { _, _ ->
                edit(moments.firstOrNull { it.key == moment.key } ?: moment)
            }
        } else if (info != null && moments.isEmpty()) {
            builder.setMessage(R.string.glass_seekable)
        }
        dialog = builder.show()
    }

    private fun edit(moment: Moment) {
        val binding = DialogEditTextBinding.inflate(activity.layoutInflater)
        binding.dialogEditText.apply {
            filters = arrayOf(InputFilter.LengthFilter(120))
            setSingleLine(true)
            setHint(R.string.glass_label)
            setText(moment.note)
            setSelection(text?.length ?: 0)
        }
        val time = getTimeString(moment.position)
        dialog = AlertDialog.Builder(activity)
            .setTitle(activity.getString(R.string.glass_here, time))
            .setView(binding.root)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.glass_save) { _, _ ->
                val updated = moment.copy(note = binding.dialogEditText.text.toString().trim())
                prefs.edit { putString(updated.key, updated.encode()) }
                Toast.makeText(activity, activity.getString(R.string.glass_saved, time), Toast.LENGTH_SHORT).show()
            }
            .show()
    }

    private fun actions(moment: Moment, info: StreamInfo?, player: Player?) {
        val choices = arrayOf(
            activity.getString(R.string.glass_jump, getTimeString(moment.position)),
            activity.getString(R.string.rename),
            activity.getString(R.string.delete)
        )
        dialog = AlertDialog.Builder(activity)
            .setTitle(moment.note.ifBlank { moment.title })
            .setItems(choices) { _, index ->
                when (index) {
                    0 -> jump(moment, info, player)
                    1 -> edit(moment)
                    2 -> confirmDelete(moment, info, player)
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun confirmDelete(moment: Moment, info: StreamInfo?, player: Player?) {
        dialog = AlertDialog.Builder(activity)
            .setTitle(R.string.glass_delete)
            .setMessage(moment.note.ifBlank { moment.title })
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ ->
                prefs.edit { remove(moment.key) }
                show(info, player)
            }
            .show()
    }

    private fun jump(moment: Moment, info: StreamInfo?, player: Player?) {
        if (info != null && player != null && player.playbackTools.canMark(info)) {
            player.playbackTools.clearLoop()
            player.playbackTools.seekExact(moment.position)
            onJump()
            return
        }
        if (PlayerHolder.getInstance().seekToMoment(moment.service, moment.url, moment.position)) {
            NavigationHelper.expandMainPlayer(activity)
            return
        }

        val type = StreamType.values().firstOrNull { it.name == moment.type } ?: StreamType.VIDEO_STREAM
        val item = StreamInfoItem(moment.service, moment.url, moment.title, type)
        val queue = SinglePlayQueue(item)
        queue.setRecovery(0, moment.position)
        NavigationHelper.playOnMainPlayer(activity, queue)
    }
}
