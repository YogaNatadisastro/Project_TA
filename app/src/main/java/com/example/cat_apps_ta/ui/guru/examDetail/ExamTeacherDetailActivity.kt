package com.example.cat_apps_ta.ui.guru.examDetail

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cat_apps_ta.R
import com.example.cat_apps_ta.adapter.ExamDetailAdapter
import com.example.cat_apps_ta.databinding.ActivityExamTeacherDetailBinding
import com.example.cat_apps_ta.di.repository.MainRepository
import com.example.cat_apps_ta.ui.exam.ExamViewModel
import com.example.cat_apps_ta.ui.exam.ExamViewModelFactory

class ExamTeacherDetailActivity : AppCompatActivity() {

    private lateinit var bind: ActivityExamTeacherDetailBinding
    private lateinit var adapter: ExamDetailAdapter
    private val examViewModel: ExamViewModel by viewModels {
        ExamViewModelFactory(MainRepository())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        bind = ActivityExamTeacherDetailBinding.inflate(layoutInflater)
        setContentView(bind.root)

        ViewCompat.setOnApplyWindowInsetsListener(bind.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupToolbar()
        setupRecyclerView()
        observeViewModel()

        val examId = intent.getIntExtra("EXAM_ID", -1)
        if (examId != -1) {
            examViewModel.getExamDetail(examId)
        } else {
            println("Error: Exam tidak ditemukan")
        }
    }

    private fun setupToolbar() {
        bind.toolbar.setNavigationOnClickListener { finish() }
        bind.backMenuBtn.setOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        adapter = ExamDetailAdapter(
            questions = emptyList(),
            onAnswerSelected = { _, _ -> },
            isTeacherMode = true
        )
        bind.rvExamQuestions.layoutManager = LinearLayoutManager(this)
        bind.rvExamQuestions.adapter = adapter
    }

    private fun observeViewModel() {
        examViewModel.examDetail.observe(this) { response ->
            response?.data?.let { status ->
                bind.titleExamDetail.text = status.title
                bind.quizTypeExam.text = status.quizType
                bind.deadlineTime.text = status.endTime

                val questions = status.questions?.filterNotNull().orEmpty()
                if (questions.isNotEmpty()) {
                    adapter = ExamDetailAdapter(
                        questions,
                        onAnswerSelected = { _, _ ->},
                        isTeacherMode = true
                    )
                    bind.rvExamQuestions.adapter = adapter
                }
            }
        }
    }

}