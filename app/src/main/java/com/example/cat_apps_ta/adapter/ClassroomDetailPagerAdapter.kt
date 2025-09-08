package com.example.cat_apps_ta.adapter

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.cat_apps_ta.ui.studentPage.classroomDetailStudent.description.DescriptionClassroomFragment

class ClassroomDetailPagerAdapter(
    fragment: Fragment,
    private val userId: Int,
    private val classroomId: Int
) : FragmentStateAdapter(fragment) {

    override fun createFragment(position: Int): Fragment {
        return when(position) {
            0 -> {
                val fragment = DescriptionClassroomFragment()
                val bundle = Bundle().apply {
                    putInt("user_id", userId)
                    putInt("classroom_id", classroomId)
                }
                fragment.arguments = bundle
                fragment
            }
            else -> throw IllegalStateException("Invalid position $position")
        }
    }

    override fun getItemCount(): Int = 1

}