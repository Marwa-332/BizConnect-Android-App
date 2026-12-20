// Shared file · Owner: Almaha Alwadie (ask her before changing)
package com.bizconnect.data.local

import java.security.MessageDigest

/**
 * Passwords are never stored as plain text: the user table keeps a SHA-256 hash.
 * (Fine for a course project; a real app would use a slow hash with a per-user salt, e.g. PBKDF2.)
 */
object PasswordHasher {
    private const val PEPPER = "bizconnect:"

    fun hash(password: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest((PEPPER + password).toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

    fun matches(password: String, storedHash: String): Boolean = hash(password) == storedHash
}
