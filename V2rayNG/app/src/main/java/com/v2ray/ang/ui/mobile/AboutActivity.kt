package com.v2ray.ang.ui.mobile

import android.content.Intent
import android.os.Bundle
import android.webkit.WebView
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.v2ray.ang.AppConfig
import com.v2ray.ang.R
import com.v2ray.ang.extension.toast
import com.v2ray.ang.ui.TranslatorsActivity
import com.v2ray.ang.ui.mobile.base.BaseComponentActivity
import com.v2ray.ang.ui.mobile.compose.AppTopBar
import com.v2ray.ang.ui.mobile.compose.NavigationBarsSpacer
import com.v2ray.ang.ui.mobile.compose.SettingsGroupCard
import com.v2ray.ang.ui.mobile.compose.SettingsGroupDivider
import com.v2ray.ang.ui.mobile.compose.SettingsMenuItem
import com.v2ray.ang.ui.mobile.compose.VersionInfoBlock
import com.v2ray.ang.vm.AboutViewModel

class AboutActivity : BaseComponentActivity() {

    private val viewModel: AboutViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    @Composable
    override fun ScreenContent() {
        AboutScreen(
            viewModel = viewModel,
            onBackClick = { finish() },
            onTranslatorsClick = {
                startActivity(Intent(this, TranslatorsActivity::class.java))
            }
        )
    }
}

@Composable
fun AboutScreen(
    viewModel: AboutViewModel,
    onBackClick: () -> Unit,
    onTranslatorsClick: () -> Unit
) {
    val context = LocalContext.current
    var showOssDialog by remember { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            AppTopBar(
                title = stringResource(R.string.title_about),
                onBackClick = onBackClick,
                largeTitle = true
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            SettingsGroupCard(modifier = Modifier.padding(top = 8.dp)) {
                SettingsMenuItem(
                    icon = painterResource(R.drawable.ic_source_code_24dp),
                    title = stringResource(R.string.title_source_code),
                    onClick = { viewModel.openSourceCodeUrl(context) }
                )
                SettingsGroupDivider(startPadding = 60.dp)
                SettingsMenuItem(
                    icon = painterResource(R.drawable.license_24px),
                    title = stringResource(R.string.title_oss_license),
                    onClick = { showOssDialog = true }
                )
                SettingsGroupDivider(startPadding = 60.dp)
                SettingsMenuItem(
                    icon = painterResource(R.drawable.ic_translate_24dp),
                    title = stringResource(R.string.title_translators),
                    onClick = onTranslatorsClick
                )
                SettingsGroupDivider(startPadding = 60.dp)
                SettingsMenuItem(
                    icon = painterResource(R.drawable.ic_feedback_24dp),
                    title = stringResource(R.string.title_pref_feedback),
                    onClick = { viewModel.openIssuesUrl(context) }
                )
                SettingsGroupDivider(startPadding = 60.dp)
                SettingsMenuItem(
                    icon = painterResource(R.drawable.ic_telegram_24dp),
                    title = stringResource(R.string.title_tg_channel),
                    onClick = { viewModel.openTelegramChannelUrl(context) }
                )
                SettingsGroupDivider(startPadding = 60.dp)
                SettingsMenuItem(
                    icon = painterResource(R.drawable.ic_privacy_24dp),
                    title = stringResource(R.string.title_privacy_policy),
                    onClick = { viewModel.openPrivacyPolicyUrl(context) }
                )
            }
            SettingsGroupCard(modifier = Modifier.padding(top = 24.dp)) {
                SettingsMenuItem(
                    title = stringResource(R.string.title_custom_author),
                    subtitle = stringResource(R.string.summary_custom_author),
                    onClick = { viewModel.openCustomGithubUrl(context) }
                )
                SettingsGroupDivider()
                SettingsMenuItem(
                    title = stringResource(R.string.title_custom_github),
                    subtitle = AppConfig.CUSTOM_GITHUB_URL,
                    onClick = { viewModel.openCustomGithubUrl(context) }
                )
            }
            Text(
                text = stringResource(R.string.title_sponsor_crypto),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 16.dp, top = 24.dp, end = 16.dp, bottom = 4.dp)
            )
            Text(
                text = stringResource(R.string.summary_sponsor_crypto),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp, top = 6.dp, end = 16.dp, bottom = 10.dp)
            )
            val xrpNote = stringResource(R.string.summary_sponsor_xrp_note)
            SettingsGroupCard {
                viewModel.sponsorAddresses.forEachIndexed { index, (chain, address) ->
                    if (index > 0) {
                        SettingsGroupDivider()
                    }
                    SettingsMenuItem(
                        title = chain,
                        subtitle = if (chain == "XRP") "$address ($xrpNote)" else address,
                        onClick = {
                            viewModel.copySponsorAddress(context, address)
                            context.toast(R.string.toast_copied_to_clipboard)
                        }
                    )
                }
            }
            VersionInfoBlock(
                versionText = viewModel.versionText,
                appIdText = viewModel.appIdText
            )
            NavigationBarsSpacer()
        }
    }

    if (showOssDialog) {
        AlertDialog(
            onDismissRequest = { showOssDialog = false },
            title = { Text(stringResource(R.string.title_oss_license)) },
            text = {
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            loadUrl("file:///android_asset/open_source_licenses.html")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 300.dp)
                )
            },
            confirmButton = {
                TextButton(onClick = { showOssDialog = false }) {
                    Text(stringResource(R.string.action_ok))
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.padding(bottom = 60.dp)
        )
    }
}
