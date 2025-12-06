package com.example.cat_apps_ta.adapter

import android.annotation.SuppressLint
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.cat_apps_ta.databinding.ItemListResultExamBinding
import com.example.cat_apps_ta.di.model.result.DataItem
import com.example.cat_apps_ta.di.model.result.ResultExamResponse

class ResultExamAdapter(
    private var examList: List<DataItem>,
    private val onItemClick: (DataItem) -> Unit
) : RecyclerView.Adapter<ResultExamAdapter.ViewHolder>() {

    inner class ViewHolder(private val binding: ItemListResultExamBinding) : RecyclerView.ViewHolder(binding.root) {
        @SuppressLint("SetTextI18n")
        fun bind(item: DataItem) {
            binding.apply {
                tvUsername.text = item.user?.name ?: "Unknown Username"
                tvExamTitle.text = item.examTitle ?: "Unknown Exam"
                tvScoreExam.text = "Score: ${item.score ?: 0.0}"
                tvDuration.text = item.submittedAt ?: "Unknown submitted"
                tvExamType.text = item.quizType ?: "Unknown quizType"
                Log.d("ResultExamAdapter", "bind() attemptId=${item.attemptId} user=${item.user}")
                Log.d("ResultExamAdapter", "user.name = ${item.user?.name}")

                detailBtnExamResultDetail.setOnClickListener {
                    Log.d("ResultExamAdapter", "Detail clicked for attemptId=${item.attemptId}")
                    onItemClick(item)
                }
            }
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding =
            ItemListResultExamBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        holder.bind(examList[position])
    }

    override fun getItemCount(): Int = examList.size

    @SuppressLint("NotifyDataSetChanged")
    fun updateData(newList: List<DataItem>) {
        examList = newList
        notifyDataSetChanged()
    }


}