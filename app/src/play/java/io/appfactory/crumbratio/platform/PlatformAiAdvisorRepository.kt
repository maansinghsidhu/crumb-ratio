package io.appfactory.crumbratio.platform

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import io.appfactory.crumbratio.domain.engine.CrumbHeuristicAdvisorEngine
import io.appfactory.crumbratio.domain.model.CrumbDiagnosticReport
import io.appfactory.crumbratio.domain.model.CrumbDiagnosticRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Google Play implementation of [AiAdvisorRepository] powered by Firebase AI Logic (Gemini).
 * Compiles cleanly without `google-services.json` and automatically falls back to the
 * deterministic [CrumbHeuristicAdvisorEngine] when Firebase is unprovisioned or offline.
 */
class PlatformAiAdvisorRepository(
    private val context: Context,
) : AiAdvisorRepository {
    override val isCloudAiConfigured: Boolean
        get() = runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)

    override val backendLabel: String
        get() =
            if (isCloudAiConfigured) {
                "Gemini via Firebase AI Logic"
            } else {
                "Gemini Preview · Offline Heuristic Fallback"
            }

    override suspend fun diagnose(request: CrumbDiagnosticRequest): CrumbDiagnosticReport =
        withContext(Dispatchers.IO) {
            if (!isCloudAiConfigured) {
                return@withContext CrumbHeuristicAdvisorEngine.diagnose(
                    request = request,
                    engineSource = backendLabel,
                )
            }

            runCatching {
                val model =
                    Firebase
                        .ai(backend = GenerativeBackend.googleAI())
                        .generativeModel(MODEL_NAME)
                val prompt = buildPrompt(request)
                val response = model.generateContent(prompt)
                val text = response.text?.trim().orEmpty()
                if (text.isBlank()) {
                    error("Empty Gemini response")
                }
                parseGeminiResponse(request, text)
            }.getOrElse {
                CrumbHeuristicAdvisorEngine.diagnose(
                    request = request,
                    engineSource = "Offline Heuristic Fallback (Cloud Unavailable)",
                )
            }
        }

    private fun buildPrompt(request: CrumbDiagnosticRequest): String =
        """
        You are an artisan sourdough master baker. Diagnose this bake succinctly:
        Formula: ${request.formulaName}
        True Hydration: ${request.trueHydrationPercent}%
        Whole Grain Share: ${request.wholeGrainPercent}%
        Ambient Temp: ${request.ambientTempC} C
        Bulk Fermentation: ${request.bulkHours} hours
        Starter Ratio: ${request.starterRatio.label}
        Observed Symptom: ${request.symptom.label}
        Baker Notes: ${request.notes.ifBlank { "None" }}

        Respond in 4 short plain-text lines starting with:
        HEADLINE: ...
        CAUSE: ...
        FIX: ... (semicolon-separated 2-3 immediate fixes)
        NEXT: ... (semicolon-separated 2-3 next-bake adjustments)
        """.trimIndent()

    private fun parseGeminiResponse(
        request: CrumbDiagnosticRequest,
        rawText: String,
    ): CrumbDiagnosticReport {
        val lines = rawText.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val headline =
            lines
                .firstOrNull { it.startsWith("HEADLINE:", ignoreCase = true) }
                ?.substringAfter(":")
                ?.trim()
                ?.ifBlank { null }
                ?: "Gemini Crumb Diagnosis (${request.formulaName})"
        val cause =
            lines
                .firstOrNull { it.startsWith("CAUSE:", ignoreCase = true) }
                ?.substringAfter(":")
                ?.trim()
                ?.ifBlank { null }
                ?: rawText.take(260)
        val fixes =
            lines
                .firstOrNull { it.startsWith("FIX:", ignoreCase = true) }
                ?.substringAfter(":")
                ?.split(";")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                .orEmpty()
                .ifEmpty { listOf("Verify core bake temp reaches 98°C and cool 90 minutes before slicing.") }
        val next =
            lines
                .firstOrNull { it.startsWith("NEXT:", ignoreCase = true) }
                ?.substringAfter(":")
                ?.split(";")
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                .orEmpty()
                .ifEmpty { listOf("Track aliquot volumetric rise (45-60%) at ${request.ambientTempC}°C.") }

        return CrumbDiagnosticReport(
            engineSource = "Gemini 2.5 Flash (Firebase AI Logic)",
            headline = headline,
            rootCause = cause,
            immediateFixes = fixes,
            nextBakeAdjustments = next,
            confidenceLabel = "Cloud AI Synthesis",
        )
    }

    companion object {
        private const val MODEL_NAME = "gemini-2.5-flash"
    }
}
