package io.appfactory.crumbratio.ui.screens.subscription

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.net.Uri
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.crumbratio.BuildConfig
import io.appfactory.crumbratio.R
import io.appfactory.crumbratio.platform.AppTier
import io.appfactory.crumbratio.platform.BillingPlan
import io.appfactory.crumbratio.platform.DistributionInfo
import io.appfactory.crumbratio.ui.CrumbAction
import io.appfactory.crumbratio.ui.CrumbRatioUiState
import io.appfactory.crumbratio.ui.components.EditorialSectionHeader
import io.appfactory.crumbratio.ui.components.HearthCard
import io.appfactory.crumbratio.ui.components.HearthWheatEmblem
import io.appfactory.crumbratio.ui.components.LegalDocumentDialog
import io.appfactory.crumbratio.ui.components.LegalDocumentType

private enum class BillingPlanOption(val id: String, val billingPlan: BillingPlan) {
    MONTHLY("monthly", BillingPlan.MONTHLY),
    YEARLY("yearly", BillingPlan.YEARLY),
    ;

    @get:StringRes
    val titleRes: Int
        get() =
            when (this) {
                MONTHLY -> R.string.plan_monthly_title
                YEARLY -> R.string.plan_yearly_title
            }

    @get:StringRes
    val priceRes: Int
        get() =
            when (this) {
                MONTHLY -> R.string.plan_monthly_price
                YEARLY -> R.string.plan_yearly_price
            }

    val badgeRes: Int?
        get() =
            when (this) {
                MONTHLY -> null
                YEARLY -> R.string.plan_yearly_badge
            }
}

@Composable
fun SubscriptionScreen(
    state: CrumbRatioUiState,
    onAction: (CrumbAction) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var selectedPlan by rememberSaveable { mutableStateOf(BillingPlanOption.YEARLY) }
    var activeLegalDoc by rememberSaveable { mutableStateOf<LegalDocumentType?>(null) }

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize().testTag("subscription_screen"),
    ) {
        Column(
            modifier =
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.systemBars.union(WindowInsets.displayCutout))
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SubscriptionTopBar(onBack = onBack)
            PlanStatusHeroCard(state = state)
            FeatureComparisonCard()
            PricingPreviewSection(
                state = state,
                selectedPlan = selectedPlan,
                onSelectPlan = { selectedPlan = it },
            )
            SubscriptionActionsSection(
                state = state,
                selectedPlan = selectedPlan,
                onAction = onAction,
                onSubscribe = {
                    onAction(CrumbAction.PurchaseSubscription(context.findActivity(), selectedPlan.billingPlan))
                },
                onManagePlaySubscription = {
                    runCatching {
                        val uri = Uri.parse("https://play.google.com/store/account/subscriptions")
                        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                    }
                },
                onOpenLegal = { activeLegalDoc = it },
            )
        }
    }

    activeLegalDoc?.let { doc ->
        LegalDocumentDialog(type = doc, onDismiss = { activeLegalDoc = null })
    }
}

@Composable
private fun SubscriptionTopBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp).testTag("subscription_back_btn"),
        ) {
            Icon(
                Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = stringResource(R.string.cd_back_to_settings),
            )
        }
        Text(
            text = stringResource(R.string.subscription_title),
            style = MaterialTheme.typography.headlineSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun PlanStatusHeroCard(state: CrumbRatioUiState) {
    HearthCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            HearthWheatEmblem(size = 64.dp)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(
                    color =
                    if (state.isPro) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    },
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text =
                        stringResource(
                            if (state.isPro) R.string.subscription_badge_pro else R.string.subscription_badge_free,
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color =
                        if (state.isPro) {
                            MaterialTheme.colorScheme.onSecondaryContainer
                        } else {
                            MaterialTheme.colorScheme.onPrimaryContainer
                        },
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        maxLines = 1,
                    )
                }
                Text(
                    text =
                    stringResource(
                        if (state.isPro) R.string.subscription_hero_pro else R.string.subscription_hero_free,
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text =
                    stringResource(
                        if (DistributionInfo.IS_FOSS) {
                            R.string.subscription_hero_foss_body
                        } else {
                            R.string.subscription_hero_play_body
                        },
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun FeatureComparisonCard() {
    val included = stringResource(R.string.subscription_status_included)
    val proCol = stringResource(R.string.subscription_col_pro)
    val rows =
        listOf(
            Triple(stringResource(R.string.subscription_feat_bakers_pct), included, included),
            Triple(stringResource(R.string.subscription_feat_scaling), included, included),
            Triple(stringResource(R.string.subscription_feat_ddt_catalog), included, included),
            Triple(stringResource(R.string.subscription_feat_fold_widget), included, included),
            Triple(stringResource(R.string.subscription_feat_reverse), "—", proCol),
            Triple(stringResource(R.string.subscription_feat_starter), "—", proCol),
            Triple(stringResource(R.string.subscription_feat_journal), "—", proCol),
            Triple(stringResource(R.string.subscription_feat_cards), "—", proCol),
            Triple(stringResource(R.string.subscription_feat_ai), "—", proCol),
        )

    HearthCard {
        EditorialSectionHeader(
            title = stringResource(R.string.subscription_comparison_title),
            subtitle = stringResource(R.string.subscription_comparison_subtitle),
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
            Text(
                stringResource(R.string.subscription_col_feature),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.weight(0.50f),
            )
            Text(
                text = stringResource(R.string.subscription_col_free),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(0.30f).padding(horizontal = 4.dp),
            )
            Text(
                text = proCol,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(0.20f),
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        rows.forEach { (feature, freeCol, proText) ->
            FeatureComparisonRow(feature = feature, freeCol = freeCol, proText = proText)
        }
    }
}

@Composable
private fun FeatureComparisonRow(feature: String, freeCol: String, proText: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = feature,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(0.50f).padding(end = 8.dp),
        )
        Text(
            text = freeCol,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(0.30f).padding(horizontal = 4.dp),
        )
        Text(
            text = proText,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.secondary,
            textAlign = TextAlign.End,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(0.20f),
        )
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
}

@Composable
private fun PricingPreviewSection(
    state: CrumbRatioUiState,
    selectedPlan: BillingPlanOption,
    onSelectPlan: (BillingPlanOption) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text =
            stringResource(
                if (state.isBillingLive) {
                    R.string.subscription_plan_options_live_title
                } else {
                    R.string.subscription_plan_options_title
                },
            ),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        BillingPlanOption.entries.forEach { option ->
            val offer = state.billingCatalog.offers[option.billingPlan]
            val displayPrice = offer?.formattedPrice ?: stringResource(option.priceRes)
            PlanOptionCard(
                option = option,
                displayPrice = displayPrice,
                hasFreeTrial = offer?.hasFreeTrial == true,
                selected = selectedPlan == option,
                onSelect = { onSelectPlan(option) },
            )
        }
    }
}

@Composable
private fun PlanOptionCard(
    option: BillingPlanOption,
    displayPrice: String,
    hasFreeTrial: Boolean,
    selected: Boolean,
    onSelect: () -> Unit,
) {
    Card(
        modifier =
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .testTag("plan_card_${option.id}"),
        shape = MaterialTheme.shapes.medium,
        colors =
        CardDefaults.cardColors(
            containerColor =
            if (selected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLowest
            },
        ),
        border =
        BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color =
            if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                Icon(
                    imageVector =
                    if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint =
                    if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outline
                    },
                )
                Column {
                    Text(stringResource(option.titleRes), style = MaterialTheme.typography.titleSmall)
                    if (hasFreeTrial) {
                        Text(
                            text = stringResource(R.string.plan_free_trial_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                    }
                    option.badgeRes?.let { badgeRes ->
                        Text(
                            text = stringResource(badgeRes),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
            }
            Text(
                text = displayPrice,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SubscriptionActionsSection(
    state: CrumbRatioUiState,
    selectedPlan: BillingPlanOption,
    onAction: (CrumbAction) -> Unit,
    onSubscribe: () -> Unit,
    onManagePlaySubscription: () -> Unit,
    onOpenLegal: (LegalDocumentType) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (state.isBillingLive || BuildConfig.DEBUG) {
            SubscriptionPrimaryButton(
                state = state,
                selectedPlan = selectedPlan,
                onAction = onAction,
                onSubscribe = onSubscribe,
                onManagePlaySubscription = onManagePlaySubscription,
            )
        }

        if (state.billingCatalog.hasPendingPurchase && !state.isPro) {
            Text(
                text = stringResource(R.string.subscription_pending_notice),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            )
        }

        if (state.isBillingLive) {
            val selectedOffer = state.billingCatalog.offers[selectedPlan.billingPlan]
            val selectedPrice = selectedOffer?.formattedPrice ?: stringResource(selectedPlan.priceRes)
            val disclosureText =
                if (selectedOffer?.hasFreeTrial == true && !state.isPro) {
                    stringResource(R.string.subscription_trial_renewal_disclosure, selectedPrice)
                } else {
                    stringResource(R.string.subscription_renewal_disclosure)
                }
            Text(
                text = disclosureText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            )
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = { onAction(CrumbAction.RestorePurchases) },
                modifier = Modifier.sizeIn(minHeight = 48.dp).testTag("restore_purchases_btn"),
            ) {
                Text(stringResource(R.string.action_restore_purchases), maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            if (!DistributionInfo.IS_FOSS) {
                OutlinedButton(
                    onClick = onManagePlaySubscription,
                    modifier = Modifier.sizeIn(minHeight = 48.dp).testTag("manage_subscription_btn"),
                ) {
                    Text(stringResource(R.string.action_manage_plan), maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            TextButton(
                onClick = { onOpenLegal(LegalDocumentType.TERMS) },
                modifier = Modifier.testTag("subscription_terms_btn"),
            ) {
                Text(stringResource(R.string.action_terms_of_service))
            }
            TextButton(
                onClick = { onOpenLegal(LegalDocumentType.PRIVACY) },
                modifier = Modifier.testTag("subscription_privacy_btn"),
            ) {
                Text(stringResource(R.string.action_privacy_policy))
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
private fun SubscriptionPrimaryButton(
    state: CrumbRatioUiState,
    selectedPlan: BillingPlanOption,
    onAction: (CrumbAction) -> Unit,
    onSubscribe: () -> Unit,
    onManagePlaySubscription: () -> Unit,
) {
    val buttonText = resolvePrimaryButtonText(state = state, selectedPlan = selectedPlan)
    Button(
        onClick = {
            when {
                state.isBillingLive && state.isPro -> onManagePlaySubscription()
                state.isBillingLive -> onSubscribe()
                else -> onAction(CrumbAction.SetPreviewTier(if (state.isPro) AppTier.FREE else AppTier.PRO))
            }
        },
        colors =
        ButtonDefaults.buttonColors(
            containerColor =
            if (state.isPro) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
        ),
        modifier = Modifier.fillMaxWidth().sizeIn(minHeight = 52.dp).testTag("subscription_primary_cta"),
    ) {
        Icon(Icons.Rounded.AutoAwesome, contentDescription = null)
        Spacer(modifier = Modifier.sizeIn(minWidth = 8.dp))
        Text(text = buttonText, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun resolvePrimaryButtonText(state: CrumbRatioUiState, selectedPlan: BillingPlanOption): String {
    val selectedTitle = stringResource(selectedPlan.titleRes)
    val selectedOffer = state.billingCatalog.offers[selectedPlan.billingPlan]
    val selectedPrice = selectedOffer?.formattedPrice ?: stringResource(selectedPlan.priceRes)
    return when {
        state.isBillingLive && state.isPro -> stringResource(R.string.subscription_cta_manage_active_pro)
        state.isBillingLive && selectedOffer?.hasFreeTrial == true ->
            stringResource(R.string.subscription_cta_start_trial, selectedPrice)
        state.isBillingLive ->
            stringResource(R.string.subscription_cta_subscribe_pro, "$selectedTitle ($selectedPrice)")
        state.isPro -> stringResource(R.string.subscription_cta_switch_free)
        else -> stringResource(R.string.subscription_cta_preview_pro, selectedTitle)
    }
}
