package com.v2ray.ang.ui.mobile

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.v2ray.ang.AppConfig
import com.v2ray.ang.R
import com.v2ray.ang.extension.toast
import com.v2ray.ang.handler.AngConfigManager
import com.v2ray.ang.handler.MmkvManager
import com.v2ray.ang.ui.mobile.base.HelperBaseComponentActivity
import com.v2ray.ang.ui.mobile.compose.AppTopBar
import com.v2ray.ang.ui.mobile.compose.NavigationBarsSpacer
import com.v2ray.ang.ui.mobile.main.MainActivity
import com.v2ray.ang.util.LogUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class OnboardingActivity : HelperBaseComponentActivity() {

    @Composable
    override fun ScreenContent() {
        OnboardingScreen(
            onSkip = { finishOnboarding() },
            onImportSubscription = {
                markOnboardingDone()
                startActivity(Intent(this, SubSettingActivity::class.java))
                finish()
            },
            onImportFile = { importConfigFromFile() },
            onDone = { finishOnboarding() }
        )
    }

    private fun markOnboardingDone() {
        MmkvManager.encodeSettings(AppConfig.PREF_ONBOARDING_DONE, true)
    }

    private fun finishOnboarding() {
        markOnboardingDone()
        finish()
    }

    private fun importConfigFromFile() {
        launchFileChooser { uri ->
            if (uri == null) return@launchFileChooser
            lifecycleScope.launch {
                val count = withContext(Dispatchers.IO) {
                    try {
                        val text = contentResolver.openInputStream(uri)
                            ?.bufferedReader()?.use { reader -> reader.readText() }
                        if (text.isNullOrBlank()) {
                            0
                        } else {
                            AngConfigManager.importBatchConfig(
                                text,
                                AppConfig.DEFAULT_SUBSCRIPTION_ID,
                                true
                            ).first
                        }
                    } catch (e: Exception) {
                        LogUtil.e(AppConfig.TAG, "Failed to import config from onboarding", e)
                        0
                    }
                }
                if (count > 0) {
                    toast(getString(R.string.title_import_config_count, count))
                } else {
                    toast(R.string.toast_failure)
                }
                markOnboardingDone()
                // MainActivity is singleTask, so this reaches onNewIntent and
                // refreshes the group list with the imported profiles.
                startActivity(
                    Intent(this@OnboardingActivity, MainActivity::class.java).apply {
                        putExtra(AppConfig.EXTRA_REFRESH_AFTER_IMPORT, true)
                    }
                )
                finish()
            }
        }
    }
}

@Composable
fun OnboardingScreen(
    onSkip: () -> Unit,
    onImportSubscription: () -> Unit,
    onImportFile: () -> Unit,
    onDone: () -> Unit
) {
    var page by remember { mutableIntStateOf(0) }
    val lastPage = 2

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            AppTopBar(
                title = stringResource(R.string.title_onboarding),
                onBackClick = onSkip
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 24.dp)
        ) {
            val title = when (page) {
                0 -> stringResource(R.string.onboarding_welcome_title)
                1 -> stringResource(R.string.onboarding_theme_title)
                else -> stringResource(R.string.onboarding_import_title)
            }
            val body = when (page) {
                0 -> stringResource(R.string.onboarding_welcome_body)
                1 -> stringResource(R.string.onboarding_theme_body)
                else -> stringResource(R.string.onboarding_import_body)
            }
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = body,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (page == lastPage) {
                        Spacer(modifier = Modifier.height(32.dp))
                        Button(
                            onClick = onImportSubscription,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(stringResource(R.string.onboarding_import_subscription))
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = onImportFile,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(stringResource(R.string.onboarding_import_file))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "${page + 1} / ${lastPage + 1}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                TextButton(onClick = onSkip) {
                    Text(stringResource(R.string.onboarding_skip))
                }
                if (page < lastPage) {
                    Button(onClick = { page += 1 }) {
                        Text(stringResource(R.string.onboarding_next))
                    }
                } else {
                    Button(onClick = onDone) {
                        Text(stringResource(R.string.onboarding_start))
                    }
                }
            }
            NavigationBarsSpacer()
        }
    }
}
