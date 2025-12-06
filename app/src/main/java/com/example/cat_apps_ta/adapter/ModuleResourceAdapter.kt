package com.example.cat_apps_ta.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.cat_apps_ta.di.model.module.ModulesItem
import com.example.cat_apps_ta.databinding.ItemModulSiswaListBinding

class ModuleResourceAdapter (
    private val onDownloadClicked: (ModulesItem) -> Unit
) : RecyclerView.Adapter<ModuleResourceAdapter.ViewHolder>() {

    private var resourceList = listOf<ModulesItem>()

    @SuppressLint("NotifyDataSetChanged")
    fun submitList(newList: List<ModulesItem>) {
        resourceList = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding = ItemModulSiswaListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        holder.binding(resourceList[position])
    }

    override fun getItemCount(): Int = resourceList.size

    inner class ViewHolder(val bind: ItemModulSiswaListBinding) : RecyclerView.ViewHolder(bind.root) {
        fun binding(item: ModulesItem) {
            bind.tittleSubject.text = item.moduleName ?: "Unknown Resource"
            bind.downloadPDF.setOnClickListener {
                onDownloadClicked(item)
            }
        }
    }
}