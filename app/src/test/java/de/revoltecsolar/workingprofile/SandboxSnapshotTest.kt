package de.revoltecsolar.workingprofile

import org.junit.Assert.assertEquals
import org.junit.Test

class SandboxSnapshotTest {
    @Test
    fun `unsupported device has no primary action`() {
        val snapshot = snapshot(managedUsersSupported = false)

        assertEquals(SandboxAction.NONE, snapshot.primaryAction())
    }

    @Test
    fun `personal profile without work profile requests provisioning`() {
        val snapshot = snapshot(managedUsersSupported = true)

        assertEquals(SandboxAction.PROVISION, snapshot.primaryAction())
    }

    @Test
    fun `installed work profile app opens before sandbox setup`() {
        val snapshot = snapshot(
            managedUsersSupported = true,
            hasWorkProfile = true,
            hasSandboxApp = true,
            whatsAppLaunchable = true
        )

        assertEquals(SandboxAction.OPEN_WHATSAPP, snapshot.primaryAction())
    }

    @Test
    fun `sandbox app opens when WhatsApp is not installed`() {
        val snapshot = snapshot(
            managedUsersSupported = true,
            hasWorkProfile = true,
            hasSandboxApp = true
        )

        assertEquals(SandboxAction.OPEN_SANDBOX, snapshot.primaryAction())
    }

    @Test
    fun `paused work profile still offers opening sandbox`() {
        val snapshot = snapshot(
            managedUsersSupported = true,
            hasWorkProfile = true,
            hasSandboxApp = false,
            whatsAppInstalled = true,
            whatsAppLaunchable = false
        )

        assertEquals(SandboxAction.OPEN_SANDBOX, snapshot.primaryAction())
    }

    @Test
    fun `profile owner opens installed WhatsApp`() {
        val snapshot = snapshot(
            managedUsersSupported = true,
            isManagedProfile = true,
            isProfileOwner = true,
            whatsAppInstalled = true,
            whatsAppLaunchable = true,
            canInstallWhatsApp = true
        )

        assertEquals(SandboxAction.OPEN_WHATSAPP, snapshot.primaryAction())
    }

    @Test
    fun `profile owner installs missing WhatsApp`() {
        val snapshot = snapshot(
            managedUsersSupported = true,
            isManagedProfile = true,
            isProfileOwner = true,
            canInstallWhatsApp = true
        )

        assertEquals(SandboxAction.INSTALL_WHATSAPP, snapshot.primaryAction())
    }

    @Test
    fun `foreign managed profile cannot be taken over`() {
        val snapshot = snapshot(
            managedUsersSupported = true,
            isManagedProfile = true,
            isProfileOwner = false,
            canInstallWhatsApp = true
        )

        assertEquals(SandboxAction.NONE, snapshot.primaryAction())
    }

    private fun snapshot(
        managedUsersSupported: Boolean,
        isManagedProfile: Boolean = false,
        isProfileOwner: Boolean = false,
        hasWorkProfile: Boolean = false,
        hasSandboxApp: Boolean = false,
        whatsAppInstalled: Boolean = false,
        whatsAppLaunchable: Boolean = false,
        canInstallWhatsApp: Boolean = false
    ) = SandboxSnapshot(
        managedUsersSupported = managedUsersSupported,
        isManagedProfile = isManagedProfile,
        isProfileOwner = isProfileOwner,
        hasWorkProfile = hasWorkProfile,
        hasSandboxApp = hasSandboxApp,
        whatsAppInstalled = whatsAppInstalled,
        whatsAppLaunchable = whatsAppLaunchable,
        canInstallWhatsApp = canInstallWhatsApp
    )
}
