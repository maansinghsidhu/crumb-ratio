package io.appfactory.crumbratio

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import io.appfactory.crumbratio.platform.AccountState
import io.appfactory.crumbratio.platform.AppTier
import io.appfactory.crumbratio.platform.AuthCapabilities
import io.appfactory.crumbratio.platform.AuthProvider
import io.appfactory.crumbratio.platform.BillingCatalogState
import io.appfactory.crumbratio.platform.BillingPlan
import io.appfactory.crumbratio.platform.BillingProductOffer
import io.appfactory.crumbratio.ui.AppRoot
import io.appfactory.crumbratio.ui.CrumbAction
import io.appfactory.crumbratio.ui.CrumbRatioUiState
import io.appfactory.crumbratio.ui.screens.auth.AuthScreen
import io.appfactory.crumbratio.ui.screens.auth.ReauthenticateDialog
import io.appfactory.crumbratio.ui.screens.settings.SettingsScreen
import io.appfactory.crumbratio.ui.screens.subscription.SubscriptionScreen
import io.appfactory.crumbratio.ui.theme.CrumbRatioTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h891dp")
class SettingsAndSubscriptionUiTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun settingsShowsFossOfflineCardWhenSignInIsNotSupported() {
        composeRule.setContent {
            CrumbRatioTheme(darkTheme = false) {
                SettingsScreen(
                    state =
                    CrumbRatioUiState(
                        authCapabilities =
                        AuthCapabilities(
                            isSignInSupported = false,
                            isEmailAuthSupported = false,
                            isCloudSyncSupported = false,
                            isLiveFirebaseConfigured = false,
                        ),
                    ),
                    onAction = {},
                    onSyncNow = {},
                    onSignOut = {},
                    onDeleteAccount = {},
                    onClearCache = {},
                    onExport = {},
                )
            }
        }

        composeRule.onNodeWithTag("foss_offline_card").assertIsDisplayed()
        composeRule.onNodeWithTag("open_auth_btn").assertDoesNotExist()
    }

    @Test
    fun settingsShowsPlayAccountCardWhenSignInSupportedAndSignedOut() {
        composeRule.setContent {
            CrumbRatioTheme(darkTheme = false) {
                SettingsScreen(
                    state =
                    CrumbRatioUiState(
                        accountState = AccountState.SignedOut,
                        authCapabilities =
                        AuthCapabilities(
                            isSignInSupported = true,
                            isEmailAuthSupported = true,
                            isCloudSyncSupported = true,
                            isLiveFirebaseConfigured = false,
                        ),
                    ),
                    onAction = {},
                    onSyncNow = {},
                    onSignOut = {},
                    onDeleteAccount = {},
                    onClearCache = {},
                    onExport = {},
                )
            }
        }

        composeRule.onNodeWithTag("open_auth_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("foss_offline_card").assertDoesNotExist()
    }

    @Test
    fun settingsSignedInShowsSyncLogoutAndDeleteAccountDialogs() {
        var deleteInvoked = false
        composeRule.setContent {
            CrumbRatioTheme(darkTheme = false) {
                SettingsScreen(
                    state =
                    CrumbRatioUiState(
                        accountState =
                        AccountState.SignedIn(
                            uid = "uid-baker-1",
                            displayName = "Clara Hearth",
                            email = "clara@crumbratio.app",
                            provider = AuthProvider.GOOGLE,
                            isPreviewSession = false,
                        ),
                        authCapabilities =
                        AuthCapabilities(
                            isSignInSupported = true,
                            isEmailAuthSupported = true,
                            isCloudSyncSupported = true,
                            isLiveFirebaseConfigured = true,
                        ),
                    ),
                    onAction = {},
                    onSyncNow = {},
                    onSignOut = {},
                    onDeleteAccount = { deleteInvoked = true },
                    onClearCache = {},
                    onExport = {},
                )
            }
        }

        composeRule.onNodeWithTag("sync_now_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("logout_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("delete_account_btn").assertIsDisplayed()

        composeRule.onNodeWithTag("logout_btn").performClick()
        composeRule.onNodeWithTag("logout_confirm_dialog").assertIsDisplayed()
        composeRule.onNodeWithText("Cancel").performClick()
        composeRule.onNodeWithTag("logout_confirm_dialog").assertDoesNotExist()

        composeRule.onNodeWithTag("delete_account_btn").performClick()
        composeRule.onNodeWithTag("delete_account_step1_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("delete_step1_continue_btn").performClick()
        composeRule.onNodeWithTag("delete_account_step2_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("delete_step2_confirm_btn").assertIsNotEnabled()
        composeRule.onNodeWithTag("delete_confirm_checkbox").performClick()
        composeRule.onNodeWithTag("delete_step2_confirm_btn").assertIsEnabled().performClick()
        assertTrue(deleteInvoked)
    }

    @Test
    fun settingsDeveloperPreviewHeaderExpandsToShowSwitchAndTierLabel() {
        composeRule.setContent {
            CrumbRatioTheme(darkTheme = false) {
                SettingsScreen(
                    state =
                    CrumbRatioUiState(
                        tier = AppTier.FREE,
                        aiBackendLabel = "Offline Artisan Heuristic Engine",
                    ),
                    onAction = {},
                    onSyncNow = {},
                    onSignOut = {},
                    onDeleteAccount = {},
                    onClearCache = {},
                    onExport = {},
                )
            }
        }

        composeRule.onNodeWithTag("pro_preview_toggle_switch").assertDoesNotExist()
        composeRule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("developer_preview_header"))
        composeRule.onNodeWithTag("developer_preview_header").performClick()
        composeRule.onNodeWithTag("settings_screen").performScrollToNode(hasTestTag("pro_preview_toggle_switch"))
        composeRule.onNodeWithTag("pro_preview_toggle_switch").assertIsDisplayed()
        composeRule.onNodeWithTag("active_tier_label").assertIsDisplayed()
        composeRule.onNodeWithText("Active Tier: FREE").assertIsDisplayed()
    }

    @Test
    fun authScreenRendersControlsPasswordToggleErrorBannerAndOfflineButton() {
        composeRule.setContent {
            CrumbRatioTheme(darkTheme = false) {
                AuthScreen(
                    state = CrumbRatioUiState(authErrorMessage = "Invalid credentials."),
                    onGoogleSignIn = {},
                    onEmailSignIn = { _, _ -> },
                    onCreateAccount = { _, _, _ -> },
                    onSendPasswordReset = {},
                    onContinueOffline = {},
                )
            }
        }

        composeRule.onNodeWithTag("auth_google_btn").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("auth_mode_signin").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("auth_mode_signup").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("auth_email_input").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("auth_password_input").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("auth_error_banner").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Invalid credentials.").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Show password").assertIsDisplayed()
        composeRule.onNodeWithTag("auth_password_toggle").performScrollTo().performClick()
        composeRule.onNodeWithContentDescription("Hide password").assertIsDisplayed()

        composeRule.onNodeWithTag("auth_mode_signup").performScrollTo().performClick()
        composeRule.onNodeWithTag("auth_name_input").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("auth_continue_offline_btn").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun reauthenticateDialogHandlesEmailAndGoogleProviders() {
        var submittedPassword = ""
        composeRule.setContent {
            CrumbRatioTheme(darkTheme = false) {
                ReauthenticateDialog(
                    provider = AuthProvider.EMAIL,
                    isBusy = false,
                    errorMessage = "Please reauthenticate",
                    onDismiss = {},
                    onReauthGoogle = {},
                    onReauthEmail = { submittedPassword = it },
                )
            }
        }

        composeRule.onNodeWithTag("reauth_delete_dialog").assertIsDisplayed()
        composeRule.onNodeWithText("Please reauthenticate").assertIsDisplayed()
        composeRule.onNodeWithText("Verify & Delete").performScrollTo().assertIsNotEnabled()
        composeRule.onNodeWithText("Current Password").performScrollTo().performTextInput("baker123")
        composeRule.onNodeWithText("Verify & Delete").performScrollTo().assertIsEnabled().performClick()
        assertEquals("baker123", submittedPassword)
    }

    @Test
    fun reauthenticateDialogShowsGoogleButtonForGoogleProvider() {
        var googleRequested = false
        composeRule.setContent {
            CrumbRatioTheme(darkTheme = false) {
                ReauthenticateDialog(
                    provider = AuthProvider.GOOGLE,
                    isBusy = false,
                    errorMessage = null,
                    onDismiss = {},
                    onReauthGoogle = { googleRequested = true },
                    onReauthEmail = {},
                )
            }
        }

        composeRule.onNodeWithTag("reauth_delete_dialog").assertIsDisplayed()
        composeRule.onNodeWithText("Verify with Google & Delete").assertIsDisplayed().performClick()
        assertTrue(googleRequested)
    }

    @Test
    fun subscriptionScreenRendersComparisonPlansCtaRestoreAndLegalDialog() {
        val dispatched = mutableListOf<CrumbAction>()
        composeRule.setContent {
            CrumbRatioTheme(darkTheme = false) {
                SubscriptionScreen(
                    state = CrumbRatioUiState(tier = AppTier.FREE),
                    onAction = { dispatched += it },
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("Free vs Pro Comparison").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("plan_card_monthly").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("plan_card_yearly").performScrollTo().assertIsDisplayed()

        composeRule.onNodeWithTag("plan_card_monthly").performScrollTo().performClick()
        composeRule.onNodeWithTag("subscription_primary_cta").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(dispatched.contains(CrumbAction.SetPreviewTier(AppTier.PRO)))

        composeRule.onNodeWithTag("restore_purchases_btn").performScrollTo().assertIsDisplayed().performClick()
        assertTrue(dispatched.contains(CrumbAction.RestorePurchases))

        composeRule.onNodeWithText("Privacy Policy").performScrollTo().performClick()
        composeRule.onNodeWithTag("legal_document_dialog").assertIsDisplayed()
        composeRule.onNodeWithText("Close").performClick()
        composeRule.onNodeWithTag("legal_document_dialog").assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "w411dp-h891dp", fontScale = 1.5f)
    fun appRootRendersCleanlyAt15xFontScale() {
        composeRule.setContent {
            CrumbRatioTheme(darkTheme = false) {
                AppRoot()
            }
        }

        composeRule.onNodeWithText("CrumbRatio").assertIsDisplayed()
        composeRule.onNodeWithTag("hydration_composition_wheel").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_settings").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w411dp-h891dp", fontScale = 1.5f)
    fun subscriptionScreenShowsSevenDayFreeTrialBadgeAndTrialDisclosure() {
        composeRule.setContent {
            CrumbRatioTheme(darkTheme = true) {
                SubscriptionScreen(
                    state =
                    CrumbRatioUiState(
                        tier = AppTier.FREE,
                        isBillingLive = true,
                        billingCatalog =
                        BillingCatalogState(
                            isConnected = true,
                            offers =
                            mapOf(
                                BillingPlan.YEARLY to
                                    BillingProductOffer(
                                        plan = BillingPlan.YEARLY,
                                        formattedPrice = "$19.99 / yr",
                                        hasFreeTrial = true,
                                    ),
                            ),
                            hasPendingPurchase = true,
                        ),
                    ),
                    onAction = {},
                    onBack = {},
                )
            }
        }

        composeRule.onNodeWithText("7-DAY FREE TRIAL").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("subscription_primary_cta").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText("Start 7-Day Free Trial · \$19.99 / yr").assertIsDisplayed()
        composeRule
            .onNodeWithText(
                "Starts with a 7-day free trial, then auto-renews at \$19.99 / yr unless canceled " +
                    "at least 24 hours before the trial ends. Manage or cancel anytime in Google Play Subscriptions.",
            ).performScrollTo()
            .assertIsDisplayed()
        composeRule
            .onNodeWithText(
                "Your Google Play purchase is pending confirmation. Pro features unlock automatically once finalized.",
            ).performScrollTo()
            .assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "ar-rSA-w411dp-h891dp")
    fun appRootAndSubscriptionRenderCleanlyInArabicRtl() {
        composeRule.setContent {
            CrumbRatioTheme(darkTheme = false) {
                AppRoot(state = CrumbRatioUiState(showSubscriptionScreen = true))
            }
        }

        composeRule.onNodeWithTag("subscription_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("plan_card_yearly").performScrollTo().assertIsDisplayed()
    }
}
