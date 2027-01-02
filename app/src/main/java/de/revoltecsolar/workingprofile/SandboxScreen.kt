package de.revoltecsolar.workingprofile

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

data class SandboxFeedback(
    val message: String,
    val isError: Boolean
)

@Composable
fun SandboxTheme(content: @Composable () -> Unit) {
    val colorScheme = if (isSystemInDarkTheme()) {
        darkColorScheme(
            primary = Color(0xFF7BD8B0),
            primaryContainer = Color(0xFF174C3B),
            errorContainer = Color(0xFF93000A)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF176B4D),
            primaryContainer = Color(0xFFD8F3E7),
            errorContainer = Color(0xFFFFDAD6)
        )
    }
    MaterialTheme(colorScheme = colorScheme, content = content)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SandboxScreen(
    snapshot: SandboxSnapshot,
    feedback: SandboxFeedback?,
    onProvision: () -> Unit,
    onOpenWhatsApp: () -> Unit,
    onOpenSandbox: () -> Unit,
    onInstallWhatsApp: () -> Unit,
    onRefresh: () -> Unit
) {
    val action = snapshot.primaryAction()
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.app_name)) })
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StatusCard(snapshot)
            if (feedback != null) {
                FeedbackCard(feedback)
            }
            SameAccountWarning()
            PrimaryAction(
                action = action,
                onProvision = onProvision,
                onOpenWhatsApp = onOpenWhatsApp,
                onOpenSandbox = onOpenSandbox,
                onInstallWhatsApp = onInstallWhatsApp
            )
            if (shouldShowSetupSteps(snapshot)) {
                SetupSteps()
            }
            Hint(snapshot)
            PrivacyCard()
            TextButton(
                onClick = onRefresh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.action_refresh))
            }
        }
    }
}

@Composable
private fun StatusCard(snapshot: SandboxSnapshot) {
    val title: String
    val body: String
    when {
        !snapshot.isManagedProfile && !snapshot.managedUsersSupported -> {
            title = stringResource(R.string.status_unsupported_title)
            body = stringResource(R.string.status_unsupported_body)
        }
        snapshot.isManagedProfile && snapshot.isProfileOwner -> {
            title = stringResource(R.string.status_owned_profile_title)
            body = stringResource(R.string.status_owned_profile_body)
        }
        snapshot.isManagedProfile -> {
            title = stringResource(R.string.status_foreign_profile_title)
            body = stringResource(R.string.status_foreign_profile_body)
        }
        snapshot.whatsAppLaunchable -> {
            title = stringResource(R.string.status_whatsapp_ready_title)
            body = stringResource(R.string.status_whatsapp_ready_body)
        }
        snapshot.hasWorkProfile -> {
            title = stringResource(R.string.status_profile_found_title)
            body = stringResource(R.string.status_profile_found_body)
        }
        else -> {
            title = stringResource(R.string.status_setup_title)
            body = stringResource(R.string.status_setup_body)
        }
    }
    InfoCard(
        title = title,
        body = body,
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
    )
}

@Composable
private fun FeedbackCard(feedback: SandboxFeedback) {
    val containerColor = if (feedback.isError) {
        MaterialTheme.colorScheme.errorContainer
    } else {
        MaterialTheme.colorScheme.primaryContainer
    }
    val contentColor = if (feedback.isError) {
        MaterialTheme.colorScheme.onErrorContainer
    } else {
        MaterialTheme.colorScheme.onPrimaryContainer
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Text(
            text = feedback.message,
            modifier = Modifier.padding(16.dp),
            color = contentColor,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun SameAccountWarning() {
    InfoCard(
        title = stringResource(R.string.warning_same_account_title),
        body = stringResource(R.string.warning_same_account_body),
        containerColor = MaterialTheme.colorScheme.errorContainer,
        contentColor = MaterialTheme.colorScheme.onErrorContainer
    )
}

@Composable
private fun PrimaryAction(
    action: SandboxAction,
    onProvision: () -> Unit,
    onOpenWhatsApp: () -> Unit,
    onOpenSandbox: () -> Unit,
    onInstallWhatsApp: () -> Unit
) {
    when (action) {
        SandboxAction.PROVISION -> ActionButton(
            text = stringResource(R.string.action_provision),
            onClick = onProvision
        )
        SandboxAction.OPEN_WHATSAPP -> ActionButton(
            text = stringResource(R.string.action_open_whatsapp),
            onClick = onOpenWhatsApp
        )
        SandboxAction.OPEN_SANDBOX -> ActionButton(
            text = stringResource(R.string.action_open_sandbox),
            onClick = onOpenSandbox
        )
        SandboxAction.INSTALL_WHATSAPP -> ActionButton(
            text = stringResource(R.string.action_install_whatsapp),
            onClick = onInstallWhatsApp
        )
        SandboxAction.NONE -> Unit
    }
}

@Composable
private fun ActionButton(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled
    ) {
        Text(text)
    }
}

@Composable
private fun SetupSteps() {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(R.string.setup_steps_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(stringResource(R.string.setup_step_one))
            Text(stringResource(R.string.setup_step_two))
            Text(stringResource(R.string.setup_step_three))
            Text(stringResource(R.string.setup_step_four))
        }
    }
}

@Composable
private fun Hint(snapshot: SandboxSnapshot) {
    val message = when {
        snapshot.isManagedProfile && snapshot.isProfileOwner &&
            !snapshot.whatsAppLaunchable && !snapshot.canInstallWhatsApp -> {
            stringResource(R.string.hint_install_unavailable)
        }
        !snapshot.isManagedProfile && snapshot.whatsAppInstalled &&
            !snapshot.whatsAppLaunchable -> {
            stringResource(R.string.hint_profile_paused)
        }
        !snapshot.isManagedProfile && snapshot.hasWorkProfile &&
            !snapshot.hasSandboxApp && !snapshot.whatsAppLaunchable -> {
            stringResource(R.string.hint_no_sandbox_app)
        }
        else -> null
    }
    if (message != null) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PrivacyCard() {
    InfoCard(
        title = stringResource(R.string.privacy_title),
        body = stringResource(R.string.privacy_body),
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun InfoCard(
    title: String,
    body: String,
    containerColor: Color,
    contentColor: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                color = contentColor,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = body,
                color = contentColor,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

private fun shouldShowSetupSteps(snapshot: SandboxSnapshot): Boolean = when {
    snapshot.whatsAppLaunchable -> false
    snapshot.isManagedProfile && !snapshot.isProfileOwner -> false
    !snapshot.isManagedProfile && !snapshot.managedUsersSupported -> false
    else -> true
}

@Preview(showBackground = true)
@Composable
fun SandboxScreenPreview() {
    SandboxTheme {
        SandboxScreen(
            snapshot = SandboxSnapshot(
                managedUsersSupported = true,
                hasWorkProfile = true,
                hasSandboxApp = true
            ),
            feedback = null,
            onProvision = {},
            onOpenWhatsApp = {},
            onOpenSandbox = {},
            onInstallWhatsApp = {},
            onRefresh = {}
        )
    }
}
