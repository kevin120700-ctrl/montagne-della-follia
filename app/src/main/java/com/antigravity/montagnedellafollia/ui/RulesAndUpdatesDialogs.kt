package com.antigravity.montagnedellafollia.ui

import android.content.Context
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.antigravity.montagnedellafollia.BuildConfig
import com.antigravity.montagnedellafollia.ui.theme.*
import com.antigravity.montagnedellafollia.update.AppUpdater
import com.antigravity.montagnedellafollia.update.UpdateCheckResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun UpdateDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("updater_prefs", Context.MODE_PRIVATE) }
    var tokenInput by remember {
        mutableStateOf(prefs.getString("gh_token", "") ?: "")
    }
    var checking by remember { mutableStateOf(false) }
    var downloading by remember { mutableStateOf(false) }
    var progress by remember { mutableIntStateOf(0) }
    var result by remember { mutableStateOf<UpdateCheckResult?>(null) }
    var statusMsg by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = SlateIce),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, GlacialCyan, RoundedCornerShape(16.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Aggiornamenti App", color = GlacialCyan, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text(
                    "Versione installata: v${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})",
                    color = BrassGold,
                    fontSize = 13.sp
                )
                Text(
                    "Repository: ${BuildConfig.UPDATE_REPO}",
                    color = TextMuted,
                    fontSize = 11.sp
                )

                if (BuildConfig.UPDATE_TOKEN.isEmpty()) {
                    OutlinedTextField(
                        value = tokenInput,
                        onValueChange = {
                            tokenInput = it
                            prefs.edit().putString("gh_token", it).apply()
                        },
                        label = { Text("Token GitHub (opzionale per repo privato)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                val effectiveToken = BuildConfig.UPDATE_TOKEN.ifEmpty { tokenInput }

                if (checking) {
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = GlacialCyan)
                    Text("Controllo release su GitHub...", color = TextMuted, fontSize = 12.sp)
                }

                if (downloading) {
                    LinearProgressIndicator(
                        progress = { progress / 100f },
                        modifier = Modifier.fillMaxWidth(),
                        color = PistolGreen
                    )
                    Text("Download APK: $progress%", color = PistolGreen, fontSize = 12.sp)
                }

                result?.let { res ->
                    if (res.error != null) {
                        Text(res.error, color = CrimsonBlood, fontSize = 12.sp)
                    } else if (res.hasUpdate) {
                        Text(
                            "Nuova versione disponibile: v${res.latestVersion}!",
                            color = PistolGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        if (!res.notes.isNullOrBlank()) {
                            Text(res.notes, color = TextIce, fontSize = 12.sp, maxLines = 5)
                        }
                    } else {
                        Text("Hai già l'ultima versione disponibile (v${res.latestVersion}).", color = TextIce, fontSize = 13.sp)
                    }
                }

                statusMsg?.let {
                    Text(it, color = CrimsonBlood, fontSize = 12.sp)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Chiudi")
                    }
                    if (result?.hasUpdate == true && result?.downloadUrl != null) {
                        Button(
                            onClick = {
                                downloading = true
                                statusMsg = null
                                scope.launch {
                                    val dl = withContext(Dispatchers.IO) {
                                        AppUpdater.downloadAndInstallApk(
                                            context = context,
                                            apkUrl = result!!.downloadUrl!!,
                                            token = effectiveToken,
                                            onProgress = { progress = it }
                                        )
                                    }
                                    downloading = false
                                    dl.onFailure { statusMsg = it.message }
                                }
                            },
                            enabled = !downloading,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = PistolGreen, contentColor = DeepArctic)
                        ) { Text("Installa v${result?.latestVersion}", fontWeight = FontWeight.Bold) }
                    } else {
                        Button(
                            onClick = {
                                checking = true
                                statusMsg = null
                                scope.launch {
                                    result = withContext(Dispatchers.IO) {
                                        AppUpdater.checkLatestRelease(
                                            repo = BuildConfig.UPDATE_REPO,
                                            token = effectiveToken
                                        )
                                    }
                                    checking = false
                                }
                            },
                            enabled = !checking,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = GlacialCyan, contentColor = DeepArctic)
                        ) { Text("Verifica", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }
}
