package com.example.mindcare

import android.content.res.ColorStateList
import android.text.format.DateUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.mindcare.data.JournalEntry

class JournalAdapter : ListAdapter<JournalEntry, JournalAdapter.JournalViewHolder>(JournalDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JournalViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_journal_entry, parent, false)
        return JournalViewHolder(view)
    }

    override fun onBindViewHolder(holder: JournalViewHolder, position: Int) {
        val entry = getItem(position)
        holder.bind(entry)
    }

    class JournalViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvDate: TextView = itemView.findViewById(R.id.tvItemDate)
        private val tvMood: TextView = itemView.findViewById(R.id.tvItemMood)
        private val tvNote: TextView = itemView.findViewById(R.id.tvItemNote)
        private val vMoodIndicator: View = itemView.findViewById(R.id.vMoodIndicator)

        fun bind(entry: JournalEntry) {
            val relativeTime = DateUtils.getRelativeTimeSpanString(
                entry.date,
                System.currentTimeMillis(),
                DateUtils.MINUTE_IN_MILLIS,
                DateUtils.FORMAT_ABBREV_RELATIVE
            )
            tvDate.text = relativeTime
            
            tvMood.text = entry.mood
            tvNote.text = entry.note

            val moodColorRes = when (entry.mood.lowercase()) {
                "excellent", "great" -> R.color.mood_5
                "good" -> R.color.mood_4
                "neutral" -> R.color.mood_3
                "bad" -> R.color.mood_2
                "terrible", "anxious", "awful" -> R.color.mood_1
                else -> R.color.lavender_primary
            }

            val color = ContextCompat.getColor(itemView.context, moodColorRes)
            vMoodIndicator.backgroundTintList = ColorStateList.valueOf(color)
        }
    }

    class JournalDiffCallback : DiffUtil.ItemCallback<JournalEntry>() {
        override fun areItemsTheSame(oldItem: JournalEntry, newItem: JournalEntry): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: JournalEntry, newItem: JournalEntry): Boolean {
            return oldItem == newItem
        }
    }
}
