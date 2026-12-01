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

private data class CardViewport(
    val width: Float,
    val height: Float,
    val scale: Float,
)

private class CardPaints(scale: Float) {
    val bg = Paint().apply { color = Color.rgb(250, 245, 236) }
    val headerBg = Paint().apply { color = Color.rgb(31, 23, 19) }
    val amber = Paint().apply { color = Color.rgb(180, 83, 9) }
    val divider =
        Paint().apply {
            color = Color.rgb(221, 210, 192)
            strokeWidth = 1f * scale
        }
    val title =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(250, 245, 236)
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textSize = 20f * scale
        }
    val sub =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(245, 166, 91)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textSize = 10f * scale
        }
    val section =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(136, 19, 55)
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            textSize = 13f * scale
        }
    val body =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(31, 23, 19)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textSize = 10.5f * scale
        }
    val mono =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(31, 23, 19)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textSize = 10f * scale
            textAlign = Paint.Align.RIGHT
        }
}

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
            val viewport = CardViewport(PDF_WIDTH.toFloat(), PDF_HEIGHT.toFloat(), 1f)
            drawRecipeCard(page.canvas, viewport, formula, breakdown, schedule)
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
            val viewport =
                CardViewport(
                    width = PNG_WIDTH.toFloat(),
                    height = PNG_HEIGHT.toFloat(),
                    scale = PNG_WIDTH.toFloat() / PDF_WIDTH.toFloat(),
                )
            drawRecipeCard(Canvas(bitmap), viewport, formula, breakdown, schedule)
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
        vp: CardViewport,
        formula: BreadFormula,
        breakdown: ScaledFormulaBreakdown,
        schedule: ReverseSchedulePlan?,
    ) {
        val paints = CardPaints(vp.scale)
        canvas.drawRect(0f, 0f, vp.width, vp.height, paints.bg)
        val margin = 32f * vp.scale
        val headerBottom = drawHeader(canvas, vp, margin, formula, breakdown, paints)
        val afterRowsY = drawFormulaRows(canvas, vp, margin, headerBottom + 30f * vp.scale, breakdown, paints)
        if (schedule != null && afterRowsY < vp.height - 160f * vp.scale) {
            drawScheduleRows(canvas, vp, margin, afterRowsY + 14f * vp.scale, schedule, paints)
        }
    }

    private fun drawHeader(
        canvas: Canvas,
        vp: CardViewport,
        margin: Float,
        formula: BreadFormula,
        breakdown: ScaledFormulaBreakdown,
        paints: CardPaints,
    ): Float {
        val headerHeight = 96f * vp.scale
        canvas.drawRect(0f, 0f, vp.width, headerHeight, paints.headerBg)
        canvas.drawRect(0f, headerHeight, vp.width, headerHeight + 4f * vp.scale, paints.amber)
        canvas.drawText("CRUMBRATIO · KITCHEN BENCH CARD", margin, 28f * vp.scale, paints.sub)
        canvas.drawText(formula.name, margin, 58f * vp.scale, paints.title)
        val metrics =
            "HYDRATION ${breakdown.trueHydrationPercent}% · TOTAL ${breakdown.totalDoughWeightG.toInt()}g · " +
                "${breakdown.loafCount}x ${breakdown.weightPerLoafG.toInt()}g · BAKE ${formula.bakeTempC}°C"
        canvas.drawText(metrics, margin, 80f * vp.scale, paints.sub)
        return headerHeight
    }

    private fun drawFormulaRows(
        canvas: Canvas,
        vp: CardViewport,
        margin: Float,
        startY: Float,
        breakdown: ScaledFormulaBreakdown,
        paints: CardPaints,
    ): Float {
        var y = startY
        canvas.drawText("Baker's Formula Weights", margin, y, paints.section)
        y += 16f * vp.scale
        breakdown.rows.take(14).forEach { row ->
            canvas.drawLine(margin, y - 10f * vp.scale, vp.width - margin, y - 10f * vp.scale, paints.divider)
            canvas.drawText(row.label, margin, y + 4f * vp.scale, paints.body)
            canvas.drawText("${row.grams} g  (${row.bakerPercent}%)", vp.width - margin, y + 4f * vp.scale, paints.mono)
            y += 22f * vp.scale
        }
        return y
    }

    private fun drawScheduleRows(
        canvas: Canvas,
        vp: CardViewport,
        margin: Float,
        startY: Float,
        schedule: ReverseSchedulePlan,
        paints: CardPaints,
    ) {
        var y = startY
        canvas.drawText("Reverse Bake Timeline", margin, y, paints.section)
        y += 18f * vp.scale
        schedule.steps.take(9).forEach { step ->
            if (y < vp.height - 42f * vp.scale) {
                canvas.drawText(step.title, margin, y, paints.body)
                canvas.drawText(FermentationScheduleEngine.formatStepTime(step), vp.width - margin, y, paints.mono)
                y += 20f * vp.scale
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
