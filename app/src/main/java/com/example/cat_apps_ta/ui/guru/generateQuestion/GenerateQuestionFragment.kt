package com.example.cat_apps_ta.ui.guru.generateQuestion

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ProgressBar
import android.widget.Toast
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.cat_apps_ta.R
import com.example.cat_apps_ta.adapter.QuestionListAdapter
import com.example.cat_apps_ta.di.model.question.QuestionGeneratedRequest
import com.example.cat_apps_ta.di.repository.MainRepository
import com.example.cat_apps_ta.ui.guru.viewModel.GenerateQuestionViewModel
import com.example.cat_apps_ta.ui.module.UploadModuleViewModel
import com.example.cat_apps_ta.ui.module.UploadModuleViewModelFactory
import com.example.cat_apps_ta.utils.GenerateQuestionHelper


class GenerateQuestionFragment : Fragment() {

    private val args: GenerateQuestionFragmentArgs by navArgs()
    private val classroomId: Int by lazy { args.classroomId }

    private val moduleViewModel: UploadModuleViewModel by activityViewModels {
        UploadModuleViewModelFactory(MainRepository())
    }

    private val questionsViewModel: GenerateQuestionViewModel by viewModels {
        GenerateQuestionViewModelFactory(MainRepository())
    }

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: QuestionListAdapter
    private lateinit var generateQuestionBtn: ImageButton
    private lateinit var progressBar: ProgressBar

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_generate_question, container, false)


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initUI(view)
        initRecycler()
        observeViewModel()
        Log.d("Classroom Debug", "Classroom Id = $classroomId")

        moduleViewModel.setClassroomId(classroomId)
        moduleViewModel.getModuleResource()

        questionsViewModel.setClassroomId(classroomId)
        questionsViewModel.getAllQuestions()
        generateQuestionBtn.setOnClickListener { openGenerateDialogi() }

    }

    private fun initUI(view: View) {
        recyclerView = view.findViewById(R.id.recyclerViewQuestions)
        progressBar = view.findViewById(R.id.progressBarLoading)
        generateQuestionBtn = view.findViewById(R.id.generateQuestionBtn)
    }

    private fun initRecycler() {
        adapter = QuestionListAdapter(emptyList()) { question ->
            question.questionId?.let { questionsViewModel.deleteQuestion(it) }
        }
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter
    }

    private fun observeViewModel() {
        questionsViewModel.questionsItem.observe(viewLifecycleOwner) { list ->
            adapter.updateData(list)
        }

        questionsViewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        }

        questionsViewModel.deleteResult.observe(viewLifecycleOwner) { result ->
            result?.message?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show() }
            questionsViewModel.getAllQuestions()
        }

        questionsViewModel.error.observe(viewLifecycleOwner) { error ->
            error?.let { Toast.makeText(requireContext(), it, Toast.LENGTH_SHORT).show()}
        }

        questionsViewModel.status.observe(viewLifecycleOwner) { status ->
            when (status) {
                "pending" -> Log.d("GenerateQuestion", "Job sedang diproses...")
                "finished" -> Toast.makeText(requireContext(), "Generate selesai", Toast.LENGTH_SHORT).show()
                "failed" -> Toast.makeText(requireContext(), "Generate gagal", Toast.LENGTH_SHORT).show()
                "error" -> Toast.makeText(requireContext(), "Terjadi error saat generate", Toast.LENGTH_SHORT).show()
            }
        }

        moduleViewModel.resourceList.observe(viewLifecycleOwner) { modules ->
            Log.d("MODULES_DEBUG", "Modules loaded: ${modules?.size ?: 0}")
        }
    }

    private fun openGenerateDialogi() {
        val modules = moduleViewModel.resourceList.value.orEmpty()

        if (modules.isEmpty()){
            Toast.makeText(requireContext(), "Module Belum tersedia", Toast.LENGTH_SHORT).show()
            return
        }

        val moduleNames = modules.mapNotNull { it.resourceName }
        val moduleId = modules.first().id ?: return

        GenerateQuestionHelper.showDialogGenerate(
            context = requireContext(),
            resourceName = moduleNames,
            moduleId = moduleId,
            classroomId = classroomId
        ) { request ->
            questionsViewModel.generateQuestions(request)
        }
    }
}