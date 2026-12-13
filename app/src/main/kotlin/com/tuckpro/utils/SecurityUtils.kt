package com.tuckpro.utils

import java.security.MessageDigest

/**
 * Security Utility Functions
 * Handles PIN hashing and verification
 */

/**
 * Hash a PIN using SHA-256
 * @param pin The PIN to hash
 * @return The hashed PIN as hex string
 */
fun hashPin(pin: String): String {
    val messageDigest = MessageDigest.getInstance("SHA-256")
    val hashBytes = messageDigest.digest(pin.toByteArray(Charsets.UTF_8))
    return hashBytes.joinToString("") { "%02x".format(it) }
}

/**
 * Verify a PIN against its hash
 * @param pin The PIN to verify
 * @param hash The stored hash
 * @return True if PIN matches hash, false otherwise
 */
fun verifyPin(pin: String, hash: String): Boolean {
    return hashPin(pin) == hash
}

/**
 * Validate PIN format
 * @param pin The PIN to validate
 * @return True if PIN is valid (4 digits), false otherwise
 */
fun isValidPin(pin: String): Boolean {
    return pin.length == 4 && pin.all { it.isDigit() }
}

/**
 * Validate username format
 * @param username The username to validate
 * @return True if username is valid, false otherwise
 */
fun isValidUsername(username: String): Boolean {
    return username.isNotBlank() && username.length >= 3 && username.length <= 50
}

/**
 * Generate a unique transaction number
 * @return A unique transaction number
 */
fun generateTransactionNumber(): String {
    return "TXN-${System.currentTimeMillis()}"
}

/**
 * Generate a unique reference ID
 * @return A unique reference ID
 */
fun generateReferenceId(): String {
    return "${System.currentTimeMillis()}-${(Math.random() * 10000).toInt()}"
}
