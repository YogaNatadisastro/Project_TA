package com.example.cat_apps_ta.utils

import android.content.Context
import android.view.LayoutInflater
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.example.cat_apps_ta.databinding.DialogAddClassroomBinding
import com.example.cat_apps_ta.di.model.classroom.teacher.create.ClassroomRequest
import com.example.cat_apps_ta.di.model.subject.SubjectResponseItem

object ClassroomCreateHelper {

    fun showCreateClassroom (
        userId: Int,
        context: Context,
        subjectName: List<SubjectResponseItem>,
        onCreate: (ClassroomRequest) -> Unit
    ) {
        val bind = DialogAddClassroomBinding.inflate(LayoutInflater.from(context))

        val dialog = AlertDialog.Builder(context)
            .setView(bind.root)
            .setCancelable(false)
            .create()

        val subjectNames = ArrayAdapter(
            bind.root.context,
            android.R.layout.simple_dropdown_item_1line,
            subjectName.map { it.subjectName ?: "Unknown"}
        )
        bind.subjectBtn.setAdapter(subjectNames)

        var selectedSubjectId: Int? = null

        bind.subjectBtn.setOnItemClickListener { _, _, position, _ ->
            selectedSubjectId = subjectName[position].id
        }

        bind.subjectBtn.setOnClickListener { bind.subjectBtn.showDropDown() }

        bind.cancelBtn.setOnClickListener { dialog.dismiss() }
        bind.createCourseBtn.setOnClickListener {
            val className = bind.courseName.text?.toString()?.trim()
            val classDesc = bind.descriptionCourse.text?.toString()?.trim()
            val enrollKey = bind.enrollKey.text?.toString()?.trim()

            if (className.isNullOrEmpty() || classDesc.isNullOrEmpty() ||
                enrollKey.isNullOrEmpty() || selectedSubjectId == null) {
                Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val createRequest = ClassroomRequest(
                userId = userId,
                className = className,
                description = classDesc,
                enrollKey = enrollKey,
                subjectId = selectedSubjectId!!
            )

            onCreate(createRequest)
            dialog.dismiss()
        }
        dialog.show()
    }
}