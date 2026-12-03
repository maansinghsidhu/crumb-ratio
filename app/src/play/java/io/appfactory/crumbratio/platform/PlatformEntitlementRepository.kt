package io.appfactory.crumbratio.platform

import android.app.Activity
import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.acknowledgePurchase
import com.android.billingclient.api.queryProductDetails
import com.android.billingclient.api.queryPurchasesAsync
import io.appfactory.crumbratio.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

private val Context.playBillingCacheStore: DataStore<Preferences> by preferencesDataStore(
    name = "play_billing_cache",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

/**
 * Play-flavor EntitlementRepository backed by Google Play Billing Library v7.
 * Supports monthly (`crumbratio_pro_monthly`) and yearly (`crumbratio_pro_yearly`) subscriptions
 * with automatic purchase acknowledgement and offline-first DataStore caching.
 * Automatically delegates to [LocalPreviewEntitlementRepository] in Robolectric host tests.
 */
class PlatformEntitlementRepository(
    private val context: Context,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
) : EntitlementRepository {
    private val appContext = context.applicationContext
    private val useLocalFallback = PlayFirebaseEnv.isRobolectricHost() || !BuildConfig.BILLING_ENABLED
    private val fallbackDelegate: LocalPreviewEntitlementRepository? =
        if (useLocalFallback) LocalPreviewEntitlementRepository(appContext, scope) else null

    private val cachedProKey = booleanPreferencesKey("play_pro_active")
    private val _tier = MutableStateFlow(AppTier.FREE)
    private val _source = MutableStateFlow(EntitlementSource.DEFAULT_FREE)
    private val _billingCatalog = MutableStateFlow(BillingCatalogState())
    private val productDetailsByPlan = mutableMapOf<BillingPlan, ProductDetails>()
    private val connectionMutex = Mutex()

    override val tier: StateFlow<AppTier>
        get() = fallbackDelegate?.tier ?: _tier.asStateFlow()
    override val source: StateFlow<EntitlementSource>
        get() = fallbackDelegate?.source ?: _source.asStateFlow()
    override val isBillingLive: Boolean = !useLocalFallback
    override val billingCatalog: StateFlow<BillingCatalogState>
        get() = fallbackDelegate?.billingCatalog ?: _billingCatalog.asStateFlow()

    private val purchasesUpdatedListener =
        PurchasesUpdatedListener { billingResult, purchases ->
            when (billingResult.responseCode) {
                BillingClient.BillingResponseCode.OK -> {
                    scope.launch { processPurchases(purchases.orEmpty()) }
                }
                BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                    scope.launch { queryActiveSubscriptions() }
                }
                else -> Unit
            }
        }

    private val billingClient: BillingClient? =
        if (useLocalFallback) {
            null
        } else {
            BillingClient
                .newBuilder(appContext)
                .setListener(purchasesUpdatedListener)
                .enablePendingPurchases(
                    PendingPurchasesParams
                        .newBuilder()
                        .enableOneTimeProducts()
                        .enablePrepaidPlans()
                        .build(),
                ).build()
        }

    init {
        if (!useLocalFallback) {
            scope.launch {
                restoreCachedEntitlement()
                refreshEntitlements()
            }
        }
    }

    override suspend fun setPreviewTier(tier: AppTier) {
        if (fallbackDelegate != null) {
            fallbackDelegate.setPreviewTier(tier)
            return
        }
        if (BuildConfig.DEBUG) {
            _tier.value = tier
            _source.value =
                if (tier == AppTier.PRO) {
                    EntitlementSource.LOCAL_PREVIEW_UNLOCK
                } else {
                    EntitlementSource.DEFAULT_FREE
                }
        }
    }

    override suspend fun refreshEntitlements() {
        if (fallbackDelegate != null) {
            fallbackDelegate.refreshEntitlements()
            return
        }
        if (!ensureConnected()) return
        queryCatalogDetails()
        queryActiveSubscriptions()
    }

    override suspend fun launchSubscriptionPurchase(activity: Activity?, plan: BillingPlan): Result<String> {
        if (fallbackDelegate != null) {
            return fallbackDelegate.launchSubscriptionPurchase(activity, plan)
        }
        val client = billingClient ?: return Result.failure(IllegalStateException("Billing is unavailable."))
        val resolvedActivity =
            activity ?: PlayFirebaseEnv.unwrapActivity(context)
                ?: return Result.failure(IllegalStateException("Unable to open Google Play checkout right now."))
        if (!ensureConnected()) {
            return Result.failure(IllegalStateException("Unable to connect to Google Play. Check your connection."))
        }
        if (productDetailsByPlan[plan] == null) {
            queryCatalogDetails()
        }
        val details =
            productDetailsByPlan[plan]
                ?: return Result.failure(
                    IllegalStateException("Subscription plan is not yet active on Google Play."),
                )
        val selectedOffer = selectPreferredOffer(details)
        val offerToken =
            selectedOffer?.offerToken
                ?: return Result.failure(IllegalStateException("No eligible subscription offer found."))
        val productParams =
            BillingFlowParams.ProductDetailsParams
                .newBuilder()
                .setProductDetails(details)
                .setOfferToken(offerToken)
                .build()
        val flowParams =
            BillingFlowParams
                .newBuilder()
                .setProductDetailsParamsList(listOf(productParams))
                .build()
        val result = withContext(Dispatchers.Main) { client.launchBillingFlow(resolvedActivity, flowParams) }
        return when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> Result.success("Opening Google Play checkout...")
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> {
                queryActiveSubscriptions()
                Result.success("CrumbRatio Pro is already active on your Google Play account.")
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> Result.failure(
                IllegalStateException("Purchase canceled."),
            )
            else ->
                Result.failure(
                    IllegalStateException(
                        result.debugMessage.ifBlank { "Google Play checkout could not start." },
                    ),
                )
        }
    }

    private suspend fun restoreCachedEntitlement() {
        val cachedPro = runCatching { appContext.playBillingCacheStore.data.first()[cachedProKey] ?: false }
            .getOrDefault(false)
        if (cachedPro) {
            _tier.value = AppTier.PRO
            _source.value = EntitlementSource.PLAY_BILLING
        }
    }

    private suspend fun persistCachedEntitlement(isPro: Boolean) {
        runCatching {
            appContext.playBillingCacheStore.edit { prefs -> prefs[cachedProKey] = isPro }
        }
    }

    private suspend fun ensureConnected(): Boolean {
        val client = billingClient ?: return false
        if (client.isReady) return true
        return connectionMutex.withLock {
            if (client.isReady) return@withLock true
            withTimeoutOrNull(12_000L) {
                suspendCancellableCoroutine { cont ->
                    cont.invokeOnCancellation {
                        _billingCatalog.value = _billingCatalog.value.copy(isConnected = client.isReady)
                    }
                    client.startConnection(
                        object : BillingClientStateListener {
                            override fun onBillingSetupFinished(billingResult: BillingResult) {
                                val connected = billingResult.responseCode == BillingClient.BillingResponseCode.OK
                                _billingCatalog.value = _billingCatalog.value.copy(isConnected = connected)
                                if (cont.isActive) cont.resume(connected)
                            }

                            override fun onBillingServiceDisconnected() {
                                _billingCatalog.value = _billingCatalog.value.copy(isConnected = false)
                                if (cont.isActive) cont.resume(false)
                            }
                        },
                    )
                }
            } ?: false
        }
    }

    private suspend fun queryCatalogDetails() {
        val client = billingClient ?: return
        val products =
            BillingPlan.entries.map { plan ->
                QueryProductDetailsParams.Product
                    .newBuilder()
                    .setProductId(plan.productId)
                    .setProductType(BillingClient.ProductType.SUBS)
                    .build()
            }
        val params = QueryProductDetailsParams.newBuilder().setProductList(products).build()
        val result = client.queryProductDetails(params)
        if (result.billingResult.responseCode != BillingClient.BillingResponseCode.OK) return
        val offers = mutableMapOf<BillingPlan, BillingProductOffer>()
        result.productDetailsList.orEmpty().forEach { details ->
            val plan = BillingPlan.fromProductId(details.productId) ?: return@forEach
            productDetailsByPlan[plan] = details
            val selectedOffer = selectPreferredOffer(details)
            val phases = selectedOffer?.pricingPhases?.pricingPhaseList.orEmpty()
            val price = phases.lastOrNull()?.formattedPrice
            val hasFreeTrial = phases.any { it.priceAmountMicros == 0L }
            if (!price.isNullOrBlank()) {
                val periodSuffix = if (plan == BillingPlan.MONTHLY) " / mo" else " / yr"
                val displayPrice = if (price.contains("/")) price else "$price$periodSuffix"
                offers[plan] =
                    BillingProductOffer(
                        plan = plan,
                        formattedPrice = displayPrice,
                        hasFreeTrial = hasFreeTrial,
                    )
            }
        }
        _billingCatalog.value = BillingCatalogState(isConnected = true, offers = offers)
    }

    private suspend fun queryActiveSubscriptions() {
        val client = billingClient ?: return
        val params = QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build()
        val result = client.queryPurchasesAsync(params)
        if (result.billingResult.responseCode != BillingClient.BillingResponseCode.OK) return
        processPurchases(result.purchasesList)
    }

    private suspend fun processPurchases(purchases: List<Purchase>) {
        val client = billingClient ?: return
        val relevant = purchases.filter { p -> p.products.any { it in BillingPlan.allProductIds } }
        val activeProPurchases = relevant.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED }
        var hasAcknowledgedPro = false
        activeProPurchases.forEach { purchase ->
            if (purchase.isAcknowledged) {
                hasAcknowledgedPro = true
            } else {
                val ackParams = AcknowledgePurchaseParams.newBuilder().setPurchaseToken(purchase.purchaseToken).build()
                val ackResult = client.acknowledgePurchase(ackParams)
                if (ackResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    hasAcknowledgedPro = true
                }
            }
        }
        val hasPendingOnly =
            !hasAcknowledgedPro && relevant.any { it.purchaseState == Purchase.PurchaseState.PENDING }
        _billingCatalog.value = _billingCatalog.value.copy(hasPendingPurchase = hasPendingOnly)
        if (hasPendingOnly) {
            return
        }
        persistCachedEntitlement(hasAcknowledgedPro)
        _tier.value = if (hasAcknowledgedPro) AppTier.PRO else AppTier.FREE
        _source.value = if (hasAcknowledgedPro) EntitlementSource.PLAY_BILLING else EntitlementSource.DEFAULT_FREE
    }

    private fun selectPreferredOffer(details: ProductDetails): ProductDetails.SubscriptionOfferDetails? {
        val offers = details.subscriptionOfferDetails.orEmpty()
        return offers.firstOrNull { offer ->
            offer.pricingPhases.pricingPhaseList.any { it.priceAmountMicros == 0L }
        } ?: offers.firstOrNull()
    }
}
