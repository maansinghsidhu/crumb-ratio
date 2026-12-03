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

private data class CardViewport(val width: Float, val height: Float, val scale: Float)

private data class CardDrawContext(val canvas: Canvas, val vp: CardViewport, val margin: Float, val paints: CardPaints)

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
        val ctx = CardDrawContext(canvas, vp, 32f * vp.scale, CardPaints(vp.scale))
        canvas.drawRect(0f, 0f, vp.width, vp.height, ctx.paints.bg)
        val headerBottom = drawHeader(ctx, formula, breakdown)
        val afterRowsY = drawFormulaRows(ctx, headerBottom + 30f * vp.scale, breakdown)
        if (schedule != null && afterRowsY < vp.height - 160f * vp.scale) {
            drawScheduleRows(ctx, afterRowsY + 14f * vp.scale, schedule)
        }
    }

    private fun drawHeader(ctx: CardDrawContext, formula: BreadFormula, breakdown: ScaledFormulaBreakdown): Float {
        val s = ctx.vp.scale
        val headerHeight = 96f * s
        val maxTitleWidth = ctx.vp.width - (ctx.margin * 2f)
        ctx.canvas.drawRect(0f, 0f, ctx.vp.width, headerHeight, ctx.paints.headerBg)
        ctx.canvas.drawRect(0f, headerHeight, ctx.vp.width, headerHeight + 4f * s, ctx.paints.amber)
        ctx.canvas.drawText("CRUMBRATIO · KITCHEN BENCH CARD", ctx.margin, 28f * s, ctx.paints.sub)
        ctx.canvas.drawText(
            ellipsizeText(formula.name, ctx.paints.title, maxTitleWidth),
            ctx.margin,
            58f * s,
            ctx.paints.title,
        )
        val metrics =
            "HYDRATION ${breakdown.trueHydrationPercent}% · TOTAL ${breakdown.totalDoughWeightG.toInt()}g · " +
                "${breakdown.loafCount}x ${breakdown.weightPerLoafG.toInt()}g · BAKE ${formula.bakeTempC}°C"
        ctx.canvas.drawText(ellipsizeText(metrics, ctx.paints.sub, maxTitleWidth), ctx.margin, 80f * s, ctx.paints.sub)
        return headerHeight
    }

    private fun drawFormulaRows(ctx: CardDrawContext, startY: Float, breakdown: ScaledFormulaBreakdown): Float {
        val s = ctx.vp.scale
        var y = startY
        ctx.canvas.drawText("Baker's Formula Weights", ctx.margin, y, ctx.paints.section)
        y += 16f * s
        val rowPitch = if (breakdown.rows.size > 12) 19f * s else 21f * s
        breakdown.rows.take(15).forEach { row ->
            val metricText = "${row.grams} g  (${row.bakerPercent}%)"
            val maxLabelWidth =
                (ctx.vp.width - ctx.margin * 2f - ctx.paints.mono.measureText(metricText) - 12f * s)
                    .coerceAtLeast(80f * s)
            ctx.canvas.drawLine(ctx.margin, y - 10f * s, ctx.vp.width - ctx.margin, y - 10f * s, ctx.paints.divider)
            ctx.canvas.drawText(
                ellipsizeText(row.label, ctx.paints.body, maxLabelWidth),
                ctx.margin,
                y + 4f * s,
                ctx.paints.body,
            )
            ctx.canvas.drawText(
                metricText,
                ctx.vp.width - ctx.margin,
                y + 4f * s,
                ctx.paints.mono,
            )
            y += rowPitch
        }
        return y
    }

    private fun drawScheduleRows(ctx: CardDrawContext, startY: Float, schedule: ReverseSchedulePlan) {
        val s = ctx.vp.scale
        var y = startY
        ctx.canvas.drawText("Reverse Bake Timeline", ctx.margin, y, ctx.paints.section)
        y += 16f * s
        val pitch = 17.5f * s
        schedule.steps.forEach { step ->
            if (y < ctx.vp.height - 28f * s) {
                val timeText = FermentationScheduleEngine.formatStepTime(step)
                val maxTitleWidth =
                    (ctx.vp.width - ctx.margin * 2f - ctx.paints.mono.measureText(timeText) - 12f * s)
                        .coerceAtLeast(80f * s)
                ctx.canvas.drawText(
                    ellipsizeText(step.title, ctx.paints.body, maxTitleWidth),
                    ctx.margin,
                    y,
                    ctx.paints.body,
                )
                ctx.canvas.drawText(
                    timeText,
                    ctx.vp.width - ctx.margin,
                    y,
                    ctx.paints.mono,
                )
                y += pitch
            }
        }
    }

    private fun ellipsizeText(text: String, paint: Paint, maxWidth: Float): String {
        if (paint.measureText(text) <= maxWidth) return text
        var end = text.length
        while (end > 1 && paint.measureText(text.substring(0, end) + "…") > maxWidth) {
            end--
        }
        return text.substring(0, end) + "…"
    }

    suspend fun clearExportCache(context: Context): Long = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "exports")
        if (!dir.exists()) {
            0L
        } else {
            dir.listFiles()?.filter { it.isFile }?.sumOf { file ->
                val len = file.length()
                if (file.delete()) len else 0L
            } ?: 0L
        }
    }
}

private fun createExportFile(context: Context, fileName: String): File {
    val dir = File(context.cacheDir, "exports").apply { mkdirs() }
    return File(dir, fileName)
}

private fun safeSlug(name: String): String = name
    .lowercase()
    .replace(Regex("[^a-z0-9]+"), "-")
    .trim('-')
    .ifBlank { "crumb-formula" }
