package io.appfactory.crumbratio.platform

import io.appfactory.crumbratio.domain.model.CrumbDiagnosticReport
import io.appfactory.crumbratio.domain.model.CrumbDiagnosticRequest

/**
 * PRO AI Sourdough & Crumb Troubleshooter contract.
 * - `src/foss/`: 100% offline rule-based artisan heuristic engine (zero GMS/Firebase).
 * - `src/play/`: Firebase AI Logic (Gemini) with automatic offline heuristic fallback
 *   when `google-services.json` is not yet provisioned or network is unavailable.
 */
interface AiAdvisorRepository {
    val backendLabel: String
    val isCloudAiConfigured: Boolean

    suspend fun diagnose(request: CrumbDiagnosticRequest): CrumbDiagnosticReport
}
