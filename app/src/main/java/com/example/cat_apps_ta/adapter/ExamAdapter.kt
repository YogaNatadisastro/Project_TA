package com.example.cat_apps_ta.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.cat_apps_ta.databinding.ItemExamListBinding
import com.example.cat_apps_ta.di.model.exam.ExamListResponseItem
import com.example.cat_apps_ta.ui.guru.examDetail.ExamTeacherDetailActivity
import com.example.cat_apps_ta.ui.studentPage.classroomDetailStudent.examDetail.ExamDetailFragment

class ExamAdapter(
    private val examList: MutableList<ExamListResponseItem>,
    private val isTeacherMode: Boolean = false,
    private val onItemClick: (ExamListResponseItem) -> Unit
) : RecyclerView.Adapter<ExamAdapter.ExamViewHolder>() {

    inner class ExamViewHolder(private val binding: ItemExamListBinding) :
        RecyclerView.ViewHolder(binding.root) {
            @SuppressLint("SetTextI18n")
            fun bind(exam: ExamListResponseItem) {
                binding.apply {
                    tvExamTitle.text = exam.title ?: "Exam Title"
                    tvDuration.text = "${exam.duration ?: 0} menit"
                    tvExamType.text = exam.quizType ?: "Unknown Type"

                    val isSubmitted = exam.attempted == true

                    if (isSubmitted) {
                        detailBtnExam.text = "Exam Submitted"
                        detailBtnExam.isEnabled = false
                        detailBtnExam.alpha = 0.6f
                    } else {
                        detailBtnExam.text =
                            if (isTeacherMode) "See Detail" else "Start Exam"
                        detailBtnExam.isEnabled = true
                        detailBtnExam.alpha = 1f

                        detailBtnExam.setOnClickListener {
                            onItemClick(exam)
                        }
                    }
                }
            }
        }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ExamViewHolder {
        val binding = ItemExamListBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ExamViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ExamViewHolder,
        position: Int
    ) {
        holder.bind(examList[position])
    }

    override fun getItemCount(): Int = examList.size

    @SuppressLint("NotifyDataSetChanged")
    fun setData(newList: List<ExamListResponseItem>) {
        examList.clear()
        examList.addAll(newList)
        notifyDataSetChanged()
    }

}