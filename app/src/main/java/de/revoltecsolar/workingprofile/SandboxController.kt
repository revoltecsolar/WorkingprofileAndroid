package de.revoltecsolar.workingprofile

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherActivityInfo
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Process
import android.os.UserHandle
import android.os.UserManager

class SandboxController(context: Context) {
    private val appContext = context.applicationContext
    private val packageManager = appContext.packageManager
    private val devicePolicyManager = appContext.getSystemService(DevicePolicyManager::class.java)
    private val launcherApps = appContext.getSystemService(LauncherApps::class.java)
    private val userManager = appContext.getSystemService(UserManager::class.java)

    fun snapshot(): SandboxSnapshot {
        val managedProfile = userManager.isManagedProfile
        val profileOwner = devicePolicyManager.isProfileOwnerApp(appContext.packageName)
        val workProfiles = if (managedProfile) emptyList() else accessibleWorkProfiles()
        val crossProfileWhatsApp = if (managedProfile) {
            null
        } else {
            findActivity(WHATSAPP_BUSINESS_PACKAGE, workProfiles)
        }
        val localWhatsAppIntent = if (managedProfile) {
            packageManager.getLaunchIntentForPackage(WHATSAPP_BUSINESS_PACKAGE)
        } else {
            null
        }
        val crossProfileWhatsAppInstalled = workProfiles.any { profile ->
            isPackageEnabled(WHATSAPP_BUSINESS_PACKAGE, profile)
        }
        val localWhatsAppInstalled = managedProfile && isPackageInstalled(WHATSAPP_BUSINESS_PACKAGE)

        return SandboxSnapshot(
            managedUsersSupported = packageManager.hasSystemFeature(PackageManager.FEATURE_MANAGED_USERS),
            isManagedProfile = managedProfile,
            isProfileOwner = profileOwner,
            hasWorkProfile = workProfiles.isNotEmpty(),
            hasSandboxApp = !managedProfile && workProfiles.any { profile ->
                isPackageEnabled(appContext.packageName, profile)
            },
            whatsAppInstalled = localWhatsAppInstalled || crossProfileWhatsAppInstalled,
            whatsAppLaunchable = localWhatsAppIntent != null || crossProfileWhatsApp != null,
            canInstallWhatsApp = managedProfile && profileOwner && storeIntent() != null
        )
    }

    fun provisioningIntent(): Intent? {
        if (userManager.isManagedProfile ||
            !packageManager.hasSystemFeature(PackageManager.FEATURE_MANAGED_USERS)
        ) {
            return null
        }
        val intent = Intent(DevicePolicyManager.ACTION_PROVISION_MANAGED_PROFILE).putExtra(
            DevicePolicyManager.EXTRA_PROVISIONING_DEVICE_ADMIN_COMPONENT_NAME,
            SandboxAdminReceiver.component(appContext)
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.putExtra(DevicePolicyManager.EXTRA_PROVISIONING_ALLOW_OFFLINE, true)
        }
        return intent.takeIf { it.resolveActivity(packageManager) != null }
    }

    fun launchWhatsApp(): Boolean {
        if (userManager.isManagedProfile) {
            val intent = packageManager.getLaunchIntentForPackage(WHATSAPP_BUSINESS_PACKAGE)
                ?: return false
            return startActivity(intent)
        }
        val target = findActivity(WHATSAPP_BUSINESS_PACKAGE, accessibleWorkProfiles())
            ?: return false
        return startCrossProfileActivity(target)
    }

    fun launchSandboxApp(): Boolean {
        if (userManager.isManagedProfile) return false
        val profile = accessibleWorkProfiles().firstOrNull() ?: return false
        val component = ComponentName(appContext, MainActivity::class.java)
        return startCrossProfileActivity(component, profile)
    }

    fun openWhatsAppStoreListing(): Boolean {
        if (!userManager.isManagedProfile ||
            !devicePolicyManager.isProfileOwnerApp(appContext.packageName)
        ) {
            return false
        }
        val intent = storeIntent() ?: return false
        return startActivity(intent)
    }

    private fun accessibleWorkProfiles(): List<UserHandle> = runCatching {
        userManager.userProfiles.filter { it != Process.myUserHandle() }
    }.getOrDefault(emptyList())

    private fun findActivity(
        packageName: String,
        profiles: List<UserHandle>
    ): CrossProfileActivity? {
        profiles.forEach { profile ->
            val activity = runCatching {
                launcherApps.getActivityList(packageName, profile).firstOrNull()
            }.getOrNull()
            if (activity != null) {
                return CrossProfileActivity(activity, profile)
            }
        }
        return null
    }

    private fun startCrossProfileActivity(target: CrossProfileActivity): Boolean =
        startCrossProfileActivity(target.activity.componentName, target.user)

    private fun startCrossProfileActivity(component: ComponentName, user: UserHandle): Boolean = runCatching {
        launcherApps.startMainActivity(
            component,
            user,
            null,
            null
        )
    }.isSuccess

    private fun isPackageEnabled(packageName: String, profile: UserHandle): Boolean = runCatching {
        launcherApps.isPackageEnabled(packageName, profile)
    }.getOrDefault(false)

    private fun storeIntent(): Intent? {
        val marketIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("market://details?id=$WHATSAPP_BUSINESS_PACKAGE")
        ).setPackage(PLAY_STORE_PACKAGE)
        if (marketIntent.resolveActivity(packageManager) != null) {
            return marketIntent
        }
        val webIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://play.google.com/store/apps/details?id=$WHATSAPP_BUSINESS_PACKAGE")
        ).setPackage(PLAY_STORE_PACKAGE)
        return webIntent.takeIf { it.resolveActivity(packageManager) != null }
    }

    private fun startActivity(intent: Intent): Boolean = runCatching {
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        appContext.startActivity(intent)
    }.isSuccess

    private fun isPackageInstalled(packageName: String): Boolean = runCatching {
        packageManager.getPackageInfo(packageName, 0)
        true
    }.getOrDefault(false)

    private data class CrossProfileActivity(
        val activity: LauncherActivityInfo,
        val user: UserHandle
    )

    companion object {
        private const val WHATSAPP_BUSINESS_PACKAGE = "com.whatsapp.w4b"
        private const val PLAY_STORE_PACKAGE = "com.android.vending"
    }
}
