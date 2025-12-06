package com.example.cat_apps_ta.ui.studentPage.classroomDetailStudent

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.viewpager2.widget.ViewPager2
import com.example.cat_apps_ta.R
import com.example.cat_apps_ta.adapter.ClassroomViewPagerAdapter
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class ClassroomStudentDetailFragment : Fragment() {

    private lateinit var tabLayout: TabLayout
    private lateinit var viewPager: ViewPager2
    private lateinit var courseNameLabel: TextView
    private lateinit var courseDesc: TextView
    private lateinit var btnMoreDescription: Button

    private var isExpanded = false

    private var classroomId: Int = 0
    private var userId: Int = 0
    private var classroomName: String = "No Name"
    private var classroomDescription: String = "No Description"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_classroom_student_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        tabLayout = view.findViewById(R.id.tabLayout)
        viewPager = view.findViewById(R.id.viewPager)
        courseNameLabel = view.findViewById(R.id.tvCourseName)
        courseDesc = view.findViewById(R.id.tvCourseDescription)
        btnMoreDescription = view.findViewById(R.id.btnMoreDescription)

        arguments?.let { args ->
            classroomName = args.getString("class_name", classroomName)
            classroomDescription = args.getString("description", classroomDescription)
            classroomId = args.getInt("classroom_id", classroomId)
            userId = args.getInt("user_id", userId)
        }

        courseNameLabel.text = classroomName
        setShortDescription(classroomDescription)

        btnMoreDescription.setOnClickListener {
            if (isExpanded) {
                setShortDescription(classroomDescription)
            } else {
                setFullDescription(classroomDescription)
            }
            isExpanded = !isExpanded
        }

        val adapter = ClassroomViewPagerAdapter(this, classroomId, userId)
        viewPager.adapter = adapter

        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> "Modules"
                1 -> "Exams"
                else -> null
            }
        }.attach()

    }

    @SuppressLint("SetTextI18n")
    private fun setShortDescription(description: String) {
        courseDesc.text = if (description.length > 100) {
            description.substring(0,100) + "..."
        } else description
        btnMoreDescription.text = "More"
    }

    @SuppressLint("SetTextI18n")
    private fun setFullDescription(description: String) {
        courseDesc.text = description
        btnMoreDescription.text = "Less"
    }

}