package io.appfactory.crumbratio.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Color
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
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
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.appfactory.crumbratio.R
import io.appfactory.crumbratio.data.preferences.ThemeMode
import io.appfactory.crumbratio.platform.AccountState
import io.appfactory.crumbratio.ui.components.LocalHapticsEnabled
import io.appfactory.crumbratio.ui.screens.auth.AuthScreen
import io.appfactory.crumbratio.ui.screens.auth.ReauthenticateDialog
import io.appfactory.crumbratio.ui.screens.bake.BakeToolsScreen
import io.appfactory.crumbratio.ui.screens.formulas.FormulasLibraryScreen
import io.appfactory.crumbratio.ui.screens.journal.JournalAdvisorScreen
import io.appfactory.crumbratio.ui.screens.scale.ScaleFormulaScreen
import io.appfactory.crumbratio.ui.screens.settings.SettingsScreen
import io.appfactory.crumbratio.ui.screens.subscription.SubscriptionScreen
import io.appfactory.crumbratio.ui.theme.CrumbRatioTheme

@Composable
fun CrumbRatioApp(viewModel: CrumbRatioViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val view = LocalView.current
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

    val componentActivity = context.findComponentActivity()
    if (!view.isInEditMode) {
        DisposableEffect(componentActivity, view, darkTheme) {
            val barStyle =
                SystemBarStyle.auto(
                    lightScrim = Color.TRANSPARENT,
                    darkScrim = Color.TRANSPARENT,
                ) { darkTheme }
            componentActivity?.enableEdgeToEdge(
                statusBarStyle = barStyle,
                navigationBarStyle = barStyle,
            )
            (componentActivity?.window ?: (view.context as? Activity)?.window)?.let { window ->
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
            onDispose {}
        }
    }

    CrumbRatioTheme(
        darkTheme = darkTheme,
        dynamicColor = state.preferences.dynamicColor,
    ) {
        CompositionLocalProvider(LocalHapticsEnabled provides state.preferences.hapticsEnabled) {
            AppRoot(
                state = state,
                snackbarHostState = snackbarHostState,
                onAction = viewModel::dispatch,
                onGoogleSignIn = viewModel.accountActions::signInWithGoogle,
                onEmailSignIn = viewModel.accountActions::signInWithEmail,
                onCreateAccount = viewModel.accountActions::createAccountWithEmail,
                onSendPasswordReset = viewModel.accountActions::sendPasswordReset,
                onSyncNow = viewModel.accountActions::syncCloudNow,
                onSignOut = viewModel.accountActions::signOut,
                onDeleteAccount = viewModel.accountActions::deleteAccount,
                onReauthGoogle = viewModel.accountActions::reauthenticateAndDeleteWithGoogle,
                onReauthEmail = viewModel.accountActions::reauthenticateAndDeleteWithEmail,
                onDismissReauth = viewModel::dismissReauthDialog,
                onClearCache = { viewModel.accountActions.clearExportCache(context) },
                onExport = { fmt -> viewModel.exportCard(context, fmt) },
                modifier = modifier,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun AppRoot(
    state: CrumbRatioUiState = CrumbRatioUiState(),
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    onAction: (CrumbAction) -> Unit = {},
    onGoogleSignIn: (Activity?) -> Unit = {},
    onEmailSignIn: (String, String) -> Unit = { _, _ -> },
    onCreateAccount: (String, String, String) -> Unit = { _, _, _ -> },
    onSendPasswordReset: (String) -> Unit = {},
    onSyncNow: () -> Unit = {},
    onSignOut: () -> Unit = {},
    onDeleteAccount: () -> Unit = {},
    onReauthGoogle: (Activity?) -> Unit = {},
    onReauthEmail: (String) -> Unit = {},
    onDismissReauth: () -> Unit = {},
    onClearCache: () -> Unit = {},
    onExport: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val barInsets = WindowInsets.systemBars.union(WindowInsets.displayCutout)
    Box(modifier = modifier.fillMaxSize().semantics { testTagsAsResourceId = true }) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = barInsets,
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    windowInsets = barInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top),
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
                    windowInsets = barInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
                )
            },
        ) { innerPadding ->
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding).consumeWindowInsets(innerPadding)) {
                when (state.activeTab) {
                    CrumbTab.SCALE -> ScaleFormulaScreen(state = state, onAction = onAction)
                    CrumbTab.FORMULAS -> FormulasLibraryScreen(state = state, onAction = onAction)
                    CrumbTab.BAKE -> BakeToolsScreen(state = state, onAction = onAction)
                    CrumbTab.JOURNAL -> JournalAdvisorScreen(state = state, onAction = onAction)
                    CrumbTab.SETTINGS ->
                        SettingsScreen(
                            state = state,
                            onAction = onAction,
                            onSyncNow = onSyncNow,
                            onSignOut = onSignOut,
                            onDeleteAccount = onDeleteAccount,
                            onClearCache = onClearCache,
                            onExport = onExport,
                        )
                }
            }
        }

        AppModalOverlays(
            state = state,
            onAction = onAction,
            onGoogleSignIn = onGoogleSignIn,
            onEmailSignIn = onEmailSignIn,
            onCreateAccount = onCreateAccount,
            onSendPasswordReset = onSendPasswordReset,
            onReauthGoogle = onReauthGoogle,
            onReauthEmail = onReauthEmail,
            onDismissReauth = onDismissReauth,
        )
    }
}

@Composable
private fun AppModalOverlays(
    state: CrumbRatioUiState,
    onAction: (CrumbAction) -> Unit,
    onGoogleSignIn: (Activity?) -> Unit,
    onEmailSignIn: (String, String) -> Unit,
    onCreateAccount: (String, String, String) -> Unit,
    onSendPasswordReset: (String) -> Unit,
    onReauthGoogle: (Activity?) -> Unit,
    onReauthEmail: (String) -> Unit,
    onDismissReauth: () -> Unit,
) {
    if (state.showSubscriptionScreen) {
        BackHandler { onAction(CrumbAction.CloseSubscriptionScreen) }
        SubscriptionScreen(
            state = state,
            onAction = onAction,
            onBack = { onAction(CrumbAction.CloseSubscriptionScreen) },
        )
    }

    if (state.showAuthScreen && state.authCapabilities.isSignInSupported) {
        BackHandler { onAction(CrumbAction.CloseAuthScreen) }
        AuthScreen(
            state = state,
            onGoogleSignIn = onGoogleSignIn,
            onEmailSignIn = onEmailSignIn,
            onCreateAccount = onCreateAccount,
            onSendPasswordReset = onSendPasswordReset,
            onContinueOffline = { onAction(CrumbAction.CloseAuthScreen) },
        )
    }

    val signedIn = state.accountState as? AccountState.SignedIn
    if (state.requiresRecentLoginForDelete && signedIn != null) {
        ReauthenticateDialog(
            provider = signedIn.provider,
            isBusy = state.isAuthBusy,
            errorMessage = state.authErrorMessage,
            onDismiss = onDismissReauth,
            onReauthGoogle = onReauthGoogle,
            onReauthEmail = onReauthEmail,
        )
    }
}

@Composable
private fun CrumbBottomBar(activeTab: CrumbTab, onSelectTab: (CrumbTab) -> Unit, windowInsets: WindowInsets) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        windowInsets = windowInsets,
    ) {
        CrumbTab.entries.forEach { tab ->
            val label = stringResource(tab.labelRes)
            NavigationBarItem(
                selected = activeTab == tab,
                onClick = { onSelectTab(tab) },
                icon = { Icon(imageVector = iconForTab(tab), contentDescription = label) },
                label = { Text(text = label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                modifier = Modifier.testTag("nav_${tab.route}"),
            )
        }
    }
}

private tailrec fun Context.findComponentActivity(): ComponentActivity? = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.findComponentActivity()
    else -> null
}

private fun iconForTab(tab: CrumbTab): ImageVector = when (tab) {
    CrumbTab.SCALE -> Icons.Rounded.Scale
    CrumbTab.FORMULAS -> Icons.AutoMirrored.Rounded.MenuBook
    CrumbTab.BAKE -> Icons.Rounded.LocalFireDepartment
    CrumbTab.JOURNAL -> Icons.Rounded.AutoStories
    CrumbTab.SETTINGS -> Icons.Rounded.Tune
}
