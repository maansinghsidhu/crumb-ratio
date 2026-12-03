package io.appfactory.crumbratio

import android.content.Context
import io.appfactory.crumbratio.data.local.CrumbRatioDatabase
import io.appfactory.crumbratio.data.preferences.UserPreferencesRepository
import io.appfactory.crumbratio.data.repository.BakeJournalRepository
import io.appfactory.crumbratio.data.repository.CrumbRatioRepository
import io.appfactory.crumbratio.platform.AccountAuthRepository
import io.appfactory.crumbratio.platform.AiAdvisorRepository
import io.appfactory.crumbratio.platform.CloudSyncRepository
import io.appfactory.crumbratio.platform.EntitlementRepository
import io.appfactory.crumbratio.platform.InAppReviewHelper
import io.appfactory.crumbratio.platform.LocalPreviewEntitlementRepository
import io.appfactory.crumbratio.platform.PlatformAccountAuthRepository
import io.appfactory.crumbratio.platform.PlatformAiAdvisorRepository
import io.appfactory.crumbratio.platform.PlatformCloudSyncRepository
import io.appfactory.crumbratio.platform.PlatformInAppReviewHelper

class AppContainer(val appContext: Context) {
    val database: CrumbRatioDatabase by lazy { CrumbRatioDatabase.getInstance(appContext) }
    val repository: CrumbRatioRepository by lazy { CrumbRatioRepository(database) }
    val journalRepository: BakeJournalRepository by lazy { BakeJournalRepository(database) }
    val preferencesRepository: UserPreferencesRepository by lazy { UserPreferencesRepository(appContext) }
    val entitlementRepository: EntitlementRepository by lazy { LocalPreviewEntitlementRepository(appContext) }
    val accountAuthRepository: AccountAuthRepository by lazy { PlatformAccountAuthRepository(appContext) }
    val cloudSyncRepository: CloudSyncRepository by lazy {
        PlatformCloudSyncRepository(
            context = appContext,
            formulaRepository = repository,
            journalRepository = journalRepository,
            preferencesRepository = preferencesRepository,
        )
    }
    val aiAdvisorRepository: AiAdvisorRepository by lazy { PlatformAiAdvisorRepository(appContext) }
    val inAppReviewHelper: InAppReviewHelper by lazy { PlatformInAppReviewHelper() }
}
