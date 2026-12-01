package io.appfactory.crumbratio.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.appfactory.crumbratio.data.preferences.ThemeMode
import io.appfactory.crumbratio.ui.screens.bake.BakeToolsScreen
import io.appfactory.crumbratio.ui.screens.formulas.FormulasLibraryScreen
import io.appfactory.crumbratio.ui.screens.journal.JournalAdvisorScreen
import io.appfactory.crumbratio.ui.screens.scale.ScaleFormulaScreen
import io.appfactory.crumbratio.ui.screens.settings.SettingsScreen
import io.appfactory.crumbratio.ui.theme.CrumbRatioTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrumbRatioApp(viewModel: CrumbRatioViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.dispatch(CrumbAction.ClearStatusMessage)
    }

    val darkTheme =
        when (state.preferences.themeMode) {
            ThemeMode.SYSTEM -> isSystemInDarkTheme()
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
        }

    CrumbRatioTheme(
        darkTheme = darkTheme,
        dynamicColor = state.preferences.dynamicColor,
    ) {
        AppRoot(
            state = state,
            snackbarHostState = snackbarHostState,
            onAction = viewModel::dispatch,
            onSignIn = viewModel::signInAccount,
            onSignOut = viewModel::signOutAccount,
            onExport = { fmt -> viewModel.exportCard(context, fmt) },
            modifier = modifier,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun AppRoot(
    state: CrumbRatioUiState = CrumbRatioUiState(),
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onAction: (CrumbAction) -> Unit = {},
    onSignIn: (android.app.Activity?) -> Unit = {},
    onSignOut: () -> Unit = {},
    onExport: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.fillMaxSize().semantics { testTagsAsResourceId = true },
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "CrumbRatio",
                        style = MaterialTheme.typography.headlineSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                colors =
                TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                ),
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            CrumbBottomBar(
                activeTab = state.activeTab,
                onSelectTab = { onAction(CrumbAction.SelectTab(it)) },
            )
        },
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            when (state.activeTab) {
                CrumbTab.SCALE -> ScaleFormulaScreen(state = state, onAction = onAction)
                CrumbTab.FORMULAS -> FormulasLibraryScreen(state = state, onAction = onAction)
                CrumbTab.BAKE -> BakeToolsScreen(state = state, onAction = onAction)
                CrumbTab.JOURNAL -> JournalAdvisorScreen(state = state, onAction = onAction)
                CrumbTab.SETTINGS ->
                    SettingsScreen(
                        state = state,
                        onAction = onAction,
                        onSignIn = onSignIn,
                        onSignOut = onSignOut,
                        onExport = onExport,
                    )
            }
        }
    }
}

@Composable
private fun CrumbBottomBar(activeTab: CrumbTab, onSelectTab: (CrumbTab) -> Unit) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        CrumbTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = activeTab == tab,
                onClick = { onSelectTab(tab) },
                icon = { Icon(imageVector = iconForTab(tab), contentDescription = tab.label) },
                label = { Text(text = tab.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("nav_${tab.route}"),
            )
        }
    }
}

private fun iconForTab(tab: CrumbTab): ImageVector = when (tab) {
    CrumbTab.SCALE -> Icons.Rounded.Scale
    CrumbTab.FORMULAS -> Icons.AutoMirrored.Rounded.MenuBook
    CrumbTab.BAKE -> Icons.Rounded.LocalFireDepartment
    CrumbTab.JOURNAL -> Icons.Rounded.AutoStories
    CrumbTab.SETTINGS -> Icons.Rounded.Tune
}
