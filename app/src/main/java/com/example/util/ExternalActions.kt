package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import com.example.data.WHATSAPP_NUMBER
import com.google.firebase.Timestamp
import java.io.OutputStream
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun openUrl(context: Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "Could not open link on this device.", Toast.LENGTH_SHORT).show()
    }
}

fun openWhatsApp(context: Context, message: String, phoneDigits: String = WHATSAPP_NUMBER) {
    val cleanPhone = if (phoneDigits.length == 10) "91$phoneDigits" else phoneDigits
    val encoded = URLEncoder.encode(message, "UTF-8")
    openUrl(context, "https://wa.me/$cleanPhone?text=$encoded")
}

fun formatIndianDate(timestamp: Timestamp?): String {
    val date = timestamp?.toDate() ?: return "Just now"
    return SimpleDateFormat("d MMMM yyyy", Locale("en", "IN")).format(date)
}

fun formatDateTime(timestamp: Timestamp?): String {
    val date = timestamp?.toDate() ?: return "Just now"
    return SimpleDateFormat("d MMM yyyy, h:mm a", Locale("en", "IN")).format(date)
}

fun saveCertificateToGallery(
    context: Context,
    studentName: String,
    classNumber: Int,
    quizTitle: String,
    score: Int,
    total: Int,
    percent: Int
): Boolean {
    return try {
        val width = 1200
        val height = 850
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Cream background matching HTML certificate
        canvas.drawColor(Color.parseColor("#FFFDF5"))

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B8860B")
            style = Paint.Style.STROKE
            strokeWidth = 14f
        }
        canvas.drawRect(30f, 30f, width - 30f, height - 30f, borderPaint)
        borderPaint.strokeWidth = 3f
        canvas.drawRect(52f, 52f, width - 52f, height - 52f, borderPaint)

        fun drawCentered(
            text: String,
            y: Float,
            size: Float,
            hexColor: String,
            bold: Boolean = false
        ) {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor(hexColor)
                textSize = size
                textAlign = Paint.Align.CENTER
                typeface = Typeface.create(
                    Typeface.SERIF,
                    if (bold) Typeface.BOLD else Typeface.NORMAL
                )
            }
            // Gently shrink font if line is wider than safe interior
            val maxW = width - 160f
            val measured = paint.measureText(text)
            if (measured > maxW && measured > 0f) {
                paint.textSize = size * (maxW / measured)
            }
            canvas.drawText(text, width / 2f, y, paint)
        }

        val today = SimpleDateFormat("d MMMM yyyy", Locale("en", "IN")).format(Date())
        val certHeading = if (percent >= 90) "Certificate of Achievement" else "Certificate of Participation"

        drawCentered("ICT with Ranjeet Sir", 140f, 40f, "#14213D", bold = true)
        drawCentered(certHeading, 230f, 58f, "#8A6508", bold = true)
        drawCentered("This certifies that", 305f, 30f, "#14213D")
        drawCentered(studentName.trim(), 390f, 64f, "#14213D", bold = true)

        // Subtle gold underline under name
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#B8860B")
            strokeWidth = 3f
        }
        canvas.drawLine(220f, 412f, width - 220f, 412f, linePaint)

        drawCentered("completed the Class $classNumber quiz", 468f, 30f, "#14213D")
        drawCentered(quizTitle, 524f, 40f, "#14213D", bold = true)
        drawCentered("Score: $score out of $total ($percent%)", 590f, 34f, "#14213D")
        drawCentered("Date: $today", 648f, 28f, "#14213D")
        drawCentered("Ranjeet Sir", 722f, 38f, "#14213D", bold = true)
        drawCentered("Practice quiz certificate. Not issued by CBSE.", 776f, 22f, "#55617A")

        val fileName = "ICT-certificate-${System.currentTimeMillis()}.png"
        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/ICTwithRanjeetSir")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            ?: return false
        val stream: OutputStream = resolver.openOutputStream(uri) ?: return false
        stream.use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            contentValues.clear()
            contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, contentValues, null, null)
        }
        true
    } catch (_: Exception) {
        false
    }
}
