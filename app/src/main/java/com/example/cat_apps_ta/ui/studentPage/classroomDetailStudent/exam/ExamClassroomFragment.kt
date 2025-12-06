package com.example.cat_apps_ta.ui.studentPage.classroomDetailStudent.exam

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cat_apps_ta.R
import com.example.cat_apps_ta.adapter.ExamAdapter
import com.example.cat_apps_ta.databinding.FragmentExamClassroomBinding
import com.example.cat_apps_ta.di.repository.MainRepository
import com.example.cat_apps_ta.ui.guru.examTeacher.ViewModelFactory
import com.example.cat_apps_ta.ui.exam.ExamViewModel
import com.example.cat_apps_ta.ui.studentPage.classroomDetailStudent.examDetail.ExamDetailFragment


class ExamClassroomFragment : Fragment() {

    private var _bind: FragmentExamClassroomBinding? = null
    private val bind get() = _bind!!

    private lateinit var examAdapter: ExamAdapter
    private lateinit var examViewModel: ExamViewModel

    // Data passing from Parent Fragment
    private var classroomId: Int = 0
    private var userId: Int = 0

    companion object {
        private const val ARG_CLASSROOM_ID = "classroom_id"
        private const val ARG_USER_ID = "user_id"

        fun newInstance(classroomId: Int, userId: Int): ExamClassroomFragment {
            val fragment = ExamClassroomFragment()
            val args = Bundle().apply {
                putInt(ARG_CLASSROOM_ID, classroomId)
                putInt(ARG_USER_ID, userId)
            }
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _bind = FragmentExamClassroomBinding.inflate(inflater, container, false)
        return bind.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        classroomId = requireArguments().getInt(ARG_CLASSROOM_ID, 0)
        userId = requireArguments().getInt(ARG_USER_ID, 0)

        setupRecyclerView()
        setupViewModel()
        observeViewModel()
        examViewModel.getExamList(classroomId, userId)

    }

    private fun setupRecyclerView() {
        examAdapter = ExamAdapter(
            mutableListOf(),
            isTeacherMode = true
        ) { exam ->
            // Intent langsung ke ExamTeacherDetailActivity
            val fragment = ExamDetailFragment().apply {
                arguments = Bundle().apply {
                    putInt("examId", exam.id ?: -1)
                    putInt("userId", userId)
                }
            }

            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit()
        }

        bind.recyclerViewExam.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = examAdapter
        }
    }

    private fun setupViewModel() {
        val factory = ViewModelFactory(MainRepository())
        examViewModel = ViewModelProvider(this, factory)[ExamViewModel::class.java]
    }

    private fun observeViewModel() {
        examViewModel.examList.observe(viewLifecycleOwner) { list ->
            examAdapter.setData(list)
        }

        examViewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            bind.recyclerViewExam.visibility = if (loading) View.GONE else View.VISIBLE
        }

        examViewModel.errorMessage.observe(viewLifecycleOwner) { error ->
            Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _bind = null
    }

    @SuppressLint("NotifyDataSetChanged")
    override fun onResume() {
        super.onResume()
        examAdapter.notifyDataSetChanged()
    }

}