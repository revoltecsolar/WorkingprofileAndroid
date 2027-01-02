package de.revoltecsolar.workingprofile

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class MainActivity : ComponentActivity() {
    private lateinit var controller: SandboxController
    private var snapshot by mutableStateOf(SandboxSnapshot())
    private var feedback by mutableStateOf<SandboxFeedback?>(null)

    private val provisioningLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val accepted = result.resultCode == Activity.RESULT_OK
        feedback = SandboxFeedback(
            message = getString(
                if (accepted) {
                    R.string.feedback_provisioning_accepted
                } else {
                    R.string.feedback_provisioning_cancelled
                }
            ),
            isError = !accepted
        )
        refreshSnapshot()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        controller = SandboxController(this)
        refreshSnapshot()
        setContent {
            SandboxTheme {
                SandboxScreen(
                    snapshot = snapshot,
                    feedback = feedback,
                    onProvision = ::provisionSandbox,
                    onOpenWhatsApp = {
                        runAction(R.string.error_open_whatsapp, controller::launchWhatsApp)
                    },
                    onOpenSandbox = {
                        runAction(R.string.error_open_sandbox, controller::launchSandboxApp)
                    },
                    onInstallWhatsApp = {
                        runAction(
                            R.string.error_install_whatsapp,
                            controller::openWhatsAppStoreListing
                        )
                    },
                    onRefresh = {
                        feedback = null
                        refreshSnapshot()
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::controller.isInitialized) {
            refreshSnapshot()
        }
    }

    private fun provisionSandbox() {
        val intent = controller.provisioningIntent()
        if (intent == null) {
            feedback = SandboxFeedback(
                getString(R.string.error_provisioning_unavailable),
                isError = true
            )
            return
        }
        feedback = null
        provisioningLauncher.launch(intent)
    }

    private fun runAction(errorMessage: Int, action: () -> Boolean) {
        val succeeded = action()
        feedback = if (succeeded) {
            null
        } else {
            SandboxFeedback(getString(errorMessage), isError = true)
        }
        refreshSnapshot()
    }

    private fun refreshSnapshot() {
        snapshot = controller.snapshot()
    }
}
