package com.example.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import com.example.data.preferences.QrSourceMode
import com.example.data.preferences.ThemeConfig
import com.example.data.preferences.ThemePreferencesRepository
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import java.io.File
import java.util.Locale

data class VietQrBank(
    val shortName: String,
    val fullName: String,
    val bin: String
)

object VietQrGenerator {

    val supportedBanks = listOf(
        VietQrBank("Vietcombank", "TMCP Ngoại thương Việt Nam", "970436"),
        VietQrBank("Techcombank", "TMCP Kỹ thương Việt Nam", "970407"),
        VietQrBank("MB Bank", "TMCP Quân đội", "970422"),
        VietQrBank("BIDV", "Đầu tư & Phát triển Việt Nam", "970418"),
        VietQrBank("VietinBank", "TMCP Công thương Việt Nam", "970415"),
        VietQrBank("ACB", "TMCP Á Châu", "970416"),
        VietQrBank("VPBank", "TMCP Việt Nam Thịnh Vượng", "970432"),
        VietQrBank("TPBank", "TMCP Tiên Phong", "970423"),
        VietQrBank("Agribank", "NN&PTNT Việt Nam", "970405"),
        VietQrBank("Sacombank", "TMCP Sài Gòn Thương Tín", "970403"),
        VietQrBank("VIB", "TMCP Quốc tế Việt Nam", "970441"),
        VietQrBank("HDBank", "TMCP Phát triển TP.HCM", "970437"),
        VietQrBank("MSB", "TMCP Hàng Hải Việt Nam", "970426"),
        VietQrBank("SHB", "TMCP Sài Gòn - Hà Nội", "970443"),
        VietQrBank("OCB", "TMCP Phương Đông", "970448"),
        VietQrBank("SeABank", "TMCP Đông Nam Á", "970440"),
        VietQrBank("Eximbank", "TMCP Xuất Nhập Khẩu", "970431"),
        VietQrBank("Cake", "Cake by VPBank", "546034"),
        VietQrBank("Timo", "Ngân hàng số Timo", "963388")
    )

    @Volatile
    private var cachedKey: String? = null

    @Volatile
    private var cachedBitmap: Bitmap? = null

    fun bankByBin(bin: String): VietQrBank =
        supportedBanks.firstOrNull { it.bin == bin } ?: supportedBanks.first()

    /**
     * Generates a standard EMVCo / NAPAS VietQR IBFT static QR payload string
     * compatible with all Vietnamese banking & e-wallet apps.
     */
    fun buildVietQrPayload(bankBin: String, accountNumber: String): String {
        val cleanBin = bankBin.filter { it.isDigit() }
        val cleanAccount = accountNumber.trim().replace(" ", "")
        if (cleanBin.length < 6 || cleanAccount.isEmpty()) return ""

        val consumerInfo = tlv("00", cleanBin) + tlv("01", cleanAccount)
        val napasService = tlv("00", "A000000727") +
            tlv("01", consumerInfo) +
            tlv("02", "QRIBFTTA")

        val body = StringBuilder()
            .append(tlv("00", "01")) // Payload Format Indicator
            .append(tlv("01", "11")) // Static QR
            .append(tlv("38", napasService)) // NAPAS VietQR
            .append(tlv("53", "704")) // VND currency
            .append(tlv("58", "VN")) // Country code
            .append("6304")
            .toString()

        val crc = crc16CcittFalse(body.toByteArray(Charsets.UTF_8))
        return body + String.format(Locale.US, "%04X", crc)
    }

    fun generateQrBitmap(content: String, sizePx: Int = 360): Bitmap? {
        if (content.isBlank()) return null
        val cacheKey = "$content|$sizePx"
        if (cacheKey == cachedKey) {
            cachedBitmap?.let { if (!it.isRecycled) return it }
        }
        return runCatching {
            val hints = mapOf(
                EncodeHintType.CHARACTER_SET to "UTF-8",
                EncodeHintType.MARGIN to 1,
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M
            )
            val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
            val pixels = IntArray(sizePx * sizePx)
            for (y in 0 until sizePx) {
                val rowOffset = y * sizePx
                for (x in 0 until sizePx) {
                    pixels[rowOffset + x] = if (matrix.get(x, y)) Color.BLACK else Color.WHITE
                }
            }
            Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888).apply {
                setPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx)
            }.also { bmp ->
                cachedKey = cacheKey
                cachedBitmap = bmp
            }
        }.getOrNull()
    }

    fun resolveQrBitmap(config: ThemeConfig, sizePx: Int = 360): Bitmap? {
        if (!config.showLockscreenQr) return null
        return when (config.qrSourceMode) {
            QrSourceMode.BANK_VIETQR -> {
                val payload = buildVietQrPayload(config.qrBankBin, config.qrBankAccount)
                generateQrBitmap(payload, sizePx)
            }
            QrSourceMode.UPLOADED_IMAGE -> {
                decodeSampledBitmap(config.customQrImagePath, sizePx, sizePx)
            }
        }
    }

    fun resolveQrBitmapFromSnapshot(
        snapshot: ThemePreferencesRepository.ThemeSnapshot,
        sizePx: Int = 360
    ): Bitmap? {
        if (!snapshot.showLockscreenQr) return null
        return when (QrSourceMode.fromId(snapshot.qrSourceModeId)) {
            QrSourceMode.BANK_VIETQR -> {
                val payload = buildVietQrPayload(snapshot.qrBankBin, snapshot.qrBankAccount)
                generateQrBitmap(payload, sizePx)
            }
            QrSourceMode.UPLOADED_IMAGE -> {
                decodeSampledBitmap(snapshot.customQrImagePath, sizePx, sizePx)
            }
        }
    }

    fun decodeSampledBitmap(path: String?, reqWidth: Int, reqHeight: Int): Bitmap? {
        if (path.isNullOrBlank()) return null
        return runCatching {
            val file = File(path)
            if (!file.exists()) return null
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, options)
            var inSampleSize = 1
            if (options.outHeight > reqHeight || options.outWidth > reqWidth) {
                val halfHeight = options.outHeight / 2
                val halfWidth = options.outWidth / 2
                while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                    inSampleSize *= 2
                }
            }
            val decodeOptions = BitmapFactory.Options().apply { this.inSampleSize = inSampleSize }
            BitmapFactory.decodeFile(path, decodeOptions)
        }.getOrNull()
    }

    private fun tlv(id: String, value: String): String {
        val len = value.toByteArray(Charsets.UTF_8).size
        return id + String.format(Locale.US, "%02d", len) + value
    }

    private fun crc16CcittFalse(bytes: ByteArray): Int {
        var crc = 0xFFFF
        for (b in bytes) {
            crc = crc xor ((b.toInt() and 0xFF) shl 8)
            for (i in 0 until 8) {
                crc = if ((crc and 0x8000) != 0) {
                    ((crc shl 1) xor 0x1021) and 0xFFFF
                } else {
                    (crc shl 1) and 0xFFFF
                }
            }
        }
        return crc and 0xFFFF
    }
}
