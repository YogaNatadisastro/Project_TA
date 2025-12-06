package com.example.cat_apps_ta.ui.result

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cat_apps_ta.R
import com.example.cat_apps_ta.adapter.ResultExamAdapter
import com.example.cat_apps_ta.databinding.FragmentResultBinding
import com.example.cat_apps_ta.di.model.classroom.teacher.ClassroomsItem
import com.example.cat_apps_ta.di.model.result.DataItem
import com.example.cat_apps_ta.di.repository.MainRepository
import com.example.cat_apps_ta.ui.exam.ExamViewModel
import com.example.cat_apps_ta.ui.exam.ExamViewModelFactory
import com.example.cat_apps_ta.ui.guru.viewModel.ClassroomViewModel
import com.example.cat_apps_ta.ui.studentPage.viewModel.StudentClassroomViewModel
import com.google.android.material.dialog.MaterialAlertDialogBuilder

@Suppress("CAST_NEVER_SUCCEEDS")
class ResultFragment : Fragment() {

    private var _bind: FragmentResultBinding? = null
    private val bind get() = _bind!!

    private val viewModel: ExamViewModel by viewModels {
        ExamViewModelFactory(MainRepository())
    }

    private val viewModelTeacher: ClassroomViewModel by  viewModels()
    private val viewModelStudent: StudentClassroomViewModel by viewModels()

    private lateinit var adapter: ResultExamAdapter

    private var examId: Int? = null
    private var classroomId: Int? = null
    private var userId: Int? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _bind = FragmentResultBinding.inflate(inflater, container, false)
        return bind.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        examId = arguments?.getInt("exam_id")
        classroomId = arguments?.getInt("classroom_id")
        userId = arguments?.getInt("user_id")

        setupRecyclerView()
        observeViewModel()
        setupToolbar()
        setupFilterButton()
        fetchExamResult()
    }

    @SuppressLint("CommitTransaction")
    private fun setupRecyclerView() {
        adapter = ResultExamAdapter(emptyList()) { item ->
            val attemptId = item.attemptId ?: -1
            Log.d("ResultFragment", "item clicked, attemptId = $attemptId, item = $item")
            if (attemptId != -1) {
                val bundle = bundleOf("attempt_id" to attemptId)
                findNavController().navigate(R.id.resultDetailFragment, bundle)
            } else {
                Log.e("ResultFragment", "attemptId invalid, cannot navigate")
            }
        }
        bind.recyclerViewResultExam.layoutManager = LinearLayoutManager(requireContext())
        bind.recyclerViewResultExam.adapter = adapter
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
            bind.recyclerViewResultExam.visibility = if (isLoading) View.GONE else View.VISIBLE
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { message ->
            message?.let {
                showError(it)
            }
        }
    }

    private fun fetchExamResult() {
        Log.d("ResultFragment", "fetchExamResult() triggered")
        Log.d("ResultFragment", "examId=$examId, classroomId=$classroomId, userId=$userId")
        if (examId != null && classroomId != null && userId != null) {
            Log.d("ResultFragment", "Fetching data with examId=$examId, classroomId=$classroomId, userId=$userId")
            println("Fetching data")
            viewModel.getResultExamList(examId!!, classroomId!!, userId!!)
        } else {
            showError("Data Tidak Lengkap")
        }
    }

    // showData, EmptyState, and showError, setupToolbar
    private fun setupToolbar() {
        bind.toolbar.setNavigationOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
    }

    private fun setupFilterButton() {
        bind.filterBtn.setOnClickListener {
            showFilterDialog()
        }
    }

    @SuppressLint("InflateParams")
    private fun showFilterDialog() {
        val dialogView = layoutInflater.inflate(R.layout.filter_result, null)
        val isTeacher = requireContext().getSharedPreferences("USER_PREF", 0)
            .getBoolean("isTeacher", false)
        val currentUserId = requireContext().getSharedPreferences("USER_PREF", 0)
            .getInt("userId", -1)

        val classroomDropdown = dialogView.findViewById<AutoCompleteTextView>(R.id.classroomDropdown)
        val examDropdown = dialogView.findViewById<AutoCompleteTextView>(R.id.examDropdown)
        val applyBtn = dialogView.findViewById<Button>(R.id.applyFilterBtn)

        classroomDropdown.keyListener = null
        classroomDropdown.setOnClickListener { classroomDropdown.showDropDown() }

        examDropdown.keyListener = null
        examDropdown.setOnClickListener { examDropdown.showDropDown() }

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setView(dialogView)
            .create()

        if (isTeacher) {
            viewModelTeacher.getClassroomTeacher()
            viewModelTeacher.teacherClassrooms.observe(viewLifecycleOwner) { classrooms ->
                val names = classrooms.map { it.className ?: "-" }
                val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, names)
                classroomDropdown.setAdapter(adapter)

                classroomId?.let { id ->
                    val pos = classrooms.indexOfFirst { it.id == id }
                    if (pos >= 0) classroomDropdown.setText(names[pos], false)
                }
            }
        } else {
            viewModelStudent.getClassroom()
            viewModelStudent.studentClassrooms.observe(viewLifecycleOwner) { studentClassrooms ->
                val classrooms = studentClassrooms.mapNotNull { it.classroom }
                val names = classrooms.map { it.className ?: "-" }
                val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, names)
                classroomDropdown.setAdapter(adapter)

                classroomId?.let { id ->
                    val pos = classrooms.indexOfFirst { it.id == id }
                    if (pos >= 0) classroomDropdown.setText(names[pos], false)
                }
            }
        }

        classroomDropdown.setOnItemClickListener { _, _, position, _ ->
            val selectedClassroom = if (isTeacher) {
                viewModelTeacher.teacherClassrooms.value?.get(position)
            } else {
               val studentClassroom = viewModelStudent.studentClassrooms.value?.get(position)
                studentClassroom?.classroom as? ClassroomsItem
            }

            selectedClassroom?.let { classroom ->
                classroomId = classroom.id
                classroomId?.let { id ->
                    viewModel.getExamList(id, userId?: 0)
                }
            }
        }

        viewModel.examList.observe(viewLifecycleOwner) { exams ->
            val examNames = exams.map { it.title ?: "-" }
            val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, examNames)
            examDropdown.setAdapter(adapter)

            examId?.let { id ->
                val pos = exams.indexOfFirst { it.id == id }
                if (pos >= 0) examDropdown.setText(examNames[pos], false)
            }
        }

        applyBtn.setOnClickListener {
            val selectedExamName = examDropdown.text.toString()
            val selectedExam = viewModel.examList.value?.find { it.title == selectedExamName }
            examId = selectedExam?.id

            fetchExamResult()
            dialog.dismiss()
        }

        dialog.show()
    }


    private fun showData(list: List<DataItem>) {
        adapter.updateData(list)
        bind.recyclerViewResultExam.visibility = View.VISIBLE
    }

    private fun showEmptyState() {
        bind.recyclerViewResultExam.visibility = View.GONE
    }

    private fun showError(message: String) {
        bind.recyclerViewResultExam.visibility = View.GONE
    }


}