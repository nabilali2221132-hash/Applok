package com.example.applocker

import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.switchmaterial.SwitchMaterial

class AppListAdapter(
    private val apps: List<ApplicationInfo>,
    private val pm: PackageManager,
    private val securityManager: SecurityManager
) : RecyclerView.Adapter<AppListAdapter.AppViewHolder>() {

    class AppViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val icon: ImageView = view.findViewById(R.id.ivAppIcon)
        val name: TextView = view.findViewById(R.id.tvAppName)
        val switchLock: SwitchMaterial = view.findViewById(R.id.switchAppLock)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_app, parent, false)
        return AppViewHolder(view)
    }

    override fun onBindViewHolder(holder: AppViewHolder, position: Int) {
        val app = apps[position]
        holder.name.text = pm.getApplicationLabel(app)
        holder.icon.setImageDrawable(pm.getApplicationIcon(app))

        holder.switchLock.setOnCheckedChangeListener(null)
        holder.switchLock.isChecked = securityManager.isAppLocked(app.packageName)

        holder.switchLock.setOnCheckedChangeListener { _, isChecked ->
            securityManager.toggleAppLock(app.packageName, isChecked)
        }
    }

    override fun getItemCount(): Int = apps.size
}
