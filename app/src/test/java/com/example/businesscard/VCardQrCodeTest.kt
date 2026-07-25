package com.example.businesscard

import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.EncodeHintType
import com.google.zxing.LuminanceSource
import com.google.zxing.MultiFormatReader
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private class MatrixLuminanceSource(
    private val pixels: ByteArray,
    width: Int,
    height: Int
) : LuminanceSource(width, height) {
    override fun getRow(y: Int, row: ByteArray?): ByteArray {
        val target = if (row != null && row.size >= width) row else ByteArray(width)
        System.arraycopy(pixels, y * width, target, 0, width)
        return target
    }

    override fun getMatrix(): ByteArray = pixels
}

class VCardQrCodeTest {

    private val vCard = buildVCard(
        fullName = "Kennedy Silva",
        role = "Junior Fullstack Developer",
        email = "kennedysilva2k22@gmail.com",
        linkedInUrl = "linkedin.com/in/kennedy-silva-dev",
        portfolioUrl = "portfolio-kennedy-silva.vercel.app"
    )

    @Test
    fun vCardHasNoPhoneNumber() {
        assertTrue(vCard.lineSequence().none { it.startsWith("TEL") })
    }

    @Test
    fun vCardStartsAndEndsWithTheRightLines() {
        assertTrue(vCard.startsWith("BEGIN:VCARD\r\nVERSION:3.0\r\n"))
        assertTrue(vCard.endsWith("END:VCARD"))
    }

    @Test
    fun qrCodeDecodesBackToTheSameVCard() {
        val size = 640
        val matrix = QRCodeWriter().encode(
            vCard,
            BarcodeFormat.QR_CODE,
            size,
            size,
            mapOf(
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.L,
                EncodeHintType.MARGIN to 2,
                EncodeHintType.CHARACTER_SET to "UTF-8"
            )
        )

        val pixels = ByteArray(matrix.width * matrix.height)
        for (y in 0 until matrix.height) {
            for (x in 0 until matrix.width) {
                pixels[y * matrix.width + x] = if (matrix[x, y]) 0 else 255.toByte()
            }
        }

        val source = MatrixLuminanceSource(pixels, matrix.width, matrix.height)
        val decoded = MultiFormatReader().decode(BinaryBitmap(HybridBinarizer(source)))

        assertEquals(vCard, decoded.text)
    }
}
