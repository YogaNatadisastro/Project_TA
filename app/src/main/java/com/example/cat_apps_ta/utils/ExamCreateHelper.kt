package com.example.cat_apps_ta.utils

import android.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.ArrayAdapter
import android.widget.Toast
import com.example.cat_apps_ta.databinding.DialogAddExamBinding
import com.example.cat_apps_ta.di.model.exam.ExamRequest
import com.example.cat_apps_ta.di.model.module.ModulesItem
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

object ExamCreateHelper {

    fun showDialogExam (
        classroomId: Int,
        context: Context,
        resourceName: List<ModulesItem>,
        onSubmit: (ExamRequest) -> Unit
    ) {
        val bind = DialogAddExamBinding.inflate(LayoutInflater.from(context))

        val dialog = AlertDialog.Builder(context)
            .setView(bind.root)
            .setCancelable(false)
            .create()

        val quizTypes = listOf("multiple_choices", "true_false")
        val quizTypeAdapter = ArrayAdapter(
            bind.root.context,
            android.R.layout.simple_dropdown_item_1line,
            quizTypes
        )
        bind.quizTypeExamCreateBtn.setAdapter(quizTypeAdapter)
        bind.quizTypeExamCreateBtn.setOnClickListener { bind.quizTypeExamCreateBtn.showDropDown() }

        val resourceAdapter = ArrayAdapter(
            bind.root.context,
            android.R.layout.simple_dropdown_item_1line,
            resourceName.map { it.resourceName ?: "Unknown" }
        )
        bind.modulePickBtn.setAdapter(resourceAdapter)
        bind.modulePickBtn.setOnClickListener { bind.modulePickBtn.showDropDown() }


        bind.cancelBtn.setOnClickListener { dialog.dismiss() }
        bind.createExamsBtn.setOnClickListener {
            val title = bind.tvExamTitle.text?.toString()?.trim()
            val desc = bind.descriptionExam.text?.toString()?.trim()
            val module = bind.modulePickBtn.text?.toString()?.trim()
            val examType = bind.quizTypeExamCreateBtn.text?.toString()?.trim()
            val duration = bind.inputDuration.text?.toString()?.toIntOrNull() ?: 0
            val numQuestions = bind.numQuestions.text?.toString()?.toIntOrNull() ?: 0

            if (title.isNullOrEmpty() || desc.isNullOrEmpty() ||
                module.isNullOrEmpty() || examType.isNullOrEmpty()) {
                Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val selectedModule = resourceName.find { it.resourceName == module }
            if (selectedModule == null) {
                Toast.makeText(context, "Invalid module selected", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
            val now = LocalDateTime.now()
            val startTime = now.format(formatter)
            val endTime = now.plusMinutes(duration.toLong()).format(formatter)

            val examRequest = ExamRequest(
                classroomId = classroomId,
                title = title,
                description = desc,
                moduleId = selectedModule.id,
                quizType = examType,
                duration = duration,
                numQuestions = numQuestions,
                startTime = startTime,
                endTime = endTime
            )

            onSubmit(examRequest)
            dialog.dismiss()
        }
        dialog.show()
    }

}