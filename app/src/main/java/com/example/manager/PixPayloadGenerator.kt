package com.example.manager

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import java.security.MessageDigest
import java.util.Locale

object PixPayloadGenerator {

    const val DEFAULT_PIX_KEY = "prjeanps89@gmail.com"

    /**
     * Generates a valid Brazilian Central Bank EMVCo Static PIX BR Code payload (Copia e Cola)
     * with CRC16-CCITT (0xFFFF / 0x1021) checksum.
     */
    fun generatePixPayload(
        pixKey: String = DEFAULT_PIX_KEY,
        merchantName: String = "GuiaAlerta",
        merchantCity: String = "Brasil",
        amount: Double? = null,
        txId: String = "***"
    ): String {
        val cleanKey = pixKey.trim()
        val cleanName = merchantName.trim().take(25).ifBlank { "GuiaAlerta" }
        val cleanCity = merchantCity.trim().take(15).ifBlank { "Brasil" }
        val cleanTxId = txId.trim().take(25).ifBlank { "***" }

        val guiField = emvField("00", "br.gov.bcb.pix")
        val keyField = emvField("01", cleanKey)
        val merchantAccountInfo = emvField("26", guiField + keyField)

        val additionalData = emvField("62", emvField("05", cleanTxId))

        val sb = StringBuilder()
        sb.append(emvField("00", "01")) // Payload Format Indicator
        sb.append(merchantAccountInfo)   // Merchant Account Info (PIX)
        sb.append(emvField("52", "0000")) // Merchant Category Code
        sb.append(emvField("53", "986"))  // Currency: BRL (986)

        if (amount != null && amount > 0.0) {
            val formattedAmount = String.format(Locale.US, "%.2f", amount)
            sb.append(emvField("54", formattedAmount))
        }

        sb.append(emvField("58", "BR")) // Country Code
        sb.append(emvField("59", cleanName))
        sb.append(emvField("60", cleanCity))
        sb.append(additionalData)
        sb.append("6304") // CRC16 header

        val payloadWithoutCrc = sb.toString()
        val crc = computeCrc16Ccitt(payloadWithoutCrc)
        return payloadWithoutCrc + crc
    }

    private fun emvField(id: String, value: String): String {
        val lengthStr = String.format(Locale.US, "%02d", value.length)
        return "$id$lengthStr$value"
    }

    fun computeCrc16Ccitt(input: String): String {
        var crc = 0xFFFF
        val polynomial = 0x1021
        val bytes = input.toByteArray(Charsets.UTF_8)

        for (b in bytes) {
            for (i in 0 until 8) {
                val bit = (b.toInt() shr (7 - i) and 1) == 1
                val c15 = (crc shr 15 and 1) == 1
                crc = crc shl 1
                if (c15 xor bit) {
                    crc = crc xor polynomial
                }
            }
        }
        crc = crc and 0xFFFF
        return String.format(Locale.US, "%04X", crc)
    }

    fun generateQrCodeBitmap(content: String, sizePx: Int = 512): Bitmap? {
        return try {
            val hints = mapOf(
                EncodeHintType.MARGIN to 2,
                EncodeHintType.CHARACTER_SET to "UTF-8"
            )
            val bitMatrix = QRCodeWriter().encode(
                content,
                BarcodeFormat.QR_CODE,
                sizePx,
                sizePx,
                hints
            )
            val width = bitMatrix.width
            val height = bitMatrix.height
            val pixels = IntArray(width * height)
            for (y in 0 until height) {
                val offset = y * width
                for (x in 0 until width) {
                    pixels[offset + x] = if (bitMatrix[x, y]) Color.BLACK else Color.WHITE
                }
            }
            Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
                setPixels(pixels, 0, width, 0, 0, width, height)
            }
        } catch (_: Exception) {
            null
        }
    }

    fun hashAccessPin(userId: String, pin: String): String {
        if (pin.isBlank()) return ""
        val salted = "guiaalerta_v1:$userId:${pin.trim()}"
        val digest = MessageDigest.getInstance("SHA-256").digest(salted.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
