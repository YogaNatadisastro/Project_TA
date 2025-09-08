package com.example.cat_apps_ta.ui.signup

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
import com.example.cat_apps_ta.databinding.ActivitySignupBinding
import com.example.cat_apps_ta.di.repository.MainRepository
import com.example.cat_apps_ta.ui.guru.BaseTeacherActivity
import com.example.cat_apps_ta.ui.studentPage.BaseActivity


class SignUpActivity : AppCompatActivity() {

    private lateinit var bind: ActivitySignupBinding
    private val viewModel: SignUpViewModel by viewModels {
        SignUpViewModelFactory(repository = MainRepository())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        bind = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(bind.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        bind.apply {

            signUpBtn.setOnClickListener {
                val firstName = bind.firstName.text.toString().trim()
                val lastName = bind.lastName.text.toString().trim()
                val date = bind.date.text.toString().trim()
                val userName = bind.userName.text.toString().trim()
                val email = bind.email.text.toString().trim()
                val password = bind.password.text.toString()
                val accessCode = bind.accessCode.text.toString()

                val role = if (accessCode.isEmpty()) 1 else 2
                viewModel.signUp(firstName, lastName, date, userName, email, password, role)
                Log.d("SignUpActivity", "Press bottom is successful")
            }

            viewModel.signUpResult.observe(this@SignUpActivity) { result ->
                result.onSuccess {
                    Toast.makeText(this@SignUpActivity, "Sign Up berhasil : ${it.message}", Toast.LENGTH_SHORT).show()
                    val intent = if (it.data?.roleId?.id == 2) {
                        Intent(this@SignUpActivity, BaseTeacherActivity::class.java)
                    } else {
                        Intent(this@SignUpActivity, BaseActivity::class.java)
                    }
                    startActivity(intent)
                }
                result.onFailure {
                    Toast.makeText(this@SignUpActivity, "Sig Up gagal: ${it.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}