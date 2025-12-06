package com.example.cat_apps_ta.ui.signup

import android.app.DatePickerDialog
import android.content.Intent
import android.icu.util.Calendar
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.cat_apps_ta.R
import com.example.cat_apps_ta.databinding.ActivitySignupBinding
import com.example.cat_apps_ta.di.repository.MainRepository
import com.example.cat_apps_ta.ui.login.LoginActivity
import com.example.cat_apps_ta.utils.helper.Helper
import java.text.SimpleDateFormat
import java.util.Locale


class SignUpActivity : AppCompatActivity() {

    private lateinit var bind: ActivitySignupBinding

    private val viewModel: SignUpViewModel by viewModels {
        SignUpViewModelFactory(repository = MainRepository())
    }

    private val helper = Helper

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

        setupListeners()
        setupObservers()

    }

    private fun setupListeners() {

        bind.date.setOnClickListener {
            showDatePicker()
        }

        bind.signUpBtn.setOnClickListener {
            val firstName = bind.firstName.text.toString().trim()
            val lastName = bind.lastName.text.toString().trim()
            val date = bind.date.text.toString().trim()
            val userName = bind.userName.text.toString().trim()
            val email = bind.email.text.toString()
            val password = bind.password.text.toString()
            val accessCode = bind.accessCode.text.toString()
            val role = if (accessCode.isEmpty()) 2 else 1

            val error = helper.validateInput(
                firstName, lastName, date, userName, email, password
            )

            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.signUp(
                firstName, lastName, date, userName, email, password, role
            )
        }
    }

    private fun setupObservers() {
        viewModel.signUpResult.observe(this) { result ->
            result.onSuccess {
                Toast.makeText(this, "Berhasil Daftar Akun", Toast.LENGTH_SHORT).show()

                val intent = if (it.data?.roleId?.id == 2) {
                    Intent(this, LoginActivity::class.java)
                } else {
                    Intent(this, LoginActivity::class.java)
                }

                startActivity(intent)
                overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
                finish()
            }
            result.onFailure {
                Toast.makeText(this, "Gagal Daftar Akun", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val dateSetListener = DatePickerDialog.OnDateSetListener { _, year, month, dayOfMonth ->
            val selectedDate = Calendar.getInstance()
            selectedDate.set(year, month, dayOfMonth)
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            bind.date.setText(sdf.format(selectedDate.time))
        }
        DatePickerDialog(
            this,
            dateSetListener,
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }
}