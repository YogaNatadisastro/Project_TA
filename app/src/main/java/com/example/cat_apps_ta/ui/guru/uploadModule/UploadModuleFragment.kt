package com.example.cat_apps_ta.ui.guru.uploadModule

import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cat_apps_ta.adapter.ModuleResourceAdapter
import com.example.cat_apps_ta.databinding.FragmentUploadModuleBinding
import com.example.cat_apps_ta.di.api.apiCAT.ApiClientCAT
import com.example.cat_apps_ta.ui.guru.viewModel.UploadModuleViewModel
import com.example.cat_apps_ta.ui.guru.viewModel.UploadModuleViewModelFactory

class UploadModuleFragment : Fragment() {

    private var _bind: FragmentUploadModuleBinding? = null
    private val bind get() = _bind!!

    private val viewModel: UploadModuleViewModel by viewModels {
        UploadModuleViewModelFactory(ApiClientCAT.retrofitServiceCAT)
    }

    private var selectedFileUri: Uri? = null
    private lateinit var adapter: ModuleResourceAdapter

    private val filePicker = registerForActivityResult (ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            selectedFileUri = it
            val name = getFileNameFromUri(it)
            bind.uploadModuleFile.setText(name)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _bind = FragmentUploadModuleBinding.inflate(inflater, container, false)
        return bind.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = ModuleResourceAdapter()
        bind.recyclerViewModule.layoutManager = LinearLayoutManager(requireContext())
        bind.recyclerViewModule.adapter = adapter

        viewModel.resourceList.observe(viewLifecycleOwner) { list ->
            adapter.submitList(list)
        }

        viewModel.error.observe(viewLifecycleOwner) {
            Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
        }

        viewModel.getModuleResource()

        bind.uploadModuleFile.setOnClickListener {
            filePicker.launch("application/pdf")
        }

        bind.uploadModuleBtn.setOnClickListener {
            val resourceName = bind.resourceName.text.toString().trim()
            val fileUri = selectedFileUri

            if (resourceName.isBlank() || fileUri == null) {
                Toast.makeText(requireContext(), "Lengkapi nama dan file", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.uploadResource(resourceName, fileUri, requireContext())
        }

        viewModel.uploadResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess {
                Toast.makeText(requireContext(), "Upload berhasil", Toast.LENGTH_SHORT).show()
                bind.uploadModuleFile.setText("")
                bind.resourceName.setText("")
                selectedFileUri = null
            }.onFailure {
                Toast.makeText(requireContext(), "Upload gagal", Toast.LENGTH_SHORT).show()
            }
        }

        bind.backMenuBtn.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

    }

    private fun getFileNameFromUri(uri: Uri): String {
        val cursor = requireContext().contentResolver.query(uri, null, null, null, null)
        val nameIndex = cursor?.getColumnIndex(OpenableColumns.DISPLAY_NAME) ?: -1
        cursor?.moveToFirst()
        val name = if (nameIndex >= 0) cursor?.getString(nameIndex) else "filename"
        cursor?.close()
        return name ?: "filename"
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _bind = null
    }

}