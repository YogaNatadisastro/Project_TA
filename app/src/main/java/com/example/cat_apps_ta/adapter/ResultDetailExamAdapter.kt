package com.example.cat_apps_ta.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.cat_apps_ta.databinding.ItemExamResultDetailBinding
import com.example.cat_apps_ta.di.model.result.DetailsItem

class ResultDetailExamAdapter(
    private var details: List<DetailsItem> = emptyList()
) : RecyclerView.Adapter<ResultDetailExamAdapter.ViewHolder>() {

    inner class ViewHolder(val bind: ItemExamResultDetailBinding):
        RecyclerView.ViewHolder(bind.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ResultDetailExamAdapter.ViewHolder {
        val bind = ItemExamResultDetailBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(bind)
    }

    @SuppressLint("SetTextI18n", "PrivateResource")
    override fun onBindViewHolder(
        holder: ResultDetailExamAdapter.ViewHolder,
        position: Int
    ) {
        val item = details[position]
        val context = holder.bind.root.context

        with(holder.bind) {
            tvQuestionNumber.text = "Soal ${position + 1}"
            tvQuestionText.text = item.questionText
            tvSelectedAnswer.text = "Jawaban: ${item.selectedAnswer?.uppercase()}"
            tvCorrectAnswer.text = "Jawaban Benar: ${item.correctAnswer}"

            if (item.isCorrect == true) {
                cardIndicator.setCardBackgroundColor(context.getColor(android.R.color.holo_green_light))
                ivStatus.setImageResource(com.google.android.material.R.drawable.ic_mtrl_checked_circle)
                tvStatusResult.text = "Benar"
            } else {
                cardIndicator.setCardBackgroundColor(context.getColor(android.R.color.holo_red_light))
                ivStatus.setImageResource(com.google.android.material.R.drawable.mtrl_ic_cancel)
                tvStatusResult.text = "Salah"
            }
        }
    }

    override fun getItemCount(): Int = details.size

    @SuppressLint("NotifyDataSetChanged")
    fun updateData(newDetails: List<DetailsItem>) {
        details = newDetails?.filterNotNull() ?: emptyList()
        notifyDataSetChanged()
    }

}