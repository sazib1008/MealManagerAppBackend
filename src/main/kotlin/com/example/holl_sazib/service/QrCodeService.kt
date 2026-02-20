package com.example.holl_sazib.service

import com.google.zxing.BarcodeFormat
import com.google.zxing.client.j2se.MatrixToImageWriter
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.io.ByteArrayOutputStream
import java.time.LocalDate
import java.util.*
import javax.crypto.SecretKey

@Service
class QrCodeService(
    @Value("\${app.jwt.secret}") private val jwtSecret: String
) {
    private val key: SecretKey = Keys.hmacShaKeyFor(jwtSecret.toByteArray())
    private val qrWriter = QRCodeWriter()
    private val qrTokenExpirationMs = 5 * 60 * 1000L // 5 minutes

    fun generateMealQrCode(studentId: UUID, date: LocalDate): ByteArray {
        val token = buildQrToken(studentId, date)
        val bitMatrix: BitMatrix = qrWriter.encode(token, BarcodeFormat.QR_CODE, 200, 200)
        ByteArrayOutputStream().use { baos ->
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", baos)
            return baos.toByteArray()
        }
    }

    fun validateQrToken(token: String): QrPayload {
        val claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).payload
        val studentId = UUID.fromString(claims["studentId"] as String)
        val date = LocalDate.parse(claims["date"] as String)
        return QrPayload(studentId, date)
    }

    private fun buildQrToken(studentId: UUID, date: LocalDate): String {
        return Jwts.builder()
            .claim("studentId", studentId.toString())
            .claim("date", date.toString())
            .issuedAt(Date())
            .expiration(Date(System.currentTimeMillis() + qrTokenExpirationMs))
            .signWith(key)
            .compact()
    }
}

data class QrPayload(val studentId: UUID, val date: LocalDate)
