package com.example.cat_apps_ta.ui.guru.classroomTeacher

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cat_apps_ta.R
import com.example.cat_apps_ta.adapter.TeacherClassroomAdapter
import com.example.cat_apps_ta.di.model.subject.SubjectResponseItem
import com.example.cat_apps_ta.di.repository.MainRepository
import com.example.cat_apps_ta.ui.guru.viewModel.ClassroomViewModel
import com.example.cat_apps_ta.ui.guru.viewModel.SubjectViewModel
import com.example.cat_apps_ta.utils.ClassroomCreateHelper

class ClassroomTeacherFragment : Fragment() {

    private val viewModel: ClassroomViewModel by viewModels {
        ClassroomViewModelFactory(MainRepository())
    }

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TeacherClassroomAdapter

    //Subject
    private val subjectViewModel: SubjectViewModel by viewModels()
    private var subjectList: List<SubjectResponseItem> = emptyList()
    private var userId: Int = -1

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_classroom_teacher, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerViewTeacherClassroom)
        adapter = TeacherClassroomAdapter(emptyList()) { id ->
            val action = ClassroomTeacherFragmentDirections
                .actionClassroomTeacherFragmentToClassroomTeacherDetailFragment(id)
            requireView().findNavController().navigate(action)
        }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        observeViewModel()
        subjectViewModel.fetchSubjects()
        viewModel.getClassroomTeacher()

        val addClassroomBtn = view.findViewById<ImageView>(R.id.addClassroomTeacherBtn)
        addClassroomBtn.setOnClickListener {
            if (subjectList.isEmpty()) {
                Toast.makeText(requireContext(), "Loading subjects, please wait..", Toast.LENGTH_SHORT).show()
                subjectViewModel.fetchSubjects()
            } else {
                openCreateClassroomDialog()
            }
        }
    }

    private fun observeViewModel() {
        subjectViewModel.subjectList.observe (viewLifecycleOwner) { subjects ->
            subjectList = subjects
            Log.d("Subject Loaded", "Subject : ${subjects.size}")
        }

        viewModel.teacherClassrooms.observe (viewLifecycleOwner, Observer { r ->
            adapter.updateData(r ?: emptyList())
        })

        viewModel.errorMessage.observe (viewLifecycleOwner, Observer { message ->
            message?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun openCreateClassroomDialog() {
        val subjects = subjectViewModel.subjectList.value
        if (!subjects.isNullOrEmpty()) {
            openClassDialog(subjects)
        } else {
            Toast.makeText(requireContext(), "Loading subject", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openClassDialog(subject: List<SubjectResponseItem>) {
        ClassroomCreateHelper.showCreateClassroom(
            userId = userId,
            context = requireContext(),
            subjectName = subject
        ) { request ->
            viewModel.createClassroom(request)
        }
    }


//    @SuppressLint("InflateParams", "ClickableViewAccessibility")
//    private fun showCreateClassroomDialog() {
//        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_add_classroom, null)
//        val alertDialog = AlertDialog.Builder(requireContext())
//            .setView(dialogView)
//            .create()
//
//        val etClassName = dialogView.findViewById<TextInputEditText>(R.id.courseName)
//        val etDescription = dialogView.findViewById<TextInputEditText>(R.id.descriptionCourse)
//        val etEnrollKey = dialogView.findViewById<TextInputEditText>(R.id.enrollKey)
//        val subjectDropDown = dialogView.findViewById<MaterialAutoCompleteTextView>(R.id.subjectBtn)
//        val cancelBtn = dialogView.findViewById<Button>(R.id.cancelBtn)
//        val createBtn = dialogView.findViewById<Button>(R.id.createCourseBtn)
//
//        selectedSubject = null
//
//        val subjectNames = subjectList.mapNotNull { it.subjectName }
//        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_dropdown_item_1line, subjectNames)
//        subjectDropDown.setAdapter(adapter)
//
//        subjectDropDown.setOnItemClickListener { _, _, position, _ ->
//            selectedSubject = subjectList[position].id
//            Log.d("Dropdown", "Selected subject id: $selectedSubject")
//        }
//
//        cancelBtn.setOnClickListener {
//            alertDialog.dismiss()
//        }
//
//        createBtn.setOnClickListener {
//            val name = etClassName.text.toString().trim()
//            val desc = etDescription.text.toString().trim()
//            val key = etEnrollKey.text.toString().trim()
//            val subjectId = selectedSubject
//            val userId = 1
//
//            if (name.isEmpty() || desc.isEmpty() || key.isEmpty() || subjectId == null) {
//                Toast.makeText(requireContext(), "Lengkapi semua data", Toast.LENGTH_SHORT).show()
//            } else {
//                viewModel.createClassroom(name, desc, key, userId, subjectId)
//                alertDialog.dismiss()
//            }
//        }
//
//        alertDialog.show()
//    }

}