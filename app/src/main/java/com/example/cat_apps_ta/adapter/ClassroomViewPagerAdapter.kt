package com.example.cat_apps_ta.adapter

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.cat_apps_ta.ui.studentPage.classroomDetailStudent.exam.ExamClassroomFragment
import com.example.cat_apps_ta.ui.studentPage.classroomDetailStudent.module.ModuleClassroomFragment

class ClassroomViewPagerAdapter(
    fragment: Fragment,
    private val classroomId: Int,
    private val userId: Int
) : FragmentStateAdapter(fragment) {

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> ModuleClassroomFragment().apply {
                arguments = Bundle().apply {
                    putInt("classroom_id", classroomId)
                    putInt("user_id", userId)
                }
            }
            1 -> ExamClassroomFragment.newInstance(classroomId, userId)
            else -> throw IllegalStateException("Invalid position $position")
        }
    }

    override fun getItemCount(): Int = 2

}