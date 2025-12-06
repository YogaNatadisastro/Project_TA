package com.example.cat_apps_ta.ui.result

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cat_apps_ta.R
import com.example.cat_apps_ta.adapter.ResultExamAdapter
import com.example.cat_apps_ta.databinding.FragmentResultStudentBinding
import com.example.cat_apps_ta.di.model.result.DataItem
import com.example.cat_apps_ta.di.repository.MainRepository
import com.example.cat_apps_ta.ui.exam.ExamViewModel
import com.example.cat_apps_ta.ui.exam.ExamViewModelFactory
import com.example.cat_apps_ta.ui.result.resultDetail.ResultDetailFragment


class ResultStudentFragment : Fragment() {

    private var _bind: FragmentResultStudentBinding? = null
    private val bind get() = _bind!!

    private val viewModel: ExamViewModel by viewModels {
        ExamViewModelFactory(MainRepository())
    }
    private lateinit var adapter: ResultExamAdapter

    private var examId: Int? = null
    private var classroomId: Int? = null
    private var userId: Int? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _bind = FragmentResultStudentBinding.inflate(inflater, container, false)
        return bind.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        examId = arguments?.getInt("exam_id")
        classroomId = arguments?.getInt("classroom_id")
        userId = arguments?.getInt("user_id")

        Log.d("ResultStudentFragment", "examId=$examId, classroomId=$classroomId, userId=$userId")

        setupRecyclerView()
        observeViewModel()
        setupToolbar()
        fetchExamResult()

    }

    @SuppressLint("CommitTransaction")
    private fun setupRecyclerView() {
        adapter = ResultExamAdapter(emptyList()) { item ->
            val bundle = Bundle().apply {
                putInt("attempt_id", item.attemptId ?: -1)
                putString("source_fragment", "ResultStudentFragment")
            }

            val resultDetailFragment = ResultDetailFragment()
            resultDetailFragment.arguments = bundle

            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, resultDetailFragment)
                .addToBackStack(null)
                .commit()
        }
        bind.recyclerViewModuleExam.layoutManager = LinearLayoutManager(requireContext())
        bind.recyclerViewModuleExam.adapter = adapter
    }

    private fun observeViewModel() {
        viewModel.resultExamList.observe(viewLifecycleOwner) { list ->
            if (list.isNotEmpty()) {
                showData(list)
            } else {
                showEmptyState()
            }
        }
        viewModel.isLoading.observe(viewLifecycleOwner) { isLoading ->
            bind.recyclerViewModuleExam.visibility = if (isLoading) View.GONE else View.VISIBLE
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            message?.let {
                showError(it)
            }
        }
    }

    private fun fetchExamResult() {
        println("Debug: examId=$examId, classroomId=$classroomId, userId=$userId")
        if (examId != null && classroomId != null && userId != null) {
            println("Fetching data")
            viewModel.getResultExamList(examId!!, classroomId!!, userId!!)
        } else {
            showError("Data argumen tidak lengkap")
        }
    }

    private fun setupToolbar() {
        bind.toolbar.setNavigationOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun showData(list: List<DataItem>) {
        adapter.updateData(list)
        bind.recyclerViewModuleExam.visibility = View.VISIBLE
    }

    private fun showEmptyState() {
        bind.recyclerViewModuleExam.visibility = View.GONE
    }

    private fun showError(message: String) {
        bind.recyclerViewModuleExam.visibility = View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _bind = null
    }

}