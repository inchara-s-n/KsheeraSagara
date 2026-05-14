package com.ksheerasagara.app.utils

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.ksheerasagara.app.data.local.entities.ExpenseCategory
import com.ksheerasagara.app.data.models.CowProfit
import com.ksheerasagara.app.data.models.ProfitSummary
import com.ksheerasagara.app.data.models.toRupees
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PdfReportGenerator @Inject constructor() {
    fun generateMonthlyReport(
        context: Context,
        summary: ProfitSummary,
        cowProfits: List<CowProfit>,
        categoryTotals: Map<ExpenseCategory, Double>,
        monthLabel: String
    ): File {
        val doc = PdfDocument()
        val page = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, 1).create())
        val canvas = page.canvas
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(33, 33, 33) }
        var y = 52f

        paint.textSize = 24f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Ksheera-Sagara Monthly Report", 42f, y, paint)
        y += 30f
        paint.textSize = 14f
        paint.typeface = Typeface.DEFAULT
        canvas.drawText(monthLabel, 42f, y, paint)
        y += 38f

        fun row(label: String, value: String, color: Int = Color.rgb(33, 33, 33)) {
            paint.color = Color.rgb(90, 90, 90)
            paint.textSize = 13f
            paint.typeface = Typeface.DEFAULT
            canvas.drawText(label, 42f, y, paint)
            paint.color = color
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText(value, 250f, y, paint)
            y += 24f
        }

        row("Total Income", summary.income.toRupees(), Color.rgb(46, 125, 50))
        row("Total Expense", summary.expense.toRupees(), Color.rgb(244, 67, 54))
        row("Net Profit/Loss", summary.profit.toRupees(), if (summary.profit >= 0) Color.rgb(46, 125, 50) else Color.rgb(244, 67, 54))
        row("Total Milk", "%.1f Liters".format(summary.liters))
        row("Profit per Liter", summary.profitPerLiter.toRupees())

        y += 16f
        paint.color = Color.rgb(33, 33, 33)
        paint.textSize = 17f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Expense Breakdown", 42f, y, paint)
        y += 26f
        categoryTotals.forEach { (category, total) -> row(category.name.lowercase().replaceFirstChar { it.titlecase() }, total.toRupees()) }

        y += 16f
        paint.color = Color.rgb(33, 33, 33)
        paint.textSize = 17f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        canvas.drawText("Cow-wise Performance", 42f, y, paint)
        y += 26f
        cowProfits.take(10).forEach {
            row("${it.cowName} (${it.totalLiters.format1()} L)", it.netProfit.toRupees(), if (it.netProfit >= 0) Color.rgb(46, 125, 50) else Color.rgb(244, 67, 54))
        }

        doc.finishPage(page)
        val dir = File(context.getExternalFilesDir(null), "reports").apply { mkdirs() }
        val file = File(dir, "Ksheera_Report_${System.currentTimeMillis()}.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        return file
    }
}

fun Double.format1(): String = "%,.1f".format(this)
