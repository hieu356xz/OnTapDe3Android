package com.example.ontapde3

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

class WorkAdapter(
    private val onWorkCheckedChange: (Work) -> Unit
) : ListAdapter<Work, WorkAdapter.WorkHolder>(ItemDiffCallback()) {
    class WorkHolder(view: View): RecyclerView.ViewHolder(view) {
        val tv_name = view.findViewById<TextView>(R.id.tv_name)
        val tv_deadline = view.findViewById<TextView>(R.id.tv_deadline)
        val tv_description = view.findViewById<TextView>(R.id.tv_description)
        val cb_completed = view.findViewById<CheckBox>(R.id.cb_completed)
        val bt_complete = view.findViewById<Button>(R.id.bt_complete)

        fun bind(work: Work, onWorkCheckedChange: (Work) -> Unit) {
            tv_name.text = work.name
            tv_description.text = work.description
            tv_deadline.text = "Hạn chót: " + work.endDate
            cb_completed.isChecked = work.completed

            bt_complete.setOnClickListener {
                val updatedWork = work.copy(completed = cb_completed.isChecked)
                onWorkCheckedChange(updatedWork)
            }
        }
    }

    class ItemDiffCallback: DiffUtil.ItemCallback<Work>() {
        override fun areItemsTheSame(oldItem: Work, newItem: Work): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Work, newItem: Work): Boolean {
            return oldItem == newItem
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): WorkHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.work_item, parent, false)
        return WorkHolder(view)
    }

    override fun onBindViewHolder(holder: WorkHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item, onWorkCheckedChange)
    }
}