package com.example.cat_apps_ta.adapter

import android.annotation.SuppressLint
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.cat_apps_ta.di.model.classroom.teacher.ClassroomsItem
import com.example.cat_apps_ta.R

class TeacherClassroomAdapter (
    private var list: List<ClassroomsItem>,
    private val classroomDetails: (Int) -> Unit ) :
    RecyclerView.Adapter<TeacherClassroomAdapter.ViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.classroom_item_list, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(list[position])
    }

    override fun getItemCount(): Int = list.size.takeIf { it > 0 } ?: 0

    @SuppressLint("NotifyDataSetChanged")
    fun updateData(newList: List<ClassroomsItem>) {
        list = newList
        notifyDataSetChanged()
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleSubject: TextView = itemView.findViewById(R.id.tittleSubject)
        private val subjectDesc: TextView = itemView.findViewById(R.id.subjectDesc)
        private val seeDetail: TextView = itemView.findViewById(R.id.seeDetailClassroom)

        fun bind(item: ClassroomsItem) {
            val classroomName = item.className?: "-"
            val desc = item.description?: "-"
            titleSubject.text = classroomName
            subjectDesc.text = desc

            seeDetail.setOnClickListener {
                Log.d("TeacherClassroomAdapter", "Clicked seeDetail for item id: ${item.id}")
                item.id?.let { id ->
                    classroomDetails(id)
                }
            }
        }
    }
}