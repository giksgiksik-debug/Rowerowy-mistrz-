package pl.rowerowymistrz.app.ui.home

import android.content.Context
import android.graphics.*
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.*
import pl.rowerowymistrz.app.R
import pl.rowerowymistrz.app.domain.progress.Diploma
import java.time.format.DateTimeFormatter
import java.io.ByteArrayOutputStream

internal const val NOTICE = "Certyfikat ukończenia kursu w aplikacji Rowerowy Mistrz. Nie jest kartą rowerową ani dokumentem uprawniającym do jazdy."

internal fun cleanName(input: String): String = input.filter {
    it.isLetterOrDigit() || it in " .-'’" || it.category == CharCategory.NON_SPACING_MARK
}.take(36).trim().replace(Regex(" +"), " ").takeIf { value -> value.any(Char::isLetterOrDigit) }.orEmpty()

internal class Certificate(context: Context, private val diploma: Diploma, private val name: String) {
    init { require(name.isNotEmpty() && name == cleanName(name)) }

    private val bike = BitmapFactory.decodeResource(context.resources, R.drawable.module_garage)
    private val trophy = BitmapFactory.decodeResource(context.resources, R.drawable.celebration_trophy_3d)
    private val ink = 0xff133749.toInt()
    private val pine = 0xff00564e.toInt()
    private val mint = 0xffcff2e4.toInt()
    private val gold = 0xffffce59.toInt()

    fun draw(c: Canvas) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        fun panel(x: Float,y: Float,r: Float,b: Float,color: Int) {
            p.color = color
            c.drawRoundRect(x,y,r,b,22f,22f,p)
        }
        fun label(value: String,y: Float,size: Float,color: Int=ink,max: Float=710f) {
            p.typeface = Typeface.create("sans-serif", if (size >= 15) Typeface.BOLD else Typeface.NORMAL)
            p.textAlign = Paint.Align.CENTER
            p.textSize = size
            p.textSize = minOf(size,size*max / p.measureText(value))
            p.color = color
            c.drawText(value,421f,y,p)
        }
        p.color = Color.WHITE
        c.drawRect(0f,0f,842f,595f,p)
        panel(24f,24f,818f,571f,pine)
        panel(29f,29f,813f,566f,gold)
        panel(32f,32f,810f,563f,Color.WHITE)
        panel(50f,50f,792f,178f,0xfffcf1cd.toInt())
        panel(50f,319f,792f,478f,mint)
        p.color = ink
        c.drawBitmap(trophy,null,RectF(58f,54f,178f,174f),p)
        c.drawBitmap(trophy,null,RectF(664f,54f,784f,174f),p)
        label("ROWEROWY MISTRZ",94f,18f,pine)
        label("Certyfikat ukończenia",144f,39f,pine,470f)
        label("TRASA WYZWAŃ    •    6 ROZDZIAŁÓW",212f,16f,pine)
        label(name,267f,48f,ink,675f)
        label("Za wiedzę, wytrwałość i troskę o bezpieczeństwo na drodze",298f,16f,pine)
        c.drawBitmap(bike,null,RectF(326f,304f,516f,494f),p)
        for (x in listOf(186f,656f)) {
            c.save()
            c.translate(x-421,0f)
            panel(325f,345f,517f,454f,Color.WHITE)
            label(if (x < 421) "UKOŃCZONE ETAPY" else "EGZAMIN FINAŁOWY",381f,15f,pine)
            label(if (x < 421) "20 / 20" else "${diploma.stars} / 3 ★",427f,32f)
            c.restore()
        }
        label("Data wydania  •  " + diploma.date.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")),507f,16f,pine)
        label(NOTICE.substringBefore(". ") + ".",531f,13f)
        label(NOTICE.substringAfter(". "),548f,13f)
    }

    // One 216 dpi image on A4. Names use Android's font fallback, independent
    // of the fonts installed on the printer. No personal data in PDF metadata.
    fun pdf(): ByteArray {
        val page = Bitmap.createBitmap(2526,1785,Bitmap.Config.ARGB_8888)
        val jpeg = ByteArrayOutputStream()
        try {
            val canvas = Canvas(page)
            canvas.scale(3f,3f)
            draw(canvas)
            check(page.compress(Bitmap.CompressFormat.JPEG,96,jpeg))
        } finally { page.recycle() }
        val out = ByteArrayOutputStream()
        val offsets = mutableListOf<Int>()
        fun emit(s: String) = out.write(s.toByteArray(Charsets.US_ASCII))
        fun obj(fields: String, stream: ByteArrayOutputStream? = null) {
            offsets.add(out.size())
            emit("${offsets.size} 0 obj\n<< $fields")
            if (stream == null) emit(" >>\n") else {
                emit(" /Length ${stream.size()} >>\nstream\n")
                stream.writeTo(out)
                emit("\nendstream\n")
            }
            emit("endobj\n")
        }
        emit("%PDF-1.4\n")
        out.write(byteArrayOf(37,-1,-1,-1,-1,10))
        obj("/Type /Catalog /Pages 2 0 R")
        obj("/Type /Pages /Kids [3 0 R] /Count 1")
        obj("/Type /Page /Parent 2 0 R /MediaBox [0 0 842 595] /Resources << /XObject << /Art 4 0 R >> >> /Contents 5 0 R")
        obj("/Type /XObject /Subtype /Image /ColorSpace /DeviceRGB /Width 2526 /Height 1785 /BitsPerComponent 8 /Filter /DCTDecode",jpeg)
        obj("",ByteArrayOutputStream().apply { write("q 842 0 0 595 0 0 cm /Art Do Q".encodeToByteArray()) })
        val xref = out.size()
        emit("xref\n0 6\n0000000000 65535 f \n")
        offsets.forEach { emit(it.toString().padStart(10,'0') + " 00000 n \n") }
        emit("trailer\n<< /Size 6 /Root 1 0 R >>\nstartxref\n$xref\n%%EOF\n")
        return out.toByteArray()
    }
}

internal class DiplomaPrint(private val pdf: ByteArray) : PrintDocumentAdapter() {
    override fun onLayout(old: PrintAttributes?, attributes: PrintAttributes, signal: CancellationSignal,
                          callback: LayoutResultCallback, extras: Bundle?) {
        if (signal.isCanceled) return callback.onLayoutCancelled()
        callback.onLayoutFinished(PrintDocumentInfo.Builder("Rowerowy-Mistrz.pdf")
            .setPageCount(1).setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT).build(), old != attributes)
    }

    override fun onWrite(pages: Array<out PageRange>, destination: ParcelFileDescriptor,
                         signal: CancellationSignal, callback: WriteResultCallback) {
        Thread {
            val requested = pages.any { it.start == 0 }
            try {
                ParcelFileDescriptor.AutoCloseOutputStream(destination).use {
                    if (requested && !signal.isCanceled) it.write(pdf)
                }
                if (signal.isCanceled) callback.onWriteCancelled()
                else callback.onWriteFinished(if (requested) arrayOf(PageRange(0,0)) else emptyArray())
            } catch (_: java.io.IOException) {
                if (signal.isCanceled) callback.onWriteCancelled() else callback.onWriteFailed("Nie udało się wydrukować.")
            }
        }.start()
    }
}
