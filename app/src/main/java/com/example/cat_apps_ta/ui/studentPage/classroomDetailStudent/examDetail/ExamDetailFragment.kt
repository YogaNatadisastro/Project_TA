package com.example.cat_apps_ta.ui.studentPage.classroomDetailStudent.examDetail

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cat_apps_ta.adapter.ExamDetailAdapter
import com.example.cat_apps_ta.databinding.FragmentExamDetailBinding
import com.example.cat_apps_ta.di.model.exam.AnswersItem
import com.example.cat_apps_ta.di.model.exam.ExamSubmitRequest
import com.example.cat_apps_ta.di.repository.MainRepository
import com.example.cat_apps_ta.ui.exam.ExamViewModel
import com.example.cat_apps_ta.ui.exam.ExamViewModelFactory
import androidx.core.content.edit

class ExamDetailFragment : Fragment() {

    private var _bind: FragmentExamDetailBinding? = null
    private val bind get() = _bind!!

    private lateinit var examViewModel: ExamViewModel
    private lateinit var adapter: ExamDetailAdapter

    private val answerMap = mutableMapOf<Int, String>()

    private var examId: Int = -1
    private var userId: Int = -1

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _bind = FragmentExamDetailBinding.inflate(inflater, container, false)
        return bind.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val factory = ExamViewModelFactory(MainRepository())
        examViewModel = ViewModelProvider(this, factory)[ExamViewModel::class.java]

        setupRecyclerView()
        observeViewModel()

        examId = arguments?.getInt("examId", -1) ?: -1
        userId = arguments?.getInt("userId", -1) ?: 1

        if (examId != -1) {
            examViewModel.getExamDetail(examId)
        }

        bind.btnSubmitExam.setOnClickListener {
            submitExam()
        }
    }

    private fun setupRecyclerView() {
        adapter = ExamDetailAdapter(
            emptyList(),
            onAnswerSelected = { questionId, answer ->
                answerMap[questionId] = answer
            },
            isTeacherMode = false
        )
        bind.rvExamQuestions.layoutManager = LinearLayoutManager(requireContext())
        bind.rvExamQuestions.adapter = adapter
    }

    private fun observeViewModel() {
        examViewModel.examDetail.observe(viewLifecycleOwner) { response ->
            response?.data?.let { status ->
                bind.tvExamTitle.text = status.title
                bind.tvQuizType.text = status.quizType
                bind.tvExamEndTime.text = "${status.endTime}"

                val questions = status.questions?.filterNotNull().orEmpty()
                if (questions.isNotEmpty()) {
                    adapter = ExamDetailAdapter(
                        questions,
                        onAnswerSelected = { questionId, answer ->
                            answerMap[questionId] = answer
                        },
                        isTeacherMode = false
                    )
                    bind.rvExamQuestions.adapter = adapter
                }
            }
        }

        examViewModel.submitResponse.observe(viewLifecycleOwner) { response ->
            response?.let { data ->
                val score = data.data?.score ?: 0.0
                val correct = data.data?.correct ?: 0
                val total = data.data?.total ?: 0
                val prefs = requireContext().getSharedPreferences("exam_status", Context.MODE_PRIVATE)
                prefs.edit { putBoolean("exam_submitted_$examId", true) }

                Toast.makeText(
                    requireContext(),
                    "Submit berhasil! Skor: $score ($correct/$total)",
                    Toast.LENGTH_SHORT
                ).show()
                requireActivity().supportFragmentManager.popBackStack()
            }
        }

        examViewModel.errorMessage.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
            }
        }

        examViewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            bind.btnSubmitExam.isEnabled = !isLoading
            bind.btnSubmitExam.text = if (isLoading) "Mengirim.." else "Submit Jawaban"
        }
    }

    private fun submitExam() {
        if (examId == -1 || userId == -1) {
            Toast.makeText(requireContext(), "Data tidak lengkap", Toast.LENGTH_SHORT).show()
            return
        }

        val answersList = answerMap.map { (questionId, selectedAnswer) ->
            AnswersItem(
                questionId = questionId,
                selectedAnswer = selectedAnswer
            )
        }

        if (answersList.isEmpty()) {
            Toast.makeText(requireContext(), "Kamu belum menjawab soal apapun", Toast.LENGTH_SHORT)
                .show()
            return
        }

        examViewModel.submitExam(
            examId = examId,
            userId = userId,
            answers = answersList
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _bind = null
    }
}