package com.example.cat_apps_ta.ui.studentPage.profile

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.cat_apps_ta.databinding.FragmentProfileStudentBinding
import androidx.core.content.edit
import com.example.cat_apps_ta.utils.helper.SessionManager
import com.example.cat_apps_ta.ui.login.LoginActivity

class ProfileStudentFragment : Fragment() {

    private var _bind: FragmentProfileStudentBinding? = null
    private val bind get() = _bind!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _bind = FragmentProfileStudentBinding.inflate(inflater, container, false)
        return bind.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        bind.btnLogout.setOnClickListener {
            logoutUser()
        }
    }

    private fun logoutUser() {
        val sessionManager = SessionManager(requireContext())
        sessionManager.clearSession()

        val sharedPref = requireContext().getSharedPreferences("user_session", 0)
        sharedPref.edit { clear() }

        val intent = Intent(requireContext(), LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        requireActivity().finishAffinity()

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _bind = null
    }
}