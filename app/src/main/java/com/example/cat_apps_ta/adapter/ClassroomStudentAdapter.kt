package com.example.cat_apps_ta.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.cat_apps_ta.di.model.student.classroom.StudentClassroomsItem
import com.example.cat_apps_ta.R

class ClassroomStudentAdapter (
    private var list: List<StudentClassroomsItem>,
    private val onDetailClick: (StudentClassroomsItem) -> Unit
) : RecyclerView.Adapter<ClassroomStudentAdapter.ViewHolder>(){

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.classroom_item_list, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        holder.bind(list[position])
        holder.itemView.findViewById<Button>(R.id.seeDetailClassroom).setOnClickListener {
            onDetailClick(list[position])
        }
    }

    override fun getItemCount() = list.size

    @SuppressLint("NotifyDataSetChanged")
    fun updateData(newList: List<StudentClassroomsItem>) {
        list = newList
        notifyDataSetChanged()
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleSubject: TextView = itemView.findViewById(R.id.tittleSubject)
        private val subjectDesc: TextView = itemView.findViewById(R.id.subjectDesc)

        fun bind(item: StudentClassroomsItem) {
            val className = item.classroom?.className ?: "-"
            val description = item.classroom?.description ?: "-"
            titleSubject.text = className
            subjectDesc.text = description

//            seeDetail.setOnClickListener {
//                val context = itemView.context
//                val intent = Intent(context, ClassroomStudentDetailPage::class.java)
//                context.startActivity(intent)
//            }
        }
    }
}