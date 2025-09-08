package com.example.cat_apps_ta.ui.studentPage.classroomDetailStudent

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.viewpager.widget.ViewPager
import androidx.viewpager2.widget.ViewPager2
import com.example.cat_apps_ta.R
import com.example.cat_apps_ta.adapter.ClassroomDetailPagerAdapter
import com.example.cat_apps_ta.adapter.ClassroomStudentAdapter
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class ClassroomStudentDetailFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_classroom_student_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val userId = arguments?.getInt("user_id") ?: 0
        val classroomId = arguments?.getInt("classroom_id") ?: 0

        Log.d("DEBUG_DETAIL", "userId: $userId, classroomId: $classroomId")

        val adapter = ClassroomDetailPagerAdapter(this, userId, classroomId)
        val viewPager = view.findViewById<ViewPager2>(R.id.viewPager)
        viewPager.adapter = adapter


    }

}