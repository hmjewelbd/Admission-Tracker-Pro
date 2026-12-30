package com.example.utils

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.BuildConfig
import com.example.data.model.AdmissionNotice
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class PdfExportResult(
    val shareUri: Uri,
    val displayPath: String
)

object PdfNoticeExporter {

    suspend fun exportNoticePdf(context: Context, notice: AdmissionNotice): Result<PdfExportResult> =
        withContext(Dispatchers.IO) {
            runCatching {
                val pdf = PdfDocument()
                val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 72dpi
                val page = pdf.startPage(pageInfo)
                val canvas = page.canvas

                val headerPaint = Paint().apply {
                    color = Color.rgb(11, 110, 79)
                    style = Paint.Style.FILL
                }
                canvas.drawRect(0f, 0f, 595f, 118f, headerPaint)

                val brandPaint = Paint().apply {
                    color = Color.rgb(209, 250, 229)
                    textSize = 11f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                }
                canvas.drawText("ADMISSION TRACKER PRO  •  OFFICIAL CIRCULAR SUMMARY", 40f, 40f, brandPaint)

                val titlePaint = Paint().apply {
                    color = Color.WHITE
                    textSize = 20f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                }
                canvas.drawText(notice.universityName.take(44), 40f, 72f, titlePaint)

                val subPaint = Paint().apply {
                    color = Color.rgb(254, 243, 199)
                    textSize = 13f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                }
                canvas.drawText("${notice.universityShort}  |  ${notice.unit}".take(65), 40f, 96f, subPaint)

                val labelPaint = Paint().apply {
                    color = Color.rgb(71, 85, 105)
                    textSize = 11f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                }
                val valuePaint = Paint().apply {
                    color = Color.rgb(15, 23, 42)
                    textSize = 13.5f
                    typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
                }
                val dividerPaint = Paint().apply {
                    color = Color.rgb(226, 232, 240)
                    strokeWidth = 1f
                }

                var y = 158f
                fun drawRow(label: String, value: String) {
                    canvas.drawText(label, 40f, y, labelPaint)
                    y += 18f
                    val lines = wrapText(value.ifBlank { "N/A" }, valuePaint, 515f)
                    for (line in lines) {
                        canvas.drawText(line, 40f, y, valuePaint)
                        y += 18f
                    }
                    y += 6f
                    canvas.drawLine(40f, y, 555f, y, dividerPaint)
                    y += 20f
                }

                drawRow("NOTICE TITLE", notice.title)
                drawRow("CATEGORY & STATUS", "${notice.category}  •  ${notice.status}")
                drawRow("APPLICATION WINDOW", "${notice.applicationStart.ifBlank { "Open" }}  →  ${notice.applicationDeadline}")
                drawRow("ADMISSION EXAM DATE", notice.examDate)
                drawRow("APPLICATION FEE", notice.applicationFee)
                drawRow("ELIGIBILITY", notice.eligibility)
                drawRow("SUMMARY", notice.summary)
                drawRow("OFFICIAL PORTAL", notice.officialUrl)

                val footerPaint = Paint().apply {
                    color = Color.rgb(100, 116, 139)
                    textSize = 10f
                }
                canvas.drawText("Generated offline by Admission Tracker Pro", 40f, 804f, footerPaint)

                pdf.finishPage(page)

                val fileName = "${notice.universityShort.lowercase().replace(Regex("[^a-z0-9]"), "_")}_admission_notice.pdf"
                val cacheDir = File(context.cacheDir, "notices_pdf").apply { mkdirs() }
                val cacheFile = File(cacheDir, fileName)
                FileOutputStream(cacheFile).use { out -> pdf.writeTo(out) }

                var savedPath = cacheFile.absolutePath
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                        put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                        put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/AdmissionTrackerPro")
                    }
                    val resolver = context.contentResolver
                    val mediaUri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    if (mediaUri != null) {
                        resolver.openOutputStream(mediaUri)?.use { out ->
                            pdf.writeTo(out)
                        }
                        savedPath = "Downloads/AdmissionTrackerPro/$fileName"
                    }
                }
                pdf.close()

                val shareUri = FileProvider.getUriForFile(
                    context,
                    "${BuildConfig.APPLICATION_ID}.fileprovider",
                    cacheFile
                )
                PdfExportResult(shareUri = shareUri, displayPath = savedPath)
            }
        }

    fun openPdfUri(context: Context, uri: Uri) {
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "Open Notice PDF")
        context.startActivity(chooser)
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val words = text.split(Regex("\\s+"))
        val lines = mutableListOf<String>()
        var current = StringBuilder()
        for (word in words) {
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (paint.measureText(candidate) <= maxWidth) {
                current = StringBuilder(candidate)
            } else {
                if (current.isNotEmpty()) lines += current.toString()
                current = StringBuilder(word)
            }
        }
        if (current.isNotEmpty()) lines += current.toString()
        return lines.ifEmpty { listOf("") }
    }
}
