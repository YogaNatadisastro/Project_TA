package com.example.cat_apps_ta.ui.studentPage.classroomStudent

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cat_apps_ta.R
import com.example.cat_apps_ta.adapter.ClassroomStudentAdapter
import com.example.cat_apps_ta.ui.studentPage.classroomDetailStudent.ClassroomStudentDetailFragment
import com.example.cat_apps_ta.ui.studentPage.viewModel.StudentClassroomViewModel
import com.google.android.material.textfield.TextInputEditText


class ClassroomStudentFragment : Fragment() {

    private val viewModel: StudentClassroomViewModel by viewModels()
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: ClassroomStudentAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_classroom_student2, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerViewStudentClassroom)

        adapter = ClassroomStudentAdapter(emptyList()) { selectedClassroom ->
            val userId = selectedClassroom.userId ?: return@ClassroomStudentAdapter
            val classroomId = selectedClassroom.classroom?.id ?: return@ClassroomStudentAdapter
            val classroomName = selectedClassroom.classroom.className ?: return@ClassroomStudentAdapter
            val classroomDesc = selectedClassroom.classroom.description ?: return@ClassroomStudentAdapter

            val fragment = ClassroomStudentDetailFragment()
            val bundle = Bundle().apply {
                putInt("user_id", userId)
                putInt("classroom_id", classroomId)
                putString("class_name", classroomName)
                putString("description", classroomDesc)
            }
            fragment.arguments = bundle

            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit()
        }

        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        observeViewModel()
        viewModel.getClassroom()

        val joinClassroomBTn = view.findViewById<ImageView>(R.id.joinClassroomBtn)
        joinClassroomBTn.setOnClickListener {
            showJoinClassroomDialog()
        }

    }

    private fun observeViewModel() {
        viewModel.studentClassrooms.observe (viewLifecycleOwner, Observer { result ->
            result?.let {
                adapter.updateData(it)
            }
        })

        viewModel.errorMessage.observe (viewLifecycleOwner, Observer { message ->
            message?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
            }
        })
    }

    @SuppressLint("InflateParams")
    private fun showJoinClassroomDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_join_classroom, null)
        val alertDialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()
        val joinEnrollKey = dialogView.findViewById<TextInputEditText>(R.id.enrollKeyJoin)
        val cancelBtn = dialogView.findViewById<Button>(R.id.cancelBtnJoin)
        val joinBtn = dialogView.findViewById<Button>(R.id.joinCourseBtn)

        cancelBtn.setOnClickListener {
            alertDialog.dismiss()
        }

        joinBtn.setOnClickListener {
            val userId = 2
            val joinKey = joinEnrollKey.text.toString().trim()
            if (joinKey.isEmpty()) {
                Toast.makeText(requireContext(), "Masukkan Enroll Key", Toast.LENGTH_SHORT).show()
            } else {
                viewModel.joinClassroom(userId, joinKey)
                alertDialog.dismiss()
            }
        }
        alertDialog.show()
    }
}