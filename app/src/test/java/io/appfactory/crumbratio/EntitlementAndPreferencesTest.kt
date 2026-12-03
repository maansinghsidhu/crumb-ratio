package io.appfactory.crumbratio

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import io.appfactory.crumbratio.data.preferences.ThemeMode
import io.appfactory.crumbratio.data.preferences.UserPreferencesRepository
import io.appfactory.crumbratio.platform.AppTier
import io.appfactory.crumbratio.platform.BillingPlan
import io.appfactory.crumbratio.platform.EntitlementSource
import io.appfactory.crumbratio.platform.LocalPreviewEntitlementRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import java.nio.file.Files

@RunWith(RobolectricTestRunner::class)
class EntitlementAndPreferencesTest {
    @Test
    fun entitlementRepositorySwitchesFreeToProAndBackWithPersistence() = runTest {
        val dataStore =
            PreferenceDataStoreFactory.create(scope = backgroundScope) {
                File(Files.createTempDirectory("ds-entitlement").toFile(), "prefs.preferences_pb")
            }

        val repo = LocalPreviewEntitlementRepository(dataStore = dataStore, scope = backgroundScope)
        repo.refreshEntitlements()

        assertEquals(AppTier.FREE, repo.tier.value)
        assertEquals(EntitlementSource.DEFAULT_FREE, repo.source.value)
        assertFalse(repo.isBillingLive)

        repo.setPreviewTier(AppTier.PRO)
        assertEquals(AppTier.PRO, repo.tier.value)
        assertEquals(EntitlementSource.LOCAL_PREVIEW_UNLOCK, repo.source.value)

        val reloadedProRepo = LocalPreviewEntitlementRepository(dataStore = dataStore, scope = backgroundScope)
        reloadedProRepo.refreshEntitlements()
        assertEquals(AppTier.PRO, reloadedProRepo.tier.value)
        assertEquals(EntitlementSource.LOCAL_PREVIEW_UNLOCK, reloadedProRepo.source.value)

        reloadedProRepo.setPreviewTier(AppTier.FREE)
        assertEquals(AppTier.FREE, reloadedProRepo.tier.value)
        assertEquals(EntitlementSource.DEFAULT_FREE, reloadedProRepo.source.value)

        val reloadedFreeRepo = LocalPreviewEntitlementRepository(dataStore = dataStore, scope = backgroundScope)
        reloadedFreeRepo.refreshEntitlements()
        assertEquals(AppTier.FREE, reloadedFreeRepo.tier.value)
        assertEquals(EntitlementSource.DEFAULT_FREE, reloadedFreeRepo.source.value)
    }

    @Test
    fun billingPlansExposeConfiguredPlaySubscriptionProductIds() {
        assertEquals("crumbratio_pro_monthly", BillingPlan.MONTHLY.productId)
        assertEquals("crumbratio_pro_yearly", BillingPlan.YEARLY.productId)
        assertEquals(BillingPlan.MONTHLY, BillingPlan.fromProductId("crumbratio_pro_monthly"))
        assertEquals(BillingPlan.YEARLY, BillingPlan.fromProductId("crumbratio_pro_yearly"))
    }

    @Test
    fun userPreferencesRepositoryTogglesAllSettingsInIsolatedDataStore() = runTest {
        val dataStore =
            PreferenceDataStoreFactory.create(scope = backgroundScope) {
                File(Files.createTempDirectory("ds-prefs").toFile(), "prefs.preferences_pb")
            }

        val prefsRepo = UserPreferencesRepository(dataStore)
        val initial = prefsRepo.preferences.first()
        assertTrue(initial.useCelsius)
        assertFalse(initial.dynamicColor)
        assertEquals(ThemeMode.SYSTEM, initial.themeMode)
        assertFalse(initial.onboardingDismissed)
        assertTrue(initial.hapticsEnabled)

        prefsRepo.setUseCelsius(false)
        prefsRepo.setDynamicColor(true)
        prefsRepo.setThemeMode(ThemeMode.DARK)
        prefsRepo.setOnboardingDismissed(true)
        prefsRepo.setHapticsEnabled(false)

        val updated = prefsRepo.preferences.first()
        assertFalse(updated.useCelsius)
        assertTrue(updated.dynamicColor)
        assertEquals(ThemeMode.DARK, updated.themeMode)
        assertTrue(updated.onboardingDismissed)
        assertFalse(updated.hapticsEnabled)

        prefsRepo.setThemeMode(ThemeMode.LIGHT)
        prefsRepo.setUseCelsius(true)
        val secondUpdate = prefsRepo.preferences.first()
        assertTrue(secondUpdate.useCelsius)
        assertEquals(ThemeMode.LIGHT, secondUpdate.themeMode)
    }
}
