package io.appfactory.crumbratio.platform

import android.content.Context
import io.appfactory.crumbratio.domain.engine.CrumbHeuristicAdvisorEngine
import io.appfactory.crumbratio.domain.model.CrumbDiagnosticReport
import io.appfactory.crumbratio.domain.model.CrumbDiagnosticRequest

/**
 * 100% offline FOSS implementation of [AiAdvisorRepository].
 * Zero Firebase, GMS, or network calls.
 */
@Suppress("UNUSED_PARAMETER")
class PlatformAiAdvisorRepository(
    context: Context,
) : AiAdvisorRepository {
    override val backendLabel: String = "Offline Artisan Heuristic Engine (FOSS)"
    override val isCloudAiConfigured: Boolean = false

    override suspend fun diagnose(request: CrumbDiagnosticRequest): CrumbDiagnosticReport =
        CrumbHeuristicAdvisorEngine.diagnose(
            request = request,
            engineSource = backendLabel,
        )
}
