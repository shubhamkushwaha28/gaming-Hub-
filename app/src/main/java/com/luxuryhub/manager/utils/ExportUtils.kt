package com.luxuryhub.manager.utils

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.core.content.FileProvider
import com.luxuryhub.manager.R
import com.luxuryhub.manager.ShopConfig
import com.luxuryhub.manager.data.Article
import com.luxuryhub.manager.data.Sale
import java.io.File
import java.io.FileOutputStream

object ExportUtils {

    fun generateBillPdf(
        context: Context,
        shopName: String,
        shopType: String,
        shopAddress: String,
        shopPhone: String,
        sale: Sale
    ): File {
        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(420, 620, 1).create()
        val page = pdf.startPage(pageInfo)
        val canvas: Canvas = page.canvas
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Navy Header Banner
        paint.color = Color.parseColor("#1B2A59")
        canvas.drawRect(0f, 0f, 420f, 118f, paint)

        // Draw Shop Logo
        try {
            val rawLogo = BitmapFactory.decodeResource(context.resources, R.drawable.shop_logo)
            if (rawLogo != null) {
                val dest = Rect(20, 18, 96, 94)
                canvas.drawBitmap(rawLogo, null, dest, paint)
            }
        } catch (_: Exception) { }

        // Header Text
        paint.color = Color.parseColor("#E6C57A")
        paint.textSize = 19f
        paint.isFakeBoldText = true
        canvas.drawText(shopName, 112f, 46f, paint)

        paint.color = Color.WHITE
        paint.textSize = 11f
        paint.isFakeBoldText = false
        canvas.drawText(shopType, 112f, 66f, paint)
        canvas.drawText(shopAddress, 112f, 83f, paint)
        canvas.drawText("Phone: $shopPhone", 112f, 100f, paint)

        // Body
        paint.color = Color.BLACK
        paint.textSize = 12f
        paint.isFakeBoldText = true
        canvas.drawText("INVOICE / BILL", 24f, 146f, paint)
        paint.isFakeBoldText = false
        paint.textSize = 11f
        canvas.drawText("Date: ${sale.saleDate}", 280f, 146f, paint)

        paint.color = Color.parseColor("#D4AF37")
        canvas.drawLine(24f, 158f, 396f, 158f, paint)

        paint.color = Color.BLACK
        canvas.drawText("Customer: ${sale.customerName.ifBlank { "Walk-in Customer" }}", 24f, 182f, paint)
        canvas.drawText("Mobile: ${sale.customerNumber}", 24f, 200f, paint)
        canvas.drawText("Address: ${sale.customerAddress}", 24f, 218f, paint)
        canvas.drawText("Payment Mode: ${sale.paymentMode}", 24f, 236f, paint)

        paint.color = Color.parseColor("#E5E0D5")
        canvas.drawLine(24f, 252f, 396f, 252f, paint)

        val finalTotal = sale.sellingAmount - sale.discount
        paint.color = Color.BLACK
        paint.isFakeBoldText = true
        canvas.drawText("Article Details", 24f, 278f, paint)
        paint.isFakeBoldText = false
        canvas.drawText("Article #: ${sale.articleNumber}", 24f, 302f, paint)
        canvas.drawText("Item: ${sale.articleName}", 24f, 322f, paint)
        canvas.drawText("Price: ${ShopConfig.CURRENCY}${"%.2f".format(sale.sellingAmount)}", 24f, 342f, paint)
        canvas.drawText("Discount: -${ShopConfig.CURRENCY}${"%.2f".format(sale.discount)}", 24f, 362f, paint)

        // Total box
        paint.color = Color.parseColor("#F5EFE2")
        canvas.drawRect(24f, 384f, 396f, 424f, paint)
        paint.color = Color.parseColor("#1B2A59")
        paint.isFakeBoldText = true
        paint.textSize = 15f
        canvas.drawText("Total Payable: ${ShopConfig.CURRENCY}${"%.2f".format(finalTotal)}", 36f, 410f, paint)

        // Footer greeting
        paint.color = Color.DKGRAY
        paint.isFakeBoldText = false
        paint.textSize = 11f
        canvas.drawText("Thank you for shopping at $shopName!", 24f, 470f, paint)
        canvas.drawText("We look forward to welcoming you again.", 24f, 488f, paint)

        pdf.finishPage(page)
        val file = File(context.cacheDir, "Bill_${sale.articleNumber.ifBlank { "item" }}.pdf")
        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()
        return file
    }

    fun openPdfPreview(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Bill PDF saved: ${file.name}", Toast.LENGTH_LONG).show()
        }
    }

    fun shareBillOnWhatsApp(context: Context, file: File, shopName: String, sale: Sale) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val finalTotal = "%.2f".format(sale.sellingAmount - sale.discount)
        val greetingName = sale.customerName.ifBlank { "Valued Customer" }
        val greetingMessage = buildString {
            appendLine("Namaste $greetingName,")
            appendLine()
            appendLine("Thank you for shopping with *$shopName*!")
            appendLine("Please find your purchase bill attached as a PDF.")
            appendLine()
            appendLine("Item: ${sale.articleName} (${sale.articleNumber})")
            appendLine("Total Payable: ${ShopConfig.CURRENCY}$finalTotal")
            appendLine("Payment Mode: ${sale.paymentMode}")
            appendLine()
            append("Warm regards, $shopName")
        }

        val cleanPhone = sale.customerNumber.replace(Regex("[^0-9]"), "")
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, greetingMessage)
            if (cleanPhone.isNotEmpty()) {
                putExtra("jid", "91${cleanPhone.takeLast(10)}@s.whatsapp.net")
            }
            setPackage("com.whatsapp")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            intent.setPackage(null)
            context.startActivity(Intent.createChooser(intent, "Share Bill PDF on WhatsApp"))
        }
    }

    fun exportCsv(context: Context, shopName: String, articles: List<Article>, sales: List<Sale>) {
        val file = File(context.cacheDir, "${shopName.replace(" ", "_")}_Stock_Report.csv")
        file.printWriter().use { out ->
            out.println("Type,Article Number,Article Name,Category,Purity/Weight,Amount/Price,Qty/Discount,Profit/Loss,Payment Mode,Party,Phone,Date")
            articles.forEach {
                out.println("STOCK,${it.articleNumber},${it.articleName},${it.category},${it.purityOrWeight},${it.purchasedAmount},${it.quantity},0,,${it.purchasedFrom},,${it.purchasedDate}")
            }
            sales.forEach {
                out.println("SALE,${it.articleNumber},${it.articleName},,,${it.sellingAmount},${it.discount},${it.profitOrLoss},${it.paymentMode},${it.customerName},${it.customerNumber},${it.saleDate}")
            }
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share Excel/CSV Report"))
    }
}
