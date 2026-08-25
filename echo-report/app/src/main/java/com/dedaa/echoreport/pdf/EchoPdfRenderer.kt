package com.dedaa.echoreport.pdf

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.dedaa.echoreport.data.ReportStore
import com.dedaa.echoreport.model.ClinicProfile
import com.dedaa.echoreport.model.EchoReport
import com.dedaa.echoreport.model.Measurements
import com.dedaa.echoreport.model.Sex
import com.dedaa.echoreport.model.Templates
import java.io.File
import java.io.FileOutputStream

/**
 * Draws the report onto A4 pages (595 x 842 pt). Content flows: whenever a block does
 * not fit in the remaining height a new page is started automatically.
 */
class EchoPdfRenderer(
    private val report: EchoReport,
    private val profile: ClinicProfile,
) {

    private val pageWidth = 595
    private val pageHeight = 842
    private val marginLeft = 42f
    private val marginRight = 42f
    private val marginTop = 40f
    private val marginBottom = 52f
    private val contentWidth get() = pageWidth - marginLeft - marginRight

    private val teal = Color.parseColor("#0E7C7B")
    private val tealDark = Color.parseColor("#08514F")
    private val ink = Color.parseColor("#16211F")
    private val muted = Color.parseColor("#6B7A78")
    private val hairline = Color.parseColor("#C9D8D6")
    private val panel = Color.parseColor("#F1F7F6")
    private val alert = Color.parseColor("#B3261E")

    private val sans = Typeface.create("sans-serif", Typeface.NORMAL)
    private val sansMedium = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    private val sansBold = Typeface.create("sans-serif", Typeface.BOLD)

    private fun paint(size: Float, face: Typeface, color: Int): Paint = Paint().apply {
        isAntiAlias = true
        textSize = size
        typeface = face
        this.color = color
    }

    private lateinit var document: PdfDocument
    private lateinit var page: PdfDocument.Page
    private lateinit var canvas: Canvas
    private var pageNumber = 0
    private var y = 0f

    fun writeTo(file: File) {
        val doc = build()
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
    }

    fun build(): PdfDocument {
        document = PdfDocument()
        pageNumber = 0
        startPage()

        drawLetterhead()
        drawTitle()
        drawPatientBlock()
        drawMeasurements()
        drawFindings()
        drawConclusion()
        drawSignature()

        finishPage()
        return document
    }

    // ---------------------------------------------------------------- page flow

    private fun startPage() {
        pageNumber += 1
        val info = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        page = document.startPage(info)
        canvas = page.canvas
        y = marginTop
        if (pageNumber > 1) drawContinuationHeader()
    }

    private fun finishPage() {
        drawFooter()
        document.finishPage(page)
    }

    private fun newPage() {
        finishPage()
        startPage()
    }

    private fun ensure(height: Float) {
        if (y + height > pageHeight - marginBottom) newPage()
    }

    // ---------------------------------------------------------------- blocks

    private fun drawLetterhead() {
        val name = profile.clinicName.ifBlank { "Echocardiography Laboratory" }
        canvas.drawText(name, marginLeft, y + 16f, paint(16f, sansBold, tealDark))

        val sub = profile.clinicSubtitle
        if (sub.isNotBlank()) {
            canvas.drawText(sub, marginLeft, y + 30f, paint(9f, sans, muted))
        }

        val right = paint(8.5f, sans, muted).apply { textAlign = Paint.Align.RIGHT }
        var ry = y + 10f
        if (profile.phone.isNotBlank()) {
            canvas.drawText(profile.phone, pageWidth - marginRight, ry, right)
            ry += 11f
        }
        if (profile.address.isNotBlank()) {
            canvas.drawText(profile.address, pageWidth - marginRight, ry, right)
        }

        y += 38f
        canvas.drawRect(marginLeft, y, pageWidth - marginRight, y + 2f, Paint().apply { color = teal })
        y += 16f
    }

    private fun drawContinuationHeader() {
        val p = paint(8.5f, sans, muted)
        val label = "${report.patientName.ifBlank { "-" }}  |  Echocardiography report  |  " +
            ReportStore.formatDate(report.studyDate)
        canvas.drawText(label, marginLeft, y + 8f, p)
        y += 14f
        canvas.drawRect(marginLeft, y, pageWidth - marginRight, y + 0.8f, Paint().apply { color = hairline })
        y += 14f
    }

    private fun drawTitle() {
        val p = paint(13f, sansBold, ink).apply {
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.14f
        }
        canvas.drawText("ECHOCARDIOGRAPHY REPORT", pageWidth / 2f, y + 12f, p)
        y += 26f
    }

    private fun drawPatientBlock() {
        val rows = listOf(
            "Patient name" to report.patientName.ifBlank { "-" },
            "File no." to report.fileNo.ifBlank { "-" },
            "Age" to report.age.ifBlank { "-" },
            "Sex" to if (report.sex == Sex.FEMALE) "Female" else "Male",
            "Referring doctor" to report.referringDoctor.ifBlank { "-" },
            "Study date" to ReportStore.formatDate(report.studyDate),
        )
        val vitals = buildList {
            if (report.bloodPressure.isNotBlank()) add("BP ${report.bloodPressure} mmHg")
            if (report.heartRate.isNotBlank()) add("HR ${report.heartRate} bpm")
            if (report.rhythm.isNotBlank()) add(report.rhythm)
            report.bsa()?.let { add("BSA ${Measurements.round1(it)} m²") }
        }

        val lineHeight = 15f
        val bodyHeight = lineHeight * 3 + 12f +
            (if (vitals.isNotEmpty()) lineHeight else 0f) +
            (if (report.indication.isNotBlank()) lineHeight else 0f)
        ensure(bodyHeight + 10f)

        val top = y
        val boxHeight = bodyHeight
        canvas.drawRoundRect(
            RectF(marginLeft, top, pageWidth - marginRight, top + boxHeight),
            4f, 4f,
            Paint().apply { color = panel },
        )

        val labelPaint = paint(8f, sans, muted)
        val valuePaint = paint(10f, sansMedium, ink)
        val colWidth = contentWidth / 2f
        var row = 0
        rows.chunked(2).forEach { pair ->
            val ry = top + 8f + row * lineHeight
            pair.forEachIndexed { index, (label, value) ->
                val x = marginLeft + 10f + index * colWidth
                canvas.drawText("$label:", x, ry + 7f, labelPaint)
                canvas.drawText(value, x + 78f, ry + 7f, valuePaint)
            }
            row += 1
        }

        var extraY = top + 8f + row * lineHeight
        if (vitals.isNotEmpty()) {
            canvas.drawText("Vitals:", marginLeft + 10f, extraY + 7f, labelPaint)
            canvas.drawText(vitals.joinToString("   ·   "), marginLeft + 88f, extraY + 7f, valuePaint)
            extraY += lineHeight
        }
        if (report.indication.isNotBlank()) {
            canvas.drawText("Indication:", marginLeft + 10f, extraY + 7f, labelPaint)
            canvas.drawText(report.indication, marginLeft + 88f, extraY + 7f, valuePaint)
        }

        y = top + boxHeight + 16f
    }

    private fun drawMeasurements() {
        val values = report.resolvedMeasurements()
        val present = Measurements.all.filter { values[it.key]?.isNotBlank() == true }
        if (present.isEmpty()) return

        sectionHeading("MEASUREMENTS")

        val rowHeight = 14f
        val colWidth = contentWidth / 2f
        val rowsPerColumn = (present.size + 1) / 2
        ensure(rowHeight * (rowsPerColumn + 1) + 8f)

        val headPaint = paint(7.5f, sansBold, muted).apply { letterSpacing = 0.06f }
        val top = y
        listOf(0, 1).forEach { col ->
            val x = marginLeft + col * colWidth
            canvas.drawText("PARAMETER", x, top + 8f, headPaint)
            canvas.drawText("VALUE", x + colWidth - 118f, top + 8f, headPaint)
            canvas.drawText("NORMAL", x + colWidth - 68f, top + 8f, headPaint)
        }
        canvas.drawRect(
            marginLeft, top + 12f, pageWidth - marginRight, top + 12.7f,
            Paint().apply { color = hairline },
        )

        present.forEachIndexed { index, def ->
            val col = index / rowsPerColumn
            val rowInCol = index % rowsPerColumn
            val x = marginLeft + col * colWidth
            val ry = top + 24f + rowInCol * rowHeight

            val raw = values[def.key].orEmpty()
            val abnormal = def.isAbnormal(raw, report.sex) == true
            val valueColor = if (abnormal) alert else ink
            val valueFace = if (abnormal) sansBold else sansMedium
            val suffix = if (def.unit.isBlank()) "" else " ${def.unit}"
            val flag = if (abnormal) " *" else ""

            canvas.drawText("${def.key}", x, ry, paint(9f, sansMedium, ink))
            canvas.drawText(def.label, x + 42f, ry, paint(7.5f, sans, muted))
            canvas.drawText("$raw$suffix$flag", x + colWidth - 118f, ry, paint(9f, valueFace, valueColor))
            canvas.drawText(def.rangeText(report.sex), x + colWidth - 68f, ry, paint(7.5f, sans, muted))
        }

        y = top + 24f + rowsPerColumn * rowHeight + 4f

        val anyAbnormal = present.any { def ->
            def.isAbnormal(values[def.key].orEmpty(), report.sex) == true
        }
        if (anyAbnormal) {
            canvas.drawText(
                "* outside the reference range for a ${if (report.sex == Sex.FEMALE) "female" else "male"} adult.",
                marginLeft, y + 8f, paint(7.5f, sans, alert),
            )
            y += 14f
        }
        y += 8f
    }

    private fun drawFindings() {
        sectionHeading("FINDINGS")
        Templates.sections.forEach { def ->
            val text = report.sectionText(def.key).trim()
            if (text.isEmpty()) return@forEach
            drawLabelledParagraph(def.title, text)
        }
        y += 4f
    }

    private fun drawConclusion() {
        val text = report.conclusion.trim()
        val rec = report.recommendation.trim()
        if (text.isEmpty() && rec.isEmpty()) return

        sectionHeading("CONCLUSION")
        if (text.isNotEmpty()) {
            val lines = wrap(text, contentWidth - 20f, paint(10f, sansMedium, ink))
            val boxHeight = lines.size * 14f + 16f
            ensure(boxHeight + 6f)
            canvas.drawRoundRect(
                RectF(marginLeft, y, pageWidth - marginRight, y + boxHeight),
                4f, 4f,
                Paint().apply { color = panel },
            )
            canvas.drawRect(marginLeft, y, marginLeft + 3f, y + boxHeight, Paint().apply { color = teal })
            lines.forEachIndexed { i, line ->
                canvas.drawText(line, marginLeft + 14f, y + 20f + i * 14f, paint(10f, sansMedium, ink))
            }
            y += boxHeight + 10f
        }
        if (rec.isNotEmpty()) {
            drawLabelledParagraph("Recommendation", rec)
        }
    }

    private fun drawSignature() {
        ensure(66f)
        y += 12f
        val x = pageWidth - marginRight - 190f
        canvas.drawRect(x, y, pageWidth - marginRight, y + 0.8f, Paint().apply { color = hairline })
        canvas.drawText(
            profile.doctorName.ifBlank { "Reporting physician" },
            x, y + 16f, paint(10f, sansBold, ink),
        )
        if (profile.doctorTitle.isNotBlank()) {
            canvas.drawText(profile.doctorTitle, x, y + 29f, paint(8.5f, sans, muted))
        }
        canvas.drawText(
            "Reported on ${ReportStore.formatDateTime(report.createdAt)}",
            x, y + 42f, paint(7.5f, sans, muted),
        )
        y += 50f
    }

    private fun drawFooter() {
        val p = paint(7f, sans, muted)
        val footY = pageHeight - marginBottom + 24f
        canvas.drawRect(
            marginLeft, footY - 14f, pageWidth - marginRight, footY - 13.4f,
            Paint().apply { color = hairline },
        )
        canvas.drawText(
            "This report describes the echocardiographic findings only and must be interpreted "
                + "together with the clinical picture.",
            marginLeft, footY, p,
        )
        canvas.drawText(
            "Page $pageNumber",
            pageWidth - marginRight, footY,
            paint(7f, sans, muted).apply { textAlign = Paint.Align.RIGHT },
        )
    }

    // ---------------------------------------------------------------- helpers

    private fun sectionHeading(title: String) {
        ensure(24f)
        val p = paint(8.5f, sansBold, teal).apply { letterSpacing = 0.12f }
        canvas.drawText(title, marginLeft, y + 8f, p)
        y += 12f
        canvas.drawRect(marginLeft, y, pageWidth - marginRight, y + 0.8f, Paint().apply { color = hairline })
        y += 12f
    }

    private fun drawLabelledParagraph(label: String, text: String) {
        val labelPaint = paint(9f, sansBold, tealDark)
        val bodyPaint = paint(9.5f, sans, ink)
        val lines = wrap(text, contentWidth - 4f, bodyPaint)
        ensure(14f + lines.size * 13f + 6f)
        canvas.drawText(label, marginLeft, y + 8f, labelPaint)
        y += 13f
        lines.forEach { line ->
            ensure(13f)
            canvas.drawText(line, marginLeft + 4f, y + 8f, bodyPaint)
            y += 13f
        }
        y += 6f
    }

    /** Greedy word wrap; the report body is Latin text so measuring words is enough. */
    private fun wrap(text: String, width: Float, paint: Paint): List<String> {
        val out = mutableListOf<String>()
        text.split("\n").forEach { rawLine ->
            val words = rawLine.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            if (words.isEmpty()) {
                out += ""
                return@forEach
            }
            var current = StringBuilder()
            words.forEach { word ->
                val candidate = if (current.isEmpty()) word else "$current $word"
                if (paint.measureText(candidate) <= width) {
                    current = StringBuilder(candidate)
                } else {
                    if (current.isNotEmpty()) out += current.toString()
                    current = StringBuilder(word)
                }
            }
            if (current.isNotEmpty()) out += current.toString()
        }
        return out
    }
}
