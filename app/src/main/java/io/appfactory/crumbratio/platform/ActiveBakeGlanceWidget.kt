package io.appfactory.crumbratio.platform

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.material3.ColorProviders
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import io.appfactory.crumbratio.MainActivity
import io.appfactory.crumbratio.R
import io.appfactory.crumbratio.data.local.CrumbRatioDatabase
import io.appfactory.crumbratio.data.local.toDomain
import io.appfactory.crumbratio.ui.theme.CrumbDarkColors
import io.appfactory.crumbratio.ui.theme.CrumbLightColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max

data class ActiveBakeWidgetSnapshot(
    val headerTitle: String,
    val formulaName: String,
    val stageTitle: String,
    val remainingText: String,
    val progressLabel: String,
    val hasActiveBake: Boolean,
)

class ActiveBakeGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val localizedContext = AppLocaleManager.wrapContext(context)
        val snapshot = loadSnapshot(localizedContext)
        provideContent {
            GlanceTheme(colors = ColorProviders(light = CrumbLightColors, dark = CrumbDarkColors)) {
                ActiveBakeWidgetContent(snapshot = snapshot)
            }
        }
    }

    private suspend fun loadSnapshot(context: Context): ActiveBakeWidgetSnapshot = withContext(Dispatchers.IO) {
        val session =
            runCatching {
                CrumbRatioDatabase
                    .getInstance(context)
                    .activeBakeDao()
                    .getLatestSnapshot()
                    ?.toDomain()
            }.getOrNull()

        val headerTitle = context.getString(R.string.widget_title_active_bake)

        if (session == null) {
            return@withContext ActiveBakeWidgetSnapshot(
                headerTitle = headerTitle,
                formulaName = context.getString(R.string.app_name),
                stageTitle = context.getString(R.string.widget_no_active_bake),
                remainingText = context.getString(R.string.widget_tap_to_start),
                progressLabel = context.getString(R.string.widget_zero_stages),
                hasActiveBake = false,
            )
        }

        val stage = session.stages.getOrNull(session.currentStageIndex)
        val remainingMin =
            if (session.isPaused) {
                session.remainingSecondsWhenPaused / 60
            } else {
                max(0L, (session.nextStageTriggerMs - System.currentTimeMillis()) / 60_000L).toInt()
            }
        val remainingText =
            when {
                stage == null -> context.getString(R.string.widget_all_stages_complete)
                session.isPaused -> context.getString(R.string.widget_paused_min_left, remainingMin)
                remainingMin == 0 -> context.getString(R.string.widget_due_now)
                else -> context.getString(R.string.widget_next_fold_min, remainingMin)
            }

        ActiveBakeWidgetSnapshot(
            headerTitle = headerTitle,
            formulaName = session.formulaName,
            stageTitle = stage?.title ?: context.getString(R.string.widget_bake_complete),
            remainingText = remainingText,
            progressLabel = "${session.currentStageIndex.coerceAtMost(session.stages.size)}/${session.stages.size}",
            hasActiveBake = true,
        )
    }
}

@Composable
private fun ActiveBakeWidgetContent(snapshot: ActiveBakeWidgetSnapshot) {
    val openTimerAction =
        actionStartActivity<MainActivity>(
            actionParametersOf(ActionParameters.Key<String>(MainActivity.EXTRA_START_TAB) to "timer"),
        )
    Column(
        modifier =
        GlanceModifier
            .fillMaxSize()
            .background(GlanceTheme.colors.surface)
            .padding(14.dp)
            .clickable(openTimerAction),
    ) {
        Row(modifier = GlanceModifier.fillMaxWidth()) {
            Text(
                text = snapshot.headerTitle,
                style =
                TextStyle(
                    color = GlanceTheme.colors.primary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                ),
                modifier = GlanceModifier.defaultWeight(),
            )
            if (snapshot.hasActiveBake) {
                Text(
                    text = snapshot.progressLabel,
                    style =
                    TextStyle(
                        color = GlanceTheme.colors.secondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
        }
        Spacer(modifier = GlanceModifier.height(6.dp))
        Text(
            text = snapshot.formulaName,
            style =
            TextStyle(
                color = GlanceTheme.colors.onSurface,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            ),
            maxLines = 1,
        )
        Spacer(modifier = GlanceModifier.height(4.dp))
        Text(
            text = snapshot.stageTitle,
            style =
            TextStyle(
                color = GlanceTheme.colors.onSurfaceVariant,
                fontSize = 13.sp,
            ),
            maxLines = 1,
        )
        Spacer(modifier = GlanceModifier.height(4.dp))
        Text(
            text = snapshot.remainingText,
            style =
            TextStyle(
                color = GlanceTheme.colors.primary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            ),
            maxLines = 1,
        )
    }
}

class ActiveBakeGlanceWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = ActiveBakeGlanceWidget()
}
