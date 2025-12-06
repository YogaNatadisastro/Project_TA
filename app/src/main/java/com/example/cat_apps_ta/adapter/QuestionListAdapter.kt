package com.example.cat_apps_ta.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.cat_apps_ta.R
import com.example.cat_apps_ta.di.model.question.QuestionListResponseItem

class QuestionListAdapter(
    private var questionsItem: List<QuestionListResponseItem>,
    private val onDeleteClick: (QuestionListResponseItem) -> Unit
) : RecyclerView.Adapter<QuestionListAdapter.QuestionViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): QuestionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_question_list, parent, false)
        return QuestionViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: QuestionViewHolder,
        position: Int
    ) {
        val item = questionsItem[position]
        android.util.Log.d("Adapter", "Soal ke-$position: ${item.question}")
        holder.tvQuestion.text = item.question ?: "Pertanyaan tidak tersedia"

        holder.deleteQuestionBt.setOnClickListener {
            onDeleteClick(item)
        }
    }

    override fun getItemCount(): Int = questionsItem.size

    inner class QuestionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvQuestion: TextView = itemView.findViewById(R.id.tvQuestionsList)
        val deleteQuestionBt: ImageButton = itemView.findViewById(R.id.deleteQuestionBtn)
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateData(newQuestions: List<QuestionListResponseItem>) {
        questionsItem = newQuestions
        notifyDataSetChanged()
    }

}