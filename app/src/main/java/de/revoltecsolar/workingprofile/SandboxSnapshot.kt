package de.revoltecsolar.workingprofile

enum class SandboxAction {
    PROVISION,
    OPEN_WHATSAPP,
    OPEN_SANDBOX,
    INSTALL_WHATSAPP,
    NONE
}

data class SandboxSnapshot(
    val managedUsersSupported: Boolean = false,
    val isManagedProfile: Boolean = false,
    val isProfileOwner: Boolean = false,
    val hasWorkProfile: Boolean = false,
    val hasSandboxApp: Boolean = false,
    val whatsAppInstalled: Boolean = false,
    val whatsAppLaunchable: Boolean = false,
    val canInstallWhatsApp: Boolean = false
)

fun SandboxSnapshot.primaryAction(): SandboxAction = when {
    isManagedProfile && isProfileOwner && whatsAppLaunchable -> SandboxAction.OPEN_WHATSAPP
    isManagedProfile && isProfileOwner && canInstallWhatsApp -> SandboxAction.INSTALL_WHATSAPP
    isManagedProfile -> SandboxAction.NONE
    !managedUsersSupported -> SandboxAction.NONE
    !hasWorkProfile -> SandboxAction.PROVISION
    whatsAppLaunchable -> SandboxAction.OPEN_WHATSAPP
    hasWorkProfile -> SandboxAction.OPEN_SANDBOX
    else -> SandboxAction.NONE
}
