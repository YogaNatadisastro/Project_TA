package com.example.cat_apps_ta.utils

import android.app.AlertDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.ArrayAdapter
import com.example.cat_apps_ta.databinding.DialogGenerateQuestionsBinding
import com.example.cat_apps_ta.di.model.question.QuestionGeneratedRequest

object GenerateQuestionHelper {

    fun showDialogGenerate (
        context: Context,
        resourceName: List<String>,
        moduleId: Int,
        classroomId: Int,
        onSubmit: (QuestionGeneratedRequest) -> Unit
    ) {
        val bind = DialogGenerateQuestionsBinding.inflate(LayoutInflater.from(context))

        //quiz type
        val quizTypes = listOf("multiple_choices", "true_false")
        val quizTypeAdapter = ArrayAdapter(
            bind.root.context,
            android.R.layout.simple_dropdown_item_1line,
            quizTypes
        )
        bind.quizTypeExamBtn.setAdapter(quizTypeAdapter)
        bind.quizTypeExamBtn.setOnClickListener { bind.quizTypeExamBtn.showDropDown() }

        //level soal
        val levels = listOf("C1", "C2")
        val levelAdapter = ArrayAdapter(
            bind.root.context,
            android.R.layout.simple_dropdown_item_1line,
            levels
        )
        bind.levelQuestionBtn.setAdapter(levelAdapter)
        bind.levelQuestionBtn.setOnClickListener { bind.levelQuestionBtn.showDropDown() }

        // resource name
        val resourceAdapter = ArrayAdapter(
            bind.root.context,
            android.R.layout.simple_dropdown_item_1line,
            resourceName.toMutableList()
        )
        bind.resourceListBtn.setAdapter(resourceAdapter)
        bind.resourceListBtn.setOnClickListener { bind.resourceListBtn.showDropDown() }

        // dialog
        val dialog = AlertDialog.Builder(context)
            .setView(bind.root)
            .setCancelable(false)
            .create()

        bind.cancelGenerateBtn.setOnClickListener { dialog.dismiss() }

        bind.generateQuestionsBtn.setOnClickListener {
            val quizType = bind.quizTypeExamBtn.text?.toString()?.trim()
            val resource = bind.resourceListBtn.text?.toString()?.trim()
            val level = bind.levelQuestionBtn.text?.toString()?.trim()
            val numQuestions = bind.reqQuestionGenerate.text?.toString()?.toIntOrNull()
            val contextQuestion = bind.contextQuestion.text?.toString()?.trim()

            var hashError = false
            if (quizType.isNullOrEmpty()) {
                bind.quizTypeExamBtn.error = "Required"
                hashError = true
            }
            if (resource.isNullOrEmpty()) {
                bind.resourceListBtn.error = "Required"
                hashError = true
            }
            if (level.isNullOrEmpty()) {
                bind.levelQuestionBtn.error = "Required"
                hashError = true
            }
            if (numQuestions == null) {
                bind.reqQuestionGenerate.error = "Enter a number"
                hashError = true
            }
            if (contextQuestion.isNullOrEmpty()) {
                bind.contextQuestion.error = "Required"
                hashError = true
            }

            if (hashError) return@setOnClickListener

            val request = QuestionGeneratedRequest(
                quizType = quizType,
                moduleId = moduleId,
                classroomId = classroomId,
                level = level,
                numQuestions = numQuestions,
                context = contextQuestion
            )

            onSubmit(request)
            dialog.dismiss()
        }
        dialog.show()
    }
}