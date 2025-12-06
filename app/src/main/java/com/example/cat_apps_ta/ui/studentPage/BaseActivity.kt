package com.example.cat_apps_ta.ui.studentPage

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isGone
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.example.cat_apps_ta.R
import com.example.cat_apps_ta.databinding.ActivityBaseBinding
import com.example.cat_apps_ta.ui.result.ResultFragment
import com.example.cat_apps_ta.ui.studentPage.classroomStudent.ClassroomStudentFragment
import com.example.cat_apps_ta.ui.studentPage.home.HomePageStudent
import com.example.cat_apps_ta.ui.studentPage.profile.ProfileStudentFragment
import com.example.cat_apps_ta.ui.result.ResultStudentFragment

class BaseActivity : AppCompatActivity() {

    private lateinit var binding: ActivityBaseBinding

    //Cache fragment
    private val homeFragment = HomePageStudent()
    private val classroomFragment = ClassroomStudentFragment()
    private val profileFragment = ProfileStudentFragment()
    private lateinit var resultFragment: ResultStudentFragment

    private var activeFragment: Fragment? = null

    @SuppressLint("CommitTransaction")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBaseBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val sharedPref = getSharedPreferences("MyPrefs", MODE_PRIVATE)
        val userId = sharedPref.getInt("user_id", -1)

        resultFragment = ResultStudentFragment().apply {
            arguments = Bundle().apply {
                putInt("user_id", userId)
            }
        }

        setupInsets()
        setupFragments()
        setupBottomNavigation(userId)
        setupNavbarVisibility()
    }

    private fun setupInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    @SuppressLint("CommitTransaction")
    private fun setupFragments() {
        supportFragmentManager.beginTransaction().apply {
            add(R.id.fragment_container, profileFragment, "profile").hide(profileFragment)
            add(R.id.fragment_container, classroomFragment, "classroom").hide(classroomFragment)
            add(R.id.fragment_container, resultFragment, "result").hide(resultFragment)
            add(R.id.fragment_container, homeFragment, "home")
        }.commit()
        activeFragment = homeFragment
    }

    private fun setupBottomNavigation(userId: Int) {
        binding.botNavbar.setOnItemSelectedListener { item ->
            val selectedFragment = when (item.itemId) {
                R.id.home -> homeFragment
                R.id.classroom -> classroomFragment
                R.id.exam_result -> resultFragment
                R.id.user_profile -> profileFragment
                else -> null
            }

            if (selectedFragment != null && selectedFragment != activeFragment) {
                supportFragmentManager.beginTransaction()
                    .setCustomAnimations(R.anim.slide_in_right, R.anim.slide_out_left)
                    .hide(activeFragment!!)
                    .show(selectedFragment)
                    .commit()
                activeFragment = selectedFragment
            }
            true
        }
    }

    private fun setupNavbarVisibility() {
        supportFragmentManager.registerFragmentLifecycleCallbacks(
            object : androidx.fragment.app.FragmentManager.FragmentLifecycleCallbacks() {
                override fun onFragmentResumed(fm: FragmentManager, f: Fragment) {
                    super.onFragmentResumed(fm, f)
                    if (f::class.java.simpleName == "ExamDetailFragment" ||
                        f::class.java.simpleName == "ClassroomStudentDetailFragment") {
                        binding.botNavbar.isGone = true
                    } else {
                        binding.botNavbar.isVisible = true
                    }
                }
            },
            true
        )
    }
 }