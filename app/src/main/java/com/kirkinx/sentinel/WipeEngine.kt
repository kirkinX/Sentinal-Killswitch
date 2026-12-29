package com.kirkinx.sentinel

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import java.security.MessageDigest

class WipeEngine(private val context: Context) {

    companion object {
        // SEGURO DE PRUEBAS: Cambiar a 'false' SOLO en un teléfono desechable de pruebas
        const val DRY_RUN = false
        private const val PREFS_NAME = "sentinel_secure_prefs"
        private const val KEY_PIN_HASH = "panic_pin_hash"
    }

    private val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
    private val adminComponent = ComponentName(context, AdminReceiver::class.java)
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private var firstAttemptMatched = false

    fun isAdminActive(): Boolean = dpm.isAdminActive(adminComponent)

    fun setPanicPin(rawPin: String) {
        val hash = sha256(rawPin)
        prefs.edit().putString(KEY_PIN_HASH, hash).apply()
        firstAttemptMatched = false
    }

    fun hasConfiguredPin(): Boolean = prefs.contains(KEY_PIN_HASH)

    /**
     * Evalúa el PIN ingresado. Requiere que coincida DOS veces seguidas.
     */
    fun evaluateInput(inputPin: String): WipeStatus {
        val savedHash = prefs.getString(KEY_PIN_HASH, null) ?: return WipeStatus.NOT_CONFIGURED
        val inputHash = sha256(inputPin)

        if (inputHash != savedHash) {
            firstAttemptMatched = false
            return WipeStatus.INVALID_PIN
        }

        if (!firstAttemptMatched) {
            firstAttemptMatched = true
            return WipeStatus.FIRST_MATCH_CONFIRMED
        }

        // Segunda coincidencia consecutiva: Ejecutar protocolo
        firstAttemptMatched = false
        return executeWipeProtocol()
    }

    private fun executeWipeProtocol(): WipeStatus {
        if (!isAdminActive()) {
            return WipeStatus.ERROR_NO_ADMIN
        }

        return if (DRY_RUN) {
            WipeStatus.SIMULATED_WIPE_TRIGGERED
        } else {
            // Destrucción criptográfica inmediata
            dpm.wipeData(DevicePolicyManager.WIPE_EXTERNAL_STORAGE)
            WipeStatus.REAL_WIPE_TRIGGERED
        }
    }

    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    enum class WipeStatus {
        NOT_CONFIGURED,
        INVALID_PIN,
        FIRST_MATCH_CONFIRMED,
        ERROR_NO_ADMIN,
        SIMULATED_WIPE_TRIGGERED,
        REAL_WIPE_TRIGGERED
    }
}
