package io.appfactory.crumbratio.platform

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import io.appfactory.crumbratio.domain.backup.RecipePackCodec
import io.appfactory.crumbratio.domain.engine.FermentationScheduleEngine
import io.appfactory.crumbratio.domain.model.BreadFormula
import io.appfactory.crumbratio.domain.model.ReverseSchedulePlan
import io.appfactory.crumbratio.domain.model.ScaledFormulaBreakdown
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * PRO Printable Kitchen Recipe & Schedule Card PDF/PNG Exporter + JSON Recipe Pack Sharing.
 */
object RecipeCardExporter {
    private const val PDF_WIDTH = 595
    private const val PDF_HEIGHT = 842
    private const val PNG_WIDTH = 1080
    private const val PNG_HEIGHT = 1520

    suspend fun exportPdfCard(
        context: Context,
        formula: BreadFormula,
        breakdown: ScaledFormulaBreakdown,
        schedule: ReverseSchedulePlan?,
    ): File = withContext(Dispatchers.IO) {
        val doc = PdfDocument()
        try {
            val pageInfo = PdfDocument.PageInfo.Builder(PDF_WIDTH, PDF_HEIGHT, 1).create()
            val page = doc.startPage(pageInfo)
            drawRecipeCard(
                canvas = page.canvas,
                width = PDF_WIDTH.toFloat(),
                height = PDF_HEIGHT.toFloat(),
                scale = 1f,
                formula = formula,
                breakdown = breakdown,
                schedule = schedule,
            )
            doc.finishPage(page)

            val outFile = createExportFile(context, "${safeSlug(formula.name)}-card.pdf")
            FileOutputStream(outFile).use { doc.writeTo(it) }
            outFile
        } finally {
            doc.close()
        }
    }

    suspend fun exportPngCard(
        context: Context,
        formula: BreadFormula,
        breakdown: ScaledFormulaBreakdown,
        schedule: ReverseSchedulePlan?,
    ): File = withContext(Dispatchers.IO) {
        val bitmap = Bitmap.createBitmap(PNG_WIDTH, PNG_HEIGHT, Bitmap.Config.ARGB_8888)
        try {
            val canvas = Canvas(bitmap)
            drawRecipeCard(
                canvas = canvas,
                width = PNG_WIDTH.toFloat(),
                height = PNG_HEIGHT.toFloat(),
                scale = PNG_WIDTH.toFloat() / PDF_WIDTH.toFloat(),
                formula = formula,
                breakdown = breakdown,
                schedule = schedule,
            )
            val outFile = createExportFile(context, "${safeSlug(formula.name)}-card.png")
            FileOutputStream(outFile).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, stream)
            }
            outFile
        } finally {
            bitmap.recycle()
        }
    }

    suspend fun exportJsonPack(
        context: Context,
        formulas: List<BreadFormula>,
        nowMs: Long = System.currentTimeMillis(),
    ): File = withContext(Dispatchers.IO) {
        val outFile = createExportFile(context, "crumbratio-recipe-pack.json")
        outFile.writeText(RecipePackCodec.encodePack(formulas, nowMs))
        outFile
    }

    fun shareFile(context: Context, file: File, mimeType: String, title: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val shareIntent =
            Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, title)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        val chooser =
            Intent.createChooser(shareIntent, title).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        context.startActivity(chooser)
    }

    private fun drawRecipeCard(
        canvas: Canvas,
        width: Float,
        height: Float,
        scale: Float,
        formula: BreadFormula,
        breakdown: ScaledFormulaBreakdown,
        schedule: ReverseSchedulePlan?,
    ) {
        val bgPaint = Paint().apply { color = Color.rgb(250, 245, 236) }
        val headerBg = Paint().apply { color = Color.rgb(31, 23, 19) }
        val amberPaint = Paint().apply { color = Color.rgb(180, 83, 9) }
        val dividerPaint =
            Paint().apply {
                color = Color.rgb(221, 210, 192)
                strokeWidth = 1f * scale
            }
        val titlePaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(250, 245, 236)
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                textSize = 20f * scale
            }
        val subPaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(245, 166, 91)
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                textSize = 10f * scale
            }
        val sectionPaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(136, 19, 55)
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                textSize = 13f * scale
            }
        val bodyPaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(31, 23, 19)
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                textSize = 10.5f * scale
            }
        val monoPaint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(31, 23, 19)
                typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                textSize = 10f * scale
                textAlign = Paint.Align.RIGHT
            }

        canvas.drawRect(0f, 0f, width, height, bgPaint)
        val margin = 32f * scale
        val headerHeight = 96f * scale
        canvas.drawRect(0f, 0f, width, headerHeight, headerBg)
        canvas.drawRect(0f, headerHeight, width, headerHeight + 4f * scale, amberPaint)

        canvas.drawText("CRUMBRATIO · KITCHEN BENCH CARD", margin, 28f * scale, subPaint)
        canvas.drawText(formula.name, margin, 58f * scale, titlePaint)
        val metrics =
            "HYDRATION ${breakdown.trueHydrationPercent}% · TOTAL ${breakdown.totalDoughWeightG.toInt()}g · " +
                "${breakdown.loafCount}x ${breakdown.weightPerLoafG.toInt()}g · BAKE ${formula.bakeTempC}°C"
        canvas.drawText(metrics, margin, 80f * scale, subPaint)

        var y = headerHeight + 30f * scale
        canvas.drawText("Baker's Formula Weights", margin, y, sectionPaint)
        y += 16f * scale

        breakdown.rows.take(14).forEach { row ->
            canvas.drawLine(margin, y - 10f * scale, width - margin, y - 10f * scale, dividerPaint)
            canvas.drawText(row.label, margin, y + 4f * scale, bodyPaint)
            canvas.drawText("${row.grams} g  (${row.bakerPercent}%)", width - margin, y + 4f * scale, monoPaint)
            y += 22f * scale
        }

        if (schedule != null && y < height - 160f * scale) {
            y += 14f * scale
            canvas.drawText("Reverse Bake Timeline", margin, y, sectionPaint)
            y += 18f * scale
            schedule.steps.take(9).forEach { step ->
                if (y < height - 42f * scale) {
                    canvas.drawText(step.title, margin, y, bodyPaint)
                    canvas.drawText(
                        FermentationScheduleEngine.formatStepTime(step),
                        width - margin,
                        y,
                        monoPaint,
                    )
                    y += 20f * scale
                }
            }
        }
    }

    private fun createExportFile(context: Context, fileName: String): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        return File(dir, fileName)
    }

    private fun safeSlug(name: String): String =
        name
            .lowercase()
            .replace(Regex("[^a-z0-9]+"), "-")
            .trim('-')
            .ifBlank { "crumb-formula" }
}
