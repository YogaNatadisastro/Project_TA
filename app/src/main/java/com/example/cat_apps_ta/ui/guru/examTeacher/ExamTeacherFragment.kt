package com.example.cat_apps_ta.ui.guru.examTeacher

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cat_apps_ta.adapter.ExamAdapter
import com.example.cat_apps_ta.databinding.FragmentExamTeacherBinding
import com.example.cat_apps_ta.di.model.module.ModulesItem
import com.example.cat_apps_ta.di.repository.MainRepository
import com.example.cat_apps_ta.ui.exam.ExamViewModel
import com.example.cat_apps_ta.ui.exam.ExamViewModelFactory
import com.example.cat_apps_ta.ui.guru.examDetail.ExamTeacherDetailActivity
import com.example.cat_apps_ta.ui.module.UploadModuleViewModel
import com.example.cat_apps_ta.ui.module.UploadModuleViewModelFactory
import com.example.cat_apps_ta.utils.ExamCreateHelper
import com.example.cat_apps_ta.utils.helper.SessionManager

class ExamTeacherFragment : Fragment() {

    private var _binding: FragmentExamTeacherBinding? = null
    private val binding get() = _binding!!

    private val args: ExamTeacherFragmentArgs by navArgs()

    private val examViewModel: ExamViewModel by viewModels {
        ExamViewModelFactory(MainRepository())
    }

    // Gunakan activityViewModels sama seperti di GenerateQuestionFragment
    private val moduleViewModel: UploadModuleViewModel by activityViewModels {
        UploadModuleViewModelFactory(MainRepository())
    }

    private lateinit var adapter: ExamAdapter
    private var classroomId: Int = -1

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentExamTeacherBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        classroomId = args.classroomId
        Log.d("ExamTeacher", "classroomId = $classroomId")

        setupRecycler()
        setupObservers()
        loadInitialData()

        binding.createExamBtn.setOnClickListener { openCreateExamDialog() }
    }

    private fun loadInitialData() {
        val session = SessionManager(requireContext())
        val userId = session.getUserId()
        if (userId == -1) {
            Toast.makeText(requireContext(), "User id tidak ditemukan", Toast.LENGTH_SHORT).show()
            return
        }
        examViewModel.getExamList(classroomId, userId)
        moduleViewModel.setClassroomId(classroomId) // set classroomId sebelum fetch
        moduleViewModel.getModuleResource(force = true)
    }

    private fun setupRecycler() {
        adapter = ExamAdapter(
            mutableListOf(),
            isTeacherMode = true
        ) { exam ->
            val intent = Intent(requireContext(), ExamTeacherDetailActivity::class.java)
            intent.putExtra("EXAM_ID", exam.id)
            startActivity(intent)
        }

        binding.recyclerViewModuleExam.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewModuleExam.adapter = adapter
    }

    private fun setupObservers() {
        examViewModel.examList.observe(viewLifecycleOwner) { list ->
            adapter.setData(list)
        }

        examViewModel.errorMessage.observe(viewLifecycleOwner) { err ->
            err?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show() }
        }

        examViewModel.createExamResult.observe(viewLifecycleOwner) { response ->
            if (response.isSuccessful) {
                Toast.makeText(requireContext(), "Exam Created", Toast.LENGTH_SHORT).show()
                val userId = requireContext()
                    .getSharedPreferences("MyAppPrefs", Context.MODE_PRIVATE)
                    .getInt("USER_ID", -1)
                examViewModel.getExamList(classroomId, userId)
            }
        }

        // Observer untuk module list, langsung panggil dialog jika ada module
        moduleViewModel.resourceList.observe(viewLifecycleOwner) { modules ->
            if (!modules.isNullOrEmpty()) {
                openExamDialog(modules)
            }
        }
    }

    private fun openCreateExamDialog() {
        val modules = moduleViewModel.resourceList.value
        if (!modules.isNullOrEmpty()) {
            openExamDialog(modules)
        } else {
            Toast.makeText(requireContext(), "Loading modules...", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openExamDialog(modules: List<ModulesItem>) {
        ExamCreateHelper.showDialogExam(
            classroomId = classroomId,
            context = requireContext(),
            resourceName = modules
        ) { request ->
            examViewModel.createExam(request)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}