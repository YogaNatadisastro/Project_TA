package com.example.cat_apps_ta.ui.studentPage.classroomDetailStudent.module

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cat_apps_ta.R
import com.example.cat_apps_ta.adapter.ModuleResourceAdapter
import com.example.cat_apps_ta.databinding.FragmentModuleClassroomBinding
import com.example.cat_apps_ta.di.repository.MainRepository
import com.example.cat_apps_ta.ui.module.UploadModuleViewModel

@Suppress("UNCHECKED_CAST")
class ModuleClassroomFragment : Fragment() {

    private var _bind: FragmentModuleClassroomBinding? = null
    private val bind get() = _bind!!

    private lateinit var adapter: ModuleResourceAdapter
    private val viewModel: UploadModuleViewModel by viewModels {
        object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return UploadModuleViewModel(MainRepository()) as T
            }
        }
    }

    private var classroomId: Int = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _bind = FragmentModuleClassroomBinding.inflate(inflater, container, false)
        return bind.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeViewModel()

        classroomId = arguments?.getInt("classroom_id") ?: 0
        Log.d("ModuleClassroomFragment", "ClassroomId from arguments = $classroomId")
        if (classroomId == 0) {
            Toast.makeText(requireContext(), "Classroom tidak valid", Toast.LENGTH_SHORT).show()
            return
        }
        viewModel.setClassroomId(classroomId)
        viewModel.getModuleResource()
    }

    private fun setupRecyclerView() {
        adapter = ModuleResourceAdapter { resourceItem ->
            val resourceName = resourceItem.resourceName ?: return@ModuleResourceAdapter
            viewModel.downloadResource(resourceName, requireContext())
        }
        bind.recyclerViewStudentClassroom.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@ModuleClassroomFragment.adapter
        }
    }

    private fun observeViewModel() {
        viewModel.resourceList.observe(viewLifecycleOwner) { resources ->
            adapter.submitList(resources)
        }

        viewModel.error.observe(viewLifecycleOwner) { errorMsg ->
            if (!errorMsg.isNullOrEmpty()) {
                Toast.makeText(requireContext(), errorMsg, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _bind = null
    }

}