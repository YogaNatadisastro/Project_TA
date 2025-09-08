package com.example.cat_apps_ta.ui.guru

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavController
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.NavigationUI
import com.example.cat_apps_ta.R
import com.example.cat_apps_ta.databinding.ActivityBaseTeacherBinding


class BaseTeacherActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBaseTeacherBinding
    private lateinit var navController: NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBaseTeacherBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.fragment_container_teacher) as NavHostFragment
        navController = navHostFragment.navController

        binding.botNavbarTeacher.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.home -> {
                    navController.navigate(R.id.homeTeacherFragment)
                    true
                }
                R.id.classroom -> {
                    navController.navigate(R.id.classroomTeacherFragment)
                    true
                }
                R.id.settings -> {
                    navController.navigate(R.id.settingsTeacherFragment)
                    true
                }
                R.id.user_profile -> {
                    navController.navigate(R.id.profileTeacherFragment)
                    true
                }
                else -> false
            }
        }
        if (savedInstanceState == null) {
            binding.botNavbarTeacher.selectedItemId = R.id.home
        }
    }
}