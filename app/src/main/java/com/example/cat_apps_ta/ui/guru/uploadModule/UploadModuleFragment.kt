package com.example.cat_apps_ta.ui.guru.uploadModule

import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.cat_apps_ta.adapter.ModuleResourceAdapter
import com.example.cat_apps_ta.databinding.FragmentUploadModuleBinding
import com.example.cat_apps_ta.di.repository.MainRepository
import com.example.cat_apps_ta.ui.module.UploadModuleViewModel
import com.example.cat_apps_ta.ui.module.UploadModuleViewModelFactory

class UploadModuleFragment : Fragment() {

    private var _bind: FragmentUploadModuleBinding? = null
    private val bind get() = _bind!!

    private val viewModel: UploadModuleViewModel by viewModels {
        UploadModuleViewModelFactory(MainRepository())
    }

    private val args: UploadModuleFragmentArgs by navArgs()
    private lateinit var adapter: ModuleResourceAdapter

    private var filePicker = registerForActivityResult (ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            viewModel.setFileUri(it)
            bind.uploadModuleFile.setText(getFileNameFromUri(it))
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

        viewModel.setClassroomId(args.id)
        setupRecycler()
        setupObservers()
        viewModel.getModuleResource()
        swipeRefresh()

        bind.uploadModuleFile.setOnClickListener {
            filePicker.launch("application/pdf")
        }

        bind.uploadModuleBtn.setOnClickListener {
            onClickUpload()
        }

        bind.backMenuBtn.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }

    }

    private fun swipeRefresh() {
        bind.swipeRefresh.setOnRefreshListener {
            viewModel.getModuleResource(force = true)
        }

        viewModel.error.observe(viewLifecycleOwner) { err ->
            err?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
                bind.swipeRefresh.isRefreshing = false
            }
        }

        viewModel.isFetching.observe(viewLifecycleOwner) { fetching ->
            bind.swipeRefresh.isRefreshing = fetching
        }
    }

    private fun setupRecycler() {
        adapter = ModuleResourceAdapter { item ->
            item.resourceName?.let { name ->
                viewModel.downloadResource(name, requireContext())
            }
        }
        bind.recyclerViewModule.layoutManager = LinearLayoutManager(requireContext())
        bind.recyclerViewModule.adapter = adapter
    }

    private fun onClickUpload() {
        val resourceName = bind.resourceName.text.toString().trim()
        val moduleName = bind.moduleNameInput.text.toString().trim()

        when {
            resourceName.isBlank() -> {
                Toast.makeText(requireContext(), "Silahkan isi nama module",
                    Toast.LENGTH_SHORT).show()
            }
            viewModel.fileUri.value == null -> {
                Toast.makeText(requireContext(), "Pilih file", Toast.LENGTH_SHORT).show()
            }
            else -> {
                hideKeyboard()
                viewModel.uploadResource(
                    requireContext(),
                    resourceName,
                    moduleName)
            }
        }
    }

    private fun setupObservers() {
        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            bind.progressBarLoading.visibility = if (loading) View.VISIBLE else View.GONE
            bind.uploadModuleBtn.isEnabled = !loading
        }

        viewModel.resourceList.observe(viewLifecycleOwner) { list ->
            Log.d("UploadModuleFrag", "resourceList observer got size=${list?.size ?: 0}")
            adapter.submitList(list?.map { it.copy() } ?: emptyList())
        }

        viewModel.uploadResult.observe(viewLifecycleOwner) { result ->
            result.onSuccess { moduleResponse ->
                Toast.makeText(requireContext(), "Upload berhasil (jobId=${moduleResponse.jobId})",
                    Toast.LENGTH_SHORT).show()
                bind.resourceName.setText("")
                bind.uploadModuleFile.setText("")
                viewModel.setFileUri(null)
            }.onFailure { error ->
                Toast.makeText(requireContext(), "Upload gagal: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        }

        viewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let {
                Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun getFileNameFromUri(uri: Uri): String {
        return requireContext().contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIndex >= 0 && cursor.moveToFirst()) cursor.getString(nameIndex) else "filename"
        } ?: "filename"
    }

    private fun hideKeyboard() {
        val imm = requireContext().getSystemService(android.content.Context.INPUT_METHOD_SERVICE)
                as android.view.inputmethod.InputMethodManager
        requireActivity().currentFocus?.let { imm.hideSoftInputFromWindow(it.windowToken, 0) }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _bind = null
    }

}