package com.example.cat_apps_ta.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.RecyclerView
import com.example.cat_apps_ta.databinding.ItemListFillTheBlankBinding
import com.example.cat_apps_ta.databinding.ItemListMultipleChoiceBinding
import com.example.cat_apps_ta.databinding.ItemListTrueFalseBinding
import com.example.cat_apps_ta.di.model.exam.QuestionsItem


class ExamDetailAdapter(
    private val questions: List<QuestionsItem>,
    private val onAnswerSelected: (questionId: Int, answer: String) -> Unit,
    private val isTeacherMode: Boolean = false
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RecyclerView.ViewHolder {
        return when (viewType) {
            TYPE_MULTIPLE_CHOICE -> {
                val bind = ItemListMultipleChoiceBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
                MultipleChoiceViewHolder(bind)
            }
            TYPE_TRUE_FALSE -> {
                val bind = ItemListTrueFalseBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
                TrueFalseViewHolder(bind)
            }
            TYPE__FILL_BLANK -> {
                val bind = ItemListFillTheBlankBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
                FillBlankViewHolder(bind)
            }
            else -> throw IllegalArgumentException("Invalid view type")
        }
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        position: Int
    ) {
        val question = questions[position]
        when (holder) {
            is MultipleChoiceViewHolder -> holder.bind(question)
            is TrueFalseViewHolder -> holder.bind(question)
            is FillBlankViewHolder -> holder.bind(question)
        }
    }

    override fun getItemCount(): Int = questions.size

    override fun getItemViewType(position: Int): Int {
        return when (questions[position].quizType) {
            "multiple_choices" -> TYPE_MULTIPLE_CHOICE
            "true_false" -> TYPE_TRUE_FALSE
            "fill_the_blank" -> TYPE__FILL_BLANK
            else -> TYPE_MULTIPLE_CHOICE
        }
    }

    companion object {
        private const val TYPE_MULTIPLE_CHOICE = 1
        private const val TYPE_TRUE_FALSE = 2
        private const val TYPE__FILL_BLANK = 3
    }

    inner class MultipleChoiceViewHolder(
        private val bind: ItemListMultipleChoiceBinding
    ) : RecyclerView.ViewHolder(bind.root) {

        fun bind(question: QuestionsItem) {
            bind.tvQuestion.text = question.question
            bind.rbOptionA.text = question.options?.A
            bind.rbOptionB.text = question.options?.B
            bind.rbOptionC.text = question.options?.C
            bind.rbOptionD.text = question.options?.D

            if (isTeacherMode) {
                bind.rbOptionA.isEnabled = false
                bind.rbOptionB.isEnabled = false
                bind.rbOptionC.isEnabled = false
                bind.rbOptionD.isEnabled = false

                when (question.answer) {
                    "A" -> bind.rbOptionA.isChecked = true
                    "B" -> bind.rbOptionB.isChecked = true
                    "C" -> bind.rbOptionC.isChecked = true
                    "D" -> bind.rbOptionD.isChecked = true
                }
            } else {
                bind.radioGroupOptions.setOnCheckedChangeListener{ _, checkedId ->
                    val answer = when (checkedId) {
                        bind.rbOptionA.id -> "A"
                        bind.rbOptionB.id -> "B"
                        bind.rbOptionC.id -> "C"
                        bind.rbOptionD.id -> "D"
                        else -> ""
                    }
                    question.id?.let { onAnswerSelected(it, answer) }
                }
            }
        }
    }

    inner class TrueFalseViewHolder(
        private val bind: ItemListTrueFalseBinding
    ) : RecyclerView.ViewHolder(bind.root) {

        fun bind(question: QuestionsItem) {
            bind.tvQuestion.text = question.question

            if (isTeacherMode) {
                bind.rbTrue.isEnabled = false
                bind.rbFalse.isEnabled = false

                when (question.answer?.lowercase()) {
                    "true" -> bind.rbTrue.isChecked = true
                    "false" -> bind.rbFalse.isChecked = true
                }
            } else {
                bind.radioGroupTrueFalse.setOnCheckedChangeListener { _, checkedId ->
                    val answer = when (checkedId) {
                        bind.rbTrue.id -> "true"
                        bind.rbFalse.id -> "false"
                        else -> ""
                    }
                    question.id?.let { onAnswerSelected(it, answer) }
                }
            }
        }
    }

    inner class FillBlankViewHolder(
        private val bind: ItemListFillTheBlankBinding
    ) : RecyclerView.ViewHolder(bind.root) {

        fun bind(question: QuestionsItem) {
            bind.tvQuestion.text = question.question
            bind.etAnswer.addTextChangedListener {
                val answer = it.toString()
                question.id?.let { id -> onAnswerSelected(id, answer) }
            }
        }
    }
}