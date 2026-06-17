package com.example.data

import android.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

object CryptoHelper {
    // 16-byte secure salt key for S-Cals AES Encryption
    private const val ALGORITHM = "AES/CBC/PKCS5Padding"
    private val KEY = byteArrayOf(
        0x53, 0x2D, 0x43, 0x61, 0x6C, 0x73, 0x5F, 0x53, // S-Cals_S
        0x65, 0x63, 0x75, 0x72, 0x65, 0x4B, 0x65, 0x79  // ecureKey
    )
    private val IV = byteArrayOf(
        0x41, 0x6E, 0x64, 0x72, 0x6F, 0x69, 0x64, 0x5F, // Android_
        0x4F, 0x4D, 0x45, 0x47, 0x41, 0x5f, 0x49, 0x56  // OMEGA_IV
    )

    private val secretKeySpec = SecretKeySpec(KEY, "AES")
    private val ivParameterSpec = IvParameterSpec(IV)

    fun encrypt(plainText: String): String {
        return try {
            val cipher = Cipher.getInstance(ALGORITHM)
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, ivParameterSpec)
            val encryptedBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
            Base64.encodeToString(encryptedBytes, Base64.DEFAULT).trim()
        } catch (e: Exception) {
            plainText // Fallback to plain text on error to guarantee app robustness
        }
    }

    fun decrypt(encryptedText: String): String {
        return try {
            val cipher = Cipher.getInstance(ALGORITHM)
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivParameterSpec)
            val decodedBytes = Base64.decode(encryptedText, Base64.DEFAULT)
            String(cipher.doFinal(decodedBytes), Charsets.UTF_8)
        } catch (e: Exception) {
            encryptedText // Fallback on decryption failure
        }
    }
}
