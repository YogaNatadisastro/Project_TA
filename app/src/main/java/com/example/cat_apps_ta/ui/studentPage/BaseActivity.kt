package com.example.cat_apps_ta.ui.studentPage

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.cat_apps_ta.R
import com.example.cat_apps_ta.databinding.ActivityBaseBinding
import com.example.cat_apps_ta.ui.studentPage.classroomStudent.ClassroomStudentFragment
import com.example.cat_apps_ta.ui.studentPage.home.HomePageStudent
import com.example.cat_apps_ta.ui.studentPage.profile.ProfileStudentFragment
import com.example.cat_apps_ta.ui.studentPage.settingStudents.SettingStudentFragment

class BaseActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBaseBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBaseBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, HomePageStudent())
            .commit()

        binding.botNavbar.setOnItemSelectedListener { item ->
            val fragment = when (item.itemId) {
                R.id.home -> HomePageStudent()
                R.id.classroom -> ClassroomStudentFragment()
                R.id.settings -> SettingStudentFragment()
                R.id.user_profile -> ProfileStudentFragment()
                else -> null
            }

            fragment?.let {
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, it)
                    .commit()
                true
            } == true
        }
    }
}