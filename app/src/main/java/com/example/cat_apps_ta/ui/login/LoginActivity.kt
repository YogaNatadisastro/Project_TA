package com.example.cat_apps_ta.ui.login

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.cat_apps_ta.databinding.ActivityLoginBinding
import com.example.cat_apps_ta.di.repository.MainRepository
import com.example.cat_apps_ta.utils.helper.SessionManager
import com.example.cat_apps_ta.ui.guru.BaseTeacherActivity
import com.example.cat_apps_ta.ui.studentPage.BaseActivity
import com.example.cat_apps_ta.ui.signup.SignUpActivity
import androidx.core.content.edit

class LoginActivity : AppCompatActivity() {

    private lateinit var bind : ActivityLoginBinding
    private val viewModel: LoginViewModel by viewModels {
        LoginViewModelFactory(repository = MainRepository())
    }
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sessionManager = SessionManager(this)
        if (sessionManager.isLoggedIn()) {
            sessionManager.getUserRole()?.let { roleId ->
                navigateToMain(roleId)
                finish()
            }
            return
        }

        enableEdgeToEdge()
        bind = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(bind.root)

        bind.apply {
            signInBtn.setOnClickListener {
                val email = bind.email.text.toString().trim()
                val password = bind.password.text.toString().trim()
                viewModel.login(email, password)
                Log.d("LoginActivity", "Press bottom is successful")
            }

            signUpBtn.setOnClickListener {
                val intent = Intent(this@LoginActivity, SignUpActivity::class.java)
                startActivity(intent)
                finish()
            }

            viewModel.loginResult.observe(this@LoginActivity) { result ->
                result.onSuccess { response ->
                    Toast.makeText(this@LoginActivity, "Login berhasil", Toast.LENGTH_SHORT).show()

                    sessionManager.saveAuth(
                        accessToken = response.accessToken,
                        refreshToken = response.refreshToken,
                        expiresAtEpochMs = response.expiresAt
                    )

                    sessionManager.saveUserRole(response.user.roleId)
                    sessionManager.saveUserId(response.user.id)
                    Log.e("LOGIN_DEBUG", "Saved User ID = ${response.user.id}")
                    Log.e("LOGIN_DEBUG", "Role User ID = ${sessionManager.getUserRole()}")

                    val prefs = getSharedPreferences("MyAppPrefs", MODE_PRIVATE)
                    prefs.edit {
                        putInt("USER_ID", response.user.id)
                    }

                    navigateToMain(response.user.roleId)

                    finish()
                }

                result.onFailure { e ->
                    Toast.makeText(this@LoginActivity, "Login gagal: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun navigateToMain(roleId: Int) {
        when (roleId) {
            1 -> {
                startActivity(Intent(this, BaseTeacherActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                })
            }
            2 -> {
                startActivity(Intent(this, BaseActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                })
            }
            else -> Toast.makeText(this, "Role tidak dikenali", Toast.LENGTH_SHORT).show()
        }
    }
}