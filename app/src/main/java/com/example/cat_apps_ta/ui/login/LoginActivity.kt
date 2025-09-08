package com.example.cat_apps_ta.ui.login

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.cat_apps_ta.R
import com.example.cat_apps_ta.databinding.ActivityLoginBinding
import com.example.cat_apps_ta.di.repository.MainRepository
import com.example.cat_apps_ta.helper.SessionManager
import com.example.cat_apps_ta.ui.guru.BaseTeacherActivity
import com.example.cat_apps_ta.ui.studentPage.BaseActivity
import com.example.cat_apps_ta.ui.signup.SignUpActivity

class LoginActivity : AppCompatActivity() {

    private lateinit var bind : ActivityLoginBinding
    private val viewModel: LoginViewModel by viewModels {
        LoginViewModelFactory(repository = MainRepository())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        bind = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(bind.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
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

                    val sessionManager = SessionManager(this@LoginActivity)
                    val roleId = response.user.roleId
                    sessionManager.saveAuthToken(response.accessToken)

                    if (roleId != null) {
                        sessionManager.saveUserRole(roleId)

                        when (roleId) {
                            1 -> {
                                val intent = Intent(this@LoginActivity, BaseTeacherActivity::class.java)
                                startActivity(intent)
                                finish()
                            }
                            2 -> {
                                val intent = Intent(this@LoginActivity, BaseActivity::class.java)
                                startActivity(intent)
                                finish()
                            }
                            else -> {
                                Toast.makeText(this@LoginActivity, "Role tidak dikenali", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
                result.onFailure {
                    Toast.makeText(this@LoginActivity, "Login gagal: ${it.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}