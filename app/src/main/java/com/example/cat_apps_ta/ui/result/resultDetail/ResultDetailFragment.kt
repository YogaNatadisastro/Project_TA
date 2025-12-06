package com.example.cat_apps_ta.ui.result.resultDetail

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cat_apps_ta.adapter.ResultDetailExamAdapter
import com.example.cat_apps_ta.databinding.FragmentResultDetailBinding
import com.example.cat_apps_ta.di.repository.MainRepository
import com.example.cat_apps_ta.ui.exam.ExamViewModel
import com.example.cat_apps_ta.ui.exam.ExamViewModelFactory

class ResultDetailFragment : Fragment() {

    private var _bind: FragmentResultDetailBinding? = null
    private val bind get() = _bind!!

    private val viewModel: ExamViewModel by viewModels {
        ExamViewModelFactory(MainRepository())
    }

    private lateinit var adapter: ResultDetailExamAdapter
    private var attemptId: Int? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _bind = FragmentResultDetailBinding.inflate(inflater, container, false)
        return bind.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        attemptId = arguments?.getInt("attempt_id")
        setupRecyclerView()
        observeViewModel()

        attemptId?.let { id ->
            viewModel.getResultExamDetail(id)
        }

        bind.backMenuBtn.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

    }

    private fun setupRecyclerView() {
        adapter = ResultDetailExamAdapter(emptyList())
        bind.recyclerViewResultDetailExam.layoutManager = LinearLayoutManager(requireContext())
        bind.recyclerViewResultDetailExam.adapter = adapter
    }

    private fun observeViewModel(){
        viewModel.resultDetailExam.observe(viewLifecycleOwner) { response ->
            val detailsList = response?.data?.details?.filterNotNull().orEmpty()
            adapter.updateData(detailsList)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _bind = null
    }


}