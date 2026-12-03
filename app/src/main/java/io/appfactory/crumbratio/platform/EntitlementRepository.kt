package io.appfactory.crumbratio.platform

import android.app.Activity
import kotlinx.coroutines.flow.StateFlow

enum class AppTier {
    FREE,
    PRO,
}

enum class EntitlementSource {
    DEFAULT_FREE,
    LOCAL_PREVIEW_UNLOCK,
    PLAY_BILLING,
}

enum class BillingPlan(val productId: String) {
    MONTHLY("crumbratio_pro_monthly"),
    YEARLY("crumbratio_pro_yearly"),
    ;

    companion object {
        val allProductIds: List<String> = entries.map { it.productId }

        fun fromProductId(productId: String): BillingPlan? = entries.firstOrNull { it.productId == productId }
    }
}

data class BillingProductOffer(val plan: BillingPlan, val formattedPrice: String, val hasFreeTrial: Boolean = false)

data class BillingCatalogState(
    val isConnected: Boolean = false,
    val offers: Map<BillingPlan, BillingProductOffer> = emptyMap(),
    val hasPendingPurchase: Boolean = false,
)

/**
 * Single source of truth for Free vs Pro entitlements across the app.
 * UI & ViewModels read [tier] and [billingCatalog], backed by Google Play Billing
 * in `src/play/` and local offline preview in `src/foss/`.
 */
interface EntitlementRepository {
    val tier: StateFlow<AppTier>
    val source: StateFlow<EntitlementSource>
    val isBillingLive: Boolean
    val billingCatalog: StateFlow<BillingCatalogState>

    suspend fun setPreviewTier(tier: AppTier)

    suspend fun refreshEntitlements()

    suspend fun launchSubscriptionPurchase(activity: Activity?, plan: BillingPlan): Result<String>
}
