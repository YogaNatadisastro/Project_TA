package com.example.cat_apps_ta.ui.guru.home

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cat_apps_ta.R
import com.example.cat_apps_ta.adapter.TeacherClassroomAdapter
import com.example.cat_apps_ta.di.repository.MainRepository
import com.example.cat_apps_ta.ui.guru.classroomTeacher.ClassroomTeacherFragmentDirections
import com.example.cat_apps_ta.ui.guru.classroomTeacher.ClassroomViewModelFactory
import com.example.cat_apps_ta.ui.guru.viewModel.ClassroomViewModel

class HomeTeacherFragment : Fragment() {

    private val viewModel : ClassroomViewModel by viewModels {
        ClassroomViewModelFactory(MainRepository())
    }

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TeacherClassroomAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_home_teacher, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerView = view.findViewById(R.id.recyclerViewClassroom)
        adapter = TeacherClassroomAdapter(emptyList()) { classroomId ->
            val action = ClassroomTeacherFragmentDirections
                .actionClassroomTeacherFragmentToClassroomTeacherDetailFragment(classroomId)
            requireView().findNavController().navigate(action)
        }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        observeViewModel()
        viewModel.getClassroomTeacher()

    }

    private fun observeViewModel() {
        viewModel.teacherClassrooms.observe(viewLifecycleOwner, Observer { result ->
            result?.let {
                adapter.updateData(it)
            }
        })

        viewModel.errorMessage.observe(viewLifecycleOwner, Observer { message ->
            message?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
            }
        })
    }

}