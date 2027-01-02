package de.revoltecsolar.workingprofile

import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent

class SandboxAdminReceiver : DeviceAdminReceiver() {
    override fun onProfileProvisioningComplete(context: Context, intent: Intent) {
        val manager = context.getSystemService(DevicePolicyManager::class.java)
        val admin = component(context)
        requiredSystemPackages.forEach { packageName ->
            runCatching {
                manager.enableSystemApp(admin, packageName)
            }
        }
    }

    companion object {
        private val requiredSystemPackages = listOf(
            "com.android.vending",
            "com.google.android.gms",
            "com.google.android.gsf"
        )

        fun component(context: Context): ComponentName = ComponentName(
            context.applicationContext,
            SandboxAdminReceiver::class.java
        )
    }
}
