package com.example.cat_apps_ta.ui.guru

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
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
            val currentDestination = navController.currentDestination?.id
            val navOptionsBuilder = androidx.navigation.navOptions {
                anim {
                    enter = R.anim.slide_in_right
                    exit = R.anim.slide_out_left
                    popEnter = R.anim.slide_in_left
                    popExit = R.anim.slide_out_right
                }
                launchSingleTop = true
            }

            when (item.itemId) {
                R.id.home -> {
                    if (currentDestination != R.id.homeTeacherFragment) {
                        navController.navigate(R.id.homeTeacherFragment, null, navOptionsBuilder)
                    }
                    true
                }
                R.id.classroom -> {
                    if (currentDestination != R.id.classroomTeacherFragment) {
                        navController.navigate(R.id.classroomTeacherFragment, null, navOptionsBuilder)
                    }
                    true
                }
                R.id.exam_result -> {
                    if (currentDestination != R.id.resultFragment) {
                        navController.navigate(R.id.resultFragment, null, navOptionsBuilder)
                    }
                    true
                }
                R.id.user_profile -> {
                    if (currentDestination != R.id.profileTeacherFragment) {
                        navController.navigate(R.id.profileTeacherFragment, null, navOptionsBuilder)
                    }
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