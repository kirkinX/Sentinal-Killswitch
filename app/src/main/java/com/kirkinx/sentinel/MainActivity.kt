package com.kirkinx.sentinel

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var wipeEngine: WipeEngine
    private lateinit var statusText: TextView
    private lateinit var pinInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        wipeEngine = WipeEngine(this)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(64, 96, 64, 64)
        }

        val modeBanner = TextView(this).apply {
            text = if (WipeEngine.DRY_RUN) {
                "MODO SIMULACIÓN ACTIVO (SEGURO)"
            } else {
                "PELIGRO: BORRADO REAL ACTIVO"
            }
            setTextColor(if (WipeEngine.DRY_RUN) Color.parseColor("#2E7D32") else Color.RED)
            textSize = 14f
        }

        statusText = TextView(this).apply {
            text = "Estado: Esperando configuración"
            textSize = 18f
            setPadding(0, 32, 0, 32)
        }

        pinInput = EditText(this).apply {
            hint = "Ingresa tu PIN (mín. 4 dígitos)"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                    android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD
        }

        val btnSavePin = Button(this).apply {
            text = "1. Guardar / Cambiar PIN Secreto"
            setOnClickListener {
                val pin = pinInput.text.toString()
                if (pin.length >= 4) {
                    wipeEngine.setPanicPin(pin)
                    pinInput.text.clear()
                    statusText.setTextColor(Color.DKGRAY)
                    statusText.text = "PIN guardado (Hash SHA-256). Ahora activa el permiso."
                } else {
                    statusText.text = "El PIN debe tener al menos 4 dígitos."
                }
            }
        }

        val btnGrantAdmin = Button(this).apply {
            text = "2. Activar Permiso de Administrador"
            setOnClickListener { requestAdminPrivileges() }
        }

        val btnTrigger = Button(this).apply {
            text = "3. Ejecutar / Verificar Código"
            setOnClickListener {
                val attempt = pinInput.text.toString()
                pinInput.text.clear()
                handleEvaluation(wipeEngine.evaluateInput(attempt))
            }
        }

        layout.addView(modeBanner)
        layout.addView(statusText)
        layout.addView(pinInput)
        layout.addView(btnSavePin)
        layout.addView(btnGrantAdmin)
        layout.addView(btnTrigger)

        setContentView(layout)
    }

    private fun requestAdminPrivileges() {
        val adminComponent = ComponentName(this, AdminReceiver::class.java)
        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent)
            putExtra(
                DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                "Necesario para ejecutar la destrucción criptográfica en caso de emergencia."
            )
        }
        startActivity(intent)
    }

    private fun handleEvaluation(status: WipeEngine.WipeStatus) {
        when (status) {
            WipeEngine.WipeStatus.NOT_CONFIGURED ->
                statusText.text = "Primero configura un PIN con el botón 1."
            WipeEngine.WipeStatus.INVALID_PIN -> {
                statusText.setTextColor(Color.DKGRAY)
                statusText.text = "Código incorrecto. Contador reiniciado."
            }
            WipeEngine.WipeStatus.FIRST_MATCH_CONFIRMED -> {
                statusText.setTextColor(Color.parseColor("#EF6C00"))
                statusText.text = "1/2 Confirmado. Ingresa el PIN de nuevo para ejecutar."
            }
            WipeEngine.WipeStatus.ERROR_NO_ADMIN ->
                statusText.text = "Error: Primero activa el permiso con el botón 2."
            WipeEngine.WipeStatus.SIMULATED_WIPE_TRIGGERED -> {
                statusText.setTextColor(Color.RED)
                statusText.text = "[SIMULACIÓN] ¡PROTOCOLO DE BORRADO EJECUTADO!"
            }
            WipeEngine.WipeStatus.REAL_WIPE_TRIGGERED ->
                statusText.text = "Destruyendo llaves criptográficas..."
        }
    }
}
