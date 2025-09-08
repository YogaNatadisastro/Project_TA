package com.example.cat_apps_ta.adapter

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.cat_apps_ta.databinding.ItemModulListBinding
import com.example.cat_apps_ta.di.model.module.ModuleResourceResponse
import com.example.cat_apps_ta.di.model.module.ResourcesItem
import androidx.core.net.toUri

class ModuleResourceAdapter : RecyclerView.Adapter<ModuleResourceAdapter.ViewHolder>() {

    private var resourceList = listOf<ResourcesItem>()

    @SuppressLint("NotifyDataSetChanged")
    fun submitList(newList: List<ResourcesItem>) {
        resourceList = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding = ItemModulListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        holder.binding(resourceList[position])
    }

    override fun getItemCount(): Int = resourceList.size

    inner class ViewHolder(val bind: ItemModulListBinding) : RecyclerView.ViewHolder(bind.root) {
        @SuppressLint("QueryPermissionsNeeded")
        fun binding(item: ResourcesItem) {
            bind.moduleName.text = item.resourceName
            bind.seeFileModule.setOnClickListener {
                val context = bind.root.context
                item.resourcePath?.let { path ->
                    val intent = Intent(Intent.ACTION_VIEW).apply {
                        data = path.toUri()
                    }
                    if (intent.resolveActivity(context.packageManager) != null) {
                        context.startActivity(intent)
                    }
                }
            }
        }
    }



}