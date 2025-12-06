package com.example.cat_apps_ta.ui.guru.classroomDetail

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.example.cat_apps_ta.R
import com.example.cat_apps_ta.di.repository.MainRepository
import com.example.cat_apps_ta.ui.guru.classroomTeacher.ClassroomViewModelFactory
import com.example.cat_apps_ta.ui.guru.viewModel.ClassroomViewModel

class ClassroomTeacherDetailFragment : Fragment() {

    private val viewModel: ClassroomViewModel by viewModels {
        ClassroomViewModelFactory(MainRepository())
    }

    private val args: ClassroomTeacherDetailFragmentArgs by navArgs()

    private lateinit var backBtn: ImageButton
    private lateinit var courseNameLabel: TextView
    private lateinit var enrollKeyCode: TextView
    private lateinit var courseDesc: TextView
    private lateinit var addModuleBtn: Button
    private lateinit var createQuestionBtn: Button
    private lateinit var createExamBtn: Button

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_classroom_teacher_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        backBtn = view.findViewById(R.id.backMenuBtnDtl)
        courseNameLabel = view.findViewById(R.id.courseNameLabel)
        enrollKeyCode = view.findViewById(R.id.enrollKeyCode)
        courseDesc = view.findViewById(R.id.courseDesc)
        addModuleBtn = view.findViewById(R.id.addModuleBtnI)
        createQuestionBtn = view.findViewById(R.id.createQuestionBtn)
        createExamBtn = view.findViewById(R.id.createExamBtn)

        val classroomId = args.id

        viewModel.getClassroomDetailTeacher(classroomId)

        viewModel.classroomDetailResponse.observe(viewLifecycleOwner) { detail ->
            detail?.let {
                courseNameLabel.text = it.className ?: "-"
                enrollKeyCode.text = it.enrollKey ?: "-"
                courseDesc.text = it.description ?: "-"
            }
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { error ->
            if(!error.isNullOrEmpty()) {
                Toast.makeText(requireContext(), error, Toast.LENGTH_SHORT).show()
            }
        }

        backBtn.setOnClickListener {
            findNavController().navigateUp()
        }

        addModuleBtn.setOnClickListener {
            val action = ClassroomTeacherDetailFragmentDirections
                .actionClassroomTeacherDetailFragmentToUploadModuleFragment(classroomId)
            findNavController().navigate(action)
        }

        createExamBtn.setOnClickListener {
            val action = ClassroomTeacherDetailFragmentDirections
                .actionClassroomTeacherDetailFragmentToExamTeacherFragment(classroomId)
            findNavController().navigate(action)
        }

        createQuestionBtn.setOnClickListener {
            val action = ClassroomTeacherDetailFragmentDirections
                .actionClassroomTeacherDetailFragmentToGenerateQuestionFragment(classroomId)
            findNavController().navigate(action)
        }

    }

}