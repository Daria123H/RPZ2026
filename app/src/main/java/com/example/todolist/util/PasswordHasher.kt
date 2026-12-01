package com.example.todolist.util

import java.security.MessageDigest
import java.security.SecureRandom

/** Хешування паролів: SHA-256 з випадковою сіллю. Формат: "сіль:хеш" (hex). */
object PasswordHasher {

    fun hash(password: String): String {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        return toHex(salt) + ":" + toHex(digest(salt, password))
    }

    fun verify(password: String, stored: String): Boolean {
        val parts = stored.split(":")
        if (parts.size != 2) return false
        val salt = fromHex(parts[0])
        val expected = fromHex(parts[1])
        return MessageDigest.isEqual(digest(salt, password), expected)
    }

    private fun digest(salt: ByteArray, password: String): ByteArray {
        val md = MessageDigest.getInstance("SHA-256")
        md.update(salt)
        return md.digest(password.toByteArray(Charsets.UTF_8))
    }

    private fun toHex(bytes: ByteArray): String =
        bytes.joinToString("") { "%02x".format(it) }

    private fun fromHex(hex: String): ByteArray =
        ByteArray(hex.length / 2) { i ->
            hex.substring(2 * i, 2 * i + 2).toInt(16).toByte()
        }
}
