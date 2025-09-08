package com.example.cat_apps_ta.ui.studentPage.classroomDetailStudent.description

import android.accessibilityservice.GestureDescription
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import com.example.cat_apps_ta.R
import com.example.cat_apps_ta.ui.studentPage.viewModel.StudentClassroomViewModel

class DescriptionClassroomFragment : Fragment() {

    private lateinit var viewModel: StudentClassroomViewModel
    private lateinit var tvDescription: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_description_classroom, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d("DEBUG_ARGS", "userId: ${arguments?.getInt("userId")}, classroomId: ${arguments?.getInt("classroomId")}")

        viewModel = ViewModelProvider(requireActivity())[StudentClassroomViewModel::class.java]

        tvDescription = view.findViewById(R.id.courseDescriptionDetail)

        val userId = arguments?.getInt("user_id") ?: return
        val classroomId = arguments?.getInt("classroom_id") ?: return

        viewModel.getDetailClassroom(userId, classroomId)

        viewModel.detailClassroom.observe(viewLifecycleOwner) { classroom ->
            tvDescription.text = classroom.description ?: "No description available"
        }

        viewModel.errorMessage.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
            }
        }
    }

}