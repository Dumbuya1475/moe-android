package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.example.ui.theme.MoeAmberAccent
import com.example.ui.theme.MoeBorderSubtle
import com.example.ui.theme.MoeInkDark
import com.example.ui.theme.MoeInkMuted
import com.example.ui.theme.MoeLavenderChip
import com.example.ui.theme.MoeMatchCoral
import com.example.ui.theme.MoeMatchMint
import com.example.ui.theme.MoeNavy
import com.example.ui.theme.MoeProgressGreen
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

private const val AUTH_TAG = "MoeGoogleAuth"

private tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
fun GoogleAccountSyncCard(
    signedInEmail: String?,
    signedInName: String?,
    isSyncing: Boolean,
    syncMessage: String?,
    onAuthChanged: () -> Unit,
    onBackupNow: () -> Unit,
    onRestoreBackup: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var autoAttempted by remember { mutableStateOf(false) }

    val webClientId = remember(context) {
        val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        if (resId != 0) context.getString(resId) else ""
    }

    // Silent auto sign-in check only if not yet signed in and activity is valid
    LaunchedEffect(signedInEmail) {
        if (signedInEmail == null && !autoAttempted && webClientId.isNotBlank()) {
            autoAttempted = true
            val activity = context.findActivity() ?: return@LaunchedEffect
            try {
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(true)
                    .setServerClientId(webClientId)
                    .setAutoSelectEnabled(true)
                    .build()
                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()
                val result = credentialManager.getCredential(request = request, context = activity)
                val credential = result.credential
                if (credential is CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    val tokenCred = GoogleIdTokenCredential.createFrom(credential.data)
                    val firebaseCred = GoogleAuthProvider.getCredential(tokenCred.idToken, null)
                    Firebase.auth.signInWithCredential(firebaseCred).await()
                    onAuthChanged()
                }
            } catch (_: NoCredentialException) {
                // Expected when user has not previously signed in; stay seamlessly offline
            } catch (_: GetCredentialCancellationException) {
                // User dismissed silent prompt
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.d(AUTH_TAG, "Silent Google Sign-In unavailable: ${e.message}")
            }
        }
    }

    fun startInteractiveSignIn() {
        val activity = context.findActivity()
        if (activity == null) {
            authError = "Could not open sign-in right now."
            return
        }
        if (webClientId.isBlank()) {
            authError = "Google Sign-In is not configured for this build."
            return
        }
        isSigningIn = true
        authError = null
        scope.launch {
            try {
                val signInOption = GetSignInWithGoogleOption.Builder(webClientId).build()
                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(signInOption)
                    .build()
                val result = credentialManager.getCredential(request = request, context = activity)
                val credential = result.credential
                if (credential is CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    val tokenCred = GoogleIdTokenCredential.createFrom(credential.data)
                    val firebaseCred = GoogleAuthProvider.getCredential(tokenCred.idToken, null)
                    Firebase.auth.signInWithCredential(firebaseCred).await()
                    onAuthChanged()
                } else {
                    authError = "Unexpected sign-in credential received."
                }
            } catch (_: GetCredentialCancellationException) {
                // User canceled gracefully; no error needed
            } catch (e: GetCredentialException) {
                Log.e(AUTH_TAG, "Credential Manager error", e)
                authError = e.localizedMessage ?: "Google Sign-In failed. You can keep using MOE offline."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(AUTH_TAG, "Firebase Google Sign-In failed", e)
                authError = e.localizedMessage ?: "Could not connect to Google right now."
            } finally {
                isSigningIn = false
            }
        }
    }

    fun signOut() {
        scope.launch {
            withContext(NonCancellable) {
                runCatching {
                    Firebase.auth.signOut()
                    credentialManager.clearCredentialState(ClearCredentialStateRequest())
                }
                onAuthChanged()
            }
        }
    }

    val isSignedIn = !signedInEmail.isNullOrBlank()
    Surface(
        color = if (isSignedIn) MoeMatchMint.copy(alpha = 0.2f) else MoeLavenderChip,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            1.dp,
            if (isSignedIn) MoeProgressGreen.copy(alpha = 0.6f) else MoeBorderSubtle,
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("google_sync_card"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = if (isSignedIn) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                    contentDescription = null,
                    tint = if (isSignedIn) MoeProgressGreen else MoeNavy,
                    modifier = Modifier.size(24.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(
                            if (isSignedIn) R.string.cloud_backup_connected_title else R.string.cloud_backup_optional_title,
                        ),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MoeInkDark,
                    )
                    Text(
                        text = if (isSignedIn) {
                            listOfNotNull(signedInName, signedInEmail).joinToString(" · ")
                        } else {
                            stringResource(R.string.cloud_backup_offline_sub)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MoeInkMuted,
                    )
                }
            }

            if (isSignedIn) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = onBackupNow,
                        enabled = !isSyncing,
                        colors = ButtonDefaults.buttonColors(containerColor = MoeNavy),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("cloud_backup_now_btn"),
                    ) {
                        if (isSyncing) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp),
                            )
                        } else {
                            Icon(Icons.Rounded.CloudUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.cloud_backup_now_btn), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onRestoreBackup,
                        enabled = !isSyncing,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("cloud_restore_btn"),
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, tint = MoeNavy, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.cloud_restore_btn), color = MoeNavy, fontWeight = FontWeight.Bold)
                    }
                }
                OutlinedButton(
                    onClick = { signOut() },
                    border = BorderStroke(1.dp, MoeBorderSubtle),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("cloud_sign_out_btn"),
                ) {
                    Icon(Icons.Rounded.Logout, contentDescription = null, tint = MoeInkMuted, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.cloud_sign_out_btn), color = MoeInkMuted)
                }
            } else {
                Button(
                    onClick = { startInteractiveSignIn() },
                    enabled = !isSigningIn,
                    colors = ButtonDefaults.buttonColors(containerColor = MoeAmberAccent),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("cloud_google_sign_in_btn"),
                ) {
                    if (isSigningIn) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = stringResource(R.string.cloud_sign_in_google_btn),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            if (!syncMessage.isNullOrBlank()) {
                Text(
                    text = syncMessage,
                    style = MaterialTheme.typography.labelMedium,
                    color = MoeNavy,
                )
            }
            if (!authError.isNullOrBlank()) {
                Text(
                    text = authError!!,
                    style = MaterialTheme.typography.labelMedium,
                    color = MoeMatchCoral,
                )
            }
        }
    }
}
