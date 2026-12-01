package io.appfactory.crumbratio.platform

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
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
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import io.appfactory.crumbratio.MainActivity
import io.appfactory.crumbratio.data.local.CrumbRatioDatabase
import io.appfactory.crumbratio.data.local.toDomain
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max

data class ActiveBakeWidgetSnapshot(
    val formulaName: String,
    val stageTitle: String,
    val remainingText: String,
    val progressLabel: String,
    val hasActiveBake: Boolean,
)

class ActiveBakeGlanceWidget : GlanceAppWidget() {
    override suspend fun provideGlance(
        context: Context,
        id: GlanceId,
    ) {
        val snapshot = loadSnapshot(context)
        provideContent {
            GlanceTheme {
                ActiveBakeWidgetContent(snapshot = snapshot)
            }
        }
    }

    private suspend fun loadSnapshot(context: Context): ActiveBakeWidgetSnapshot =
        withContext(Dispatchers.IO) {
            val session =
                runCatching {
                    CrumbRatioDatabase
                        .getInstance(context)
                        .activeBakeDao()
                        .getLatestSnapshot()
                        ?.toDomain()
                }.getOrNull()

            if (session == null) {
                return@withContext ActiveBakeWidgetSnapshot(
                    formulaName = "CrumbRatio",
                    stageTitle = "No active bake",
                    remainingText = "Tap to start a formula & fold timer",
                    progressLabel = "0 / 0 stages",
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
                    stage == null -> "All fermentation stages complete"
                    session.isPaused -> "Paused · ${remainingMin}m left"
                    remainingMin == 0 -> "Due now · Tap to mark fold done"
                    else -> "Next fold in ${remainingMin}m"
                }

            ActiveBakeWidgetSnapshot(
                formulaName = session.formulaName,
                stageTitle = stage?.title ?: "Bake Complete",
                remainingText = remainingText,
                progressLabel = "${session.currentStageIndex.coerceAtMost(session.stages.size)}/${session.stages.size}",
                hasActiveBake = true,
            )
        }
}

@Composable
private fun ActiveBakeWidgetContent(snapshot: ActiveBakeWidgetSnapshot) {
    Column(
        modifier =
            GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.surface)
                .padding(14.dp)
                .clickable(actionStartActivity<MainActivity>()),
    ) {
        Row(modifier = GlanceModifier.fillMaxWidth()) {
            Text(
                text = "CrumbRatio · Active Bake",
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
