package io.appfactory.crumbratio.platform

import android.app.Activity
import android.content.Context
import kotlinx.coroutines.flow.StateFlow

/**
 * FOSS flavor EntitlementRepository — 100% offline with zero Play Billing dependencies.
 */
class PlatformEntitlementRepository(context: Context) : EntitlementRepository {
    private val delegate = LocalPreviewEntitlementRepository(context)

    override val tier: StateFlow<AppTier> = delegate.tier
    override val source: StateFlow<EntitlementSource> = delegate.source
    override val isBillingLive: Boolean = false
    override val billingCatalog: StateFlow<BillingCatalogState> = delegate.billingCatalog

    override suspend fun setPreviewTier(tier: AppTier) = delegate.setPreviewTier(tier)

    override suspend fun refreshEntitlements() = delegate.refreshEntitlements()

    override suspend fun launchSubscriptionPurchase(activity: Activity?, plan: BillingPlan): Result<String> =
        delegate.launchSubscriptionPurchase(activity, plan)
}
