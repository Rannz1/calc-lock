package com.calc.simple

import java.security.MessageDigest

object Codes {
    // SHA-256 dari "000" — dihitung di Termux: echo -n 000 | sha256sum
    private const val PIN_HASH = "2ac9a6746aca543af8dff39894cfe8173afba21eb01c6fae33d52947222855ef"

    fun check(input: String): Boolean {
        val md = MessageDigest.getInstance("SHA-256")
        val h = md.digest(input.toByteArray()).joinToString("") { "%02x".format(it) }
        return h == PIN_HASH
    }
}
