package com.rifsxd.ksunext.ui.screen

import com.rifsxd.ksunext.ui.navigation.*

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeveloperMode
import androidx.compose.material.icons.filled.Web
import androidx.compose.material.icons.filled.Coronavirus
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.rifsxd.ksunext.ui.component.AppTopBar
import com.rifsxd.ksunext.ui.LocalNavBarEnabled
import com.rifsxd.ksunext.ui.LocalScrollState
import com.rifsxd.ksunext.ui.rememberScrollConnection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.content.edit
import androidx.lifecycle.compose.dropUnlessResumed
import com.rifsxd.ksunext.Natives
import com.rifsxd.ksunext.R
import com.rifsxd.ksunext.ksuApp
import com.rifsxd.ksunext.ui.component.SwitchItem
import com.rifsxd.ksunext.ui.component.stackShape
import com.rifsxd.ksunext.ui.util.*

/**
 * @author rifsxd
 * @date 2025/6/15.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeveloperScreen(navigator: DestinationsNavigator) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    // Bottom bar scroll tracking
    val bottomBarScrollState = LocalScrollState.current
    val bottomBarScrollConnection = if (bottomBarScrollState != null) {
        rememberScrollConnection(
            isScrollingDown = bottomBarScrollState.isScrollingDown,
            scrollOffset = bottomBarScrollState.scrollOffset,
            previousScrollOffset = bottomBarScrollState.previousScrollOffset,
            threshold = 30f
        )
    } else null
    val snackBarHost = LocalSnackbarHost.current

    val isManager = Natives.isManager
    val ksuVersion = if (isManager) Natives.version else null

    val scrollState = LocalScrollState.current
    val navBarEnabled = LocalNavBarEnabled.current
    val isNavBarHidden = (scrollState?.isScrollingDown?.value ?: false) || (navBarEnabled?.value == false)
    val navBarPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + if (isNavBarHidden) 0.dp else 112.dp

    Scaffold(
        topBar = {
            TopBar(
                onBack = dropUnlessResumed { navigator.popBackStack() },
                scrollBehavior = scrollBehavior
            )
        },
        snackbarHost = { SnackbarHost(snackBarHost, modifier = Modifier.padding(bottom = navBarPadding)) },
        contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .padding(paddingValues)
                .let { modifier ->
                    if (bottomBarScrollConnection != null) {
                        modifier
                            .nestedScroll(bottomBarScrollConnection)
                            .nestedScroll(scrollBehavior.nestedScrollConnection)
                    } else {
                        modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
                    }
                }
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 16.dp + navBarPadding),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val context = LocalContext.current
            val scope = rememberCoroutineScope()
            val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

            // --- Developer Options Switch ---
            var developerOptionsEnabled by rememberSaveable {
                mutableStateOf(
                    prefs.getBoolean("enable_developer_options", false)
                )
            }
            if (ksuVersion != null) {
                SwitchItem(
                    icon = Icons.Filled.DeveloperMode,
                    title = stringResource(id = R.string.enable_developer_options),
                    summary = stringResource(id = R.string.enable_developer_options_summary),
                    checked = developerOptionsEnabled,
                    shape = stackShape(isFirst = true)
                ) {
                    prefs.edit { putBoolean("enable_developer_options", it) }
                    developerOptionsEnabled = it
                }
            }

            var enableWebDebugging by rememberSaveable {
                mutableStateOf(
                    prefs.getBoolean("enable_web_debugging", false)
                )
            }
            if (ksuVersion != null) {
                SwitchItem(
                    enabled = developerOptionsEnabled,
                    icon = Icons.Filled.Web,
                    title = stringResource(id = R.string.enable_web_debugging),
                    summary = stringResource(id = R.string.enable_web_debugging_summary),
                    checked = enableWebDebugging,
                    shape = stackShape()
                ) {
                    prefs.edit { putBoolean("enable_web_debugging", it) }
                    enableWebDebugging = it
                }
            }

            var softRebootAfterModuleFlash by rememberSaveable {
                mutableStateOf(prefs.getBoolean("soft_reboot_after_module_flash", false))
            }
            if (ksuVersion != null) {
                SwitchItem(
                    icon = Icons.Filled.Refresh,
                    title = stringResource(R.string.soft_reboot_after_module_flash),
                    summary = stringResource(R.string.soft_reboot_after_module_flash_summary),
                    checked = softRebootAfterModuleFlash,
                    shape = stackShape()
                ) { checked ->
                    prefs.edit { putBoolean("soft_reboot_after_module_flash", checked) }
                    softRebootAfterModuleFlash = checked
                }
            }

            var isRiskEnabled by rememberSaveable {
                mutableStateOf(getRiskStatus() == true)
            }

            SwitchItem(
                icon = Icons.Filled.Coronavirus,
                title = stringResource(R.string.enable_risk),
                summary = stringResource(R.string.enable_risk_summary),
                checked = isRiskEnabled,
                shape = stackShape(isFirst = ksuVersion == null, isLast = true)
            ) { checked ->
                if (setRisk(checked)) {
                    isRiskEnabled = getRiskStatus() == true
                }
            }

            HorizontalDivider(modifier = Modifier.padding(top = 8.dp))
            Text(
                text = stringResource(R.string.developer_home_debug_section),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
            )

            DebugSwitchItem(
                prefKey = "debug_home_kernel_install",
                titleRes = R.string.debug_force_kernel_update,
                summaryRes = R.string.debug_force_kernel_update_summary,
                shape = stackShape(isFirst = true)
            )
            DebugSwitchItem(
                prefKey = "debug_home_kernel_gki",
                titleRes = R.string.debug_force_kernel_update_gki,
                summaryRes = R.string.debug_force_kernel_update_gki_summary,
                shape = stackShape()
            )
            DebugSwitchItem(
                prefKey = "debug_home_manager_update",
                titleRes = R.string.debug_force_manager_update,
                summaryRes = R.string.debug_force_manager_update_summary,
                shape = stackShape()
            )
            DebugSwitchItem(
                prefKey = "debug_home_lkm_update",
                titleRes = R.string.debug_force_lkm_update,
                summaryRes = R.string.debug_force_lkm_update_summary,
                shape = stackShape()
            )
            DebugSwitchItem(
                prefKey = "debug_home_grant_root",
                titleRes = R.string.debug_force_grant_root,
                summaryRes = R.string.debug_force_grant_root_summary,
                shape = stackShape()
            )
            DebugSwitchItem(
                prefKey = "debug_home_app_update",
                titleRes = R.string.debug_force_app_update,
                summaryRes = R.string.debug_force_app_update_summary,
                shape = stackShape()
            )
            DebugSwitchItem(
                prefKey = "debug_home_sucompat",
                titleRes = R.string.debug_force_sucompat,
                summaryRes = R.string.debug_force_sucompat_summary,
                shape = stackShape()
            )
            DebugSwitchItem(
                prefKey = "debug_home_jailbreak",
                titleRes = R.string.debug_force_jailbreak,
                summaryRes = R.string.debug_force_jailbreak_summary,
                shape = stackShape()
            )
            DebugSwitchItem(
                prefKey = "debug_home_custom_lkm",
                titleRes = R.string.debug_force_custom_lkm,
                summaryRes = R.string.debug_force_custom_lkm_summary,
                shape = stackShape()
            )
            DebugSwitchItem(
                prefKey = "debug_home_not_installed",
                titleRes = R.string.debug_force_not_installed,
                summaryRes = R.string.debug_force_not_installed_summary,
                shape = stackShape()
            )
            DebugSwitchItem(
                prefKey = "debug_home_failure_tip",
                titleRes = R.string.debug_force_failure_tip,
                summaryRes = R.string.debug_force_failure_tip_summary,
                shape = stackShape(isLast = true)
            )
        }
    }
}

@Composable
private fun DebugSwitchItem(
    prefKey: String,
    titleRes: Int,
    summaryRes: Int,
    shape: Shape
) {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
    var checked by rememberSaveable { mutableStateOf(prefs.getBoolean(prefKey, false)) }
    SwitchItem(
        icon = Icons.Filled.Warning,
        title = stringResource(id = titleRes),
        summary = stringResource(id = summaryRes),
        checked = checked,
        shape = shape
    ) { newValue ->
        prefs.edit { putBoolean(prefKey, newValue) }
        checked = newValue
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopBar(
    onBack: () -> Unit = {},
    scrollBehavior: TopAppBarScrollBehavior? = null
) {
    AppTopBar(
        title = { Text(
                text = stringResource(R.string.developer),
                fontWeight = FontWeight.Black,
            ) }, navigationIcon = {
            IconButton(
                onClick = onBack
            ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null) }
        },
        scrollBehavior = scrollBehavior
    )
}

@Preview
@Composable
private fun DeveloperPreview() {
    DeveloperScreen(EmptyDestinationsNavigator)
}
