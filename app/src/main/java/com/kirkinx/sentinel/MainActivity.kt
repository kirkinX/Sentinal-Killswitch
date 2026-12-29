package com.kirkinx.sentinel

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.DecimalFormat

class MainActivity : AppCompatActivity() {

    private lateinit var wipeEngine: WipeEngine
    private var statusDot: View? = null
    private var statusLabel: TextView? = null
    private var onboardingChecked = false

    // Estado de la Calculadora
    private var calcExpression: String = ""
    private var calcHistoryView: TextView? = null
    private var calcInputView: TextView? = null
    private var calcPreviewView: TextView? = null
    private val numberFormat = DecimalFormat("#,##0.########")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        wipeEngine = WipeEngine(this)

        if (BuildConfig.IS_CALCULATOR) {
            window.statusBarColor = Color.parseColor("#000000")
            setContentView(buildCalculatorLayout())
        } else {
            window.statusBarColor = Color.parseColor("#121316")
            setContentView(buildDirectLayout())
        }
    }

    override fun onResume() {
        super.onResume()
        if (!BuildConfig.IS_CALCULATOR) {
            updateStatusBadge()
        }
        if (!onboardingChecked) {
            onboardingChecked = true
            runOnboardingIfNeeded()
        }
    }

    // =========================================================================
    // INTERFAZ 1: VERSIÓN DIRECTA (SENTINEL)
    // =========================================================================
    private fun buildDirectLayout(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121316"))
            setPadding(24.dp(), 20.dp(), 24.dp(), 32.dp())
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val title = TextView(this).apply {
            text = "Sentinel"
            setTextColor(Color.parseColor("#F1F3F5"))
            textSize = 22f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val settingsBtn = TextView(this).apply {
            text = "⚙"
            setTextColor(Color.parseColor("#9AA0A6"))
            textSize = 24f
            setPadding(12.dp(), 4.dp(), 4.dp(), 4.dp())
            setOnClickListener { showSettingsMenu() }
        }

        header.addView(title)
        header.addView(settingsBtn)
        root.addView(header)

        val badgeContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(16.dp(), 8.dp(), 18.dp(), 8.dp())
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 50.dp().toFloat()
                setColor(Color.parseColor("#1E2229"))
                setStroke(1.dp(), Color.parseColor("#2E3440"))
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                topMargin = 28.dp()
            }
            setOnClickListener { runOnboardingIfNeeded() }
        }

        statusDot = View(this).apply {
            layoutParams = LinearLayout.LayoutParams(9.dp(), 9.dp()).apply {
                marginEnd = 10.dp()
            }
        }

        statusLabel = TextView(this).apply {
            textSize = 14f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
        }

        badgeContainer.addView(statusDot)
        badgeContainer.addView(statusLabel)
        root.addView(badgeContainer)

        val centerArea = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        val outerRing = FrameLayout(this).apply {
            val size = 236.dp()
            layoutParams = LinearLayout.LayoutParams(size, size)
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.TRANSPARENT)
                setStroke(3.dp(), Color.parseColor("#FF9800"))
            }
            setPadding(14.dp(), 14.dp(), 14.dp(), 14.dp())
        }

        val innerCircle = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#21252D"))
                setStroke(1.dp(), Color.parseColor("#343B47"))
            }
            isClickable = true
            isFocusable = true
            setOnClickListener { handleEmergencyButtonClick() }
        }

        val shieldIcon = ShieldPowerView(this).apply {
            layoutParams = LinearLayout.LayoutParams(62.dp(), 62.dp()).apply {
                bottomMargin = 14.dp()
            }
        }

        val emergencyText = TextView(this).apply {
            text = "EMERGENCIA"
            setTextColor(Color.parseColor("#F1F3F5"))
            textSize = 18f
            letterSpacing = 0.12f
            gravity = Gravity.CENTER
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        innerCircle.addView(shieldIcon)
        innerCircle.addView(emergencyText)
        outerRing.addView(innerCircle)
        centerArea.addView(outerRing)

        val helperText = TextView(this).apply {
            text = "Toca para ingresar código de seguridad"
            setTextColor(Color.parseColor("#9AA0A6"))
            textSize = 14f
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 32.dp() }
        }

        val subBadge = TextView(this).apply {
            text = if (WipeEngine.DRY_RUN) {
                "Modo simulación seguro • Doble confirmación"
            } else {
                "Doble confirmación requerida"
            }
            setTextColor(Color.parseColor("#8A9099"))
            textSize = 12f
            setPadding(16.dp(), 6.dp(), 16.dp(), 6.dp())
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 20.dp().toFloat()
                setColor(Color.parseColor("#1B1E24"))
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 12.dp() }
        }

        centerArea.addView(helperText)
        centerArea.addView(subBadge)
        root.addView(centerArea)

        return root
    }

    // =========================================================================
    // INTERFAZ 2: VERSIÓN CALCULADORA (MODO SIGILO)
    // =========================================================================
    private fun buildCalculatorLayout(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#000000"))
            setPadding(16.dp(), 16.dp(), 16.dp(), 20.dp())
        }

        // Barra superior discreta
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        val calcTitle = TextView(this).apply {
            text = "Calculadora"
            setTextColor(Color.parseColor("#FFFFFF"))
            textSize = 20f
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val menuDots = TextView(this).apply {
            text = "⋮"
            setTextColor(Color.parseColor("#CCCCCC"))
            textSize = 24f
            setPadding(16.dp(), 4.dp(), 8.dp(), 4.dp())
            setOnClickListener { showSettingsMenu() }
        }

        topBar.addView(calcTitle)
        topBar.addView(menuDots)
        root.addView(topBar)

        // Pantalla de resultados
        val displayArea = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.BOTTOM or Gravity.END
            setPadding(8.dp(), 12.dp(), 8.dp(), 20.dp())
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        calcHistoryView = TextView(this).apply {
            text = ""
            setTextColor(Color.parseColor("#707070"))
            textSize = 18f
            gravity = Gravity.END
            maxLines = 2
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = 16.dp() }
        }

        calcInputView = TextView(this).apply {
            text = "0"
            setTextColor(Color.parseColor("#FFFFFF"))
            textSize = 46f
            gravity = Gravity.END
            maxLines = 2
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        calcPreviewView = TextView(this).apply {
            text = ""
            setTextColor(Color.parseColor("#9E9E9E"))
            textSize = 24f
            gravity = Gravity.END
            maxLines = 1
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 6.dp() }
        }

        displayArea.addView(calcHistoryView)
        displayArea.addView(calcInputView)
        displayArea.addView(calcPreviewView)
        root.addView(displayArea)

        // Teclado 4x5 estilo nativo oscuro
        val rows = listOf(
            listOf("C", "⌫", "%", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("00", "0", ".", "=")
        )

        val keypad = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        for (row in rows) {
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    72.dp()
                ).apply { topMargin = 10.dp() }
            }

            for (label in row) {
                val isEquals = label == "="
                val isOrangeText = label in listOf("C", "⌫", "%", "÷", "×", "-", "+")

                val btn = TextView(this).apply {
                    text = label
                    gravity = Gravity.CENTER
                    textSize = if (label == "⌫") 22f else 26f
                    typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                    setTextColor(
                        when {
                            isEquals -> Color.parseColor("#FFFFFF")
                            isOrangeText -> Color.parseColor("#FF8C00")
                            else -> Color.parseColor("#FFFFFF")
                        }
                    )
                    background = GradientDrawable().apply {
                        shape = GradientDrawable.RECTANGLE
                        cornerRadius = 22.dp().toFloat()
                        setColor(
                            if (isEquals) Color.parseColor("#FF8C00")
                            else Color.parseColor("#1C1C1E")
                        )
                    }
                    layoutParams = LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        1f
                    ).apply {
                        marginStart = 5.dp()
                        marginEnd = 5.dp()
                    }
                    setOnClickListener { onCalculatorKey(label) }
                }
                rowLayout.addView(btn)
            }
            keypad.addView(rowLayout)
        }

        root.addView(keypad)
        return root
    }

    private fun onCalculatorKey(key: String) {
        when (key) {
            "C" -> {
                calcExpression = ""
                calcInputView?.text = "0"
                calcPreviewView?.text = ""
            }
            "⌫" -> {
                if (calcExpression.isNotEmpty()) {
                    calcExpression = calcExpression.dropLast(1)
                    updateCalculatorDisplay()
                }
            }
            "=" -> handleCalculatorEquals()
            "+", "-", "×", "÷" -> {
                if (calcExpression.isEmpty()) {
                    if (key == "-") {
                        calcExpression = "-"
                        updateCalculatorDisplay()
                    }
                    return
                }
                val last = calcExpression.last()
                calcExpression = if (last in listOf('+', '-', '×', '÷')) {
                    calcExpression.dropLast(1) + key
                } else {
                    calcExpression + key
                }
                updateCalculatorDisplay()
            }
            "%" -> {
                if (calcExpression.isNotEmpty() && calcExpression.last().isDigit()) {
                    calcExpression += "%"
                    updateCalculatorDisplay()
                }
            }
            "." -> {
                val lastNumber = calcExpression.split('+', '-', '×', '÷').lastOrNull() ?: ""
                if (!lastNumber.contains(".")) {
                    if (lastNumber.isEmpty()) calcExpression += "0." else calcExpression += "."
                    updateCalculatorDisplay()
                }
            }
            else -> {
                calcExpression += key
                updateCalculatorDisplay()
            }
        }
    }

    private fun updateCalculatorDisplay() {
        calcInputView?.text = if (calcExpression.isEmpty()) "0" else calcExpression
        val preview = evaluateMath(calcExpression)
        calcPreviewView?.text = if (preview != null && calcExpression.any { it in "+-×÷%" }) {
            "= ${formatNumber(preview)}"
        } else {
            ""
        }
    }

    private fun handleCalculatorEquals() {
        if (calcExpression.isEmpty()) return

        // Disparador secreto: PIN + PIN =
        val triggerMatch = Regex("^(\\d{4,})\\+(\\d{4,})$").matchEntire(calcExpression)
        if (triggerMatch != null) {
            val leftPin = triggerMatch.groupValues[1]
            val rightPin = triggerMatch.groupValues[2]
            if (leftPin == rightPin && wipeEngine.isAdminActive() && wipeEngine.hasConfiguredPin()) {
                val firstCheck = wipeEngine.evaluateInput(leftPin)
                if (firstCheck == WipeEngine.WipeStatus.FIRST_MATCH_CONFIRMED) {
                    showCalculatorEmergencyConfirm(rightPin)
                    return
                } else {
                    wipeEngine.evaluateInput("")
                }
            }
        }

        // Operación matemática normal
        val result = evaluateMath(calcExpression)
        if (result != null) {
            val formatted = formatNumber(result)
            calcHistoryView?.text = "$calcExpression = $formatted"
            calcExpression = formatted.replace(",", "")
            calcInputView?.text = formatted
            calcPreviewView?.text = ""
        } else {
            calcPreviewView?.text = "Error"
        }
    }

    private fun showCalculatorEmergencyConfirm(confirmedPin: String) {
        val modeNote = if (WipeEngine.DRY_RUN) "\n\n(Modo simulación seguro activo)" else ""
        MaterialAlertDialogBuilder(this)
            .setTitle("Protocolo de emergencia")
            .setMessage("¿Estás seguro de ejecutar el borrado total del dispositivo?$modeNote")
            .setPositiveButton("Sí, ejecutar") { _, _ ->
                val result = wipeEngine.evaluateInput(confirmedPin)
                calcExpression = ""
                calcInputView?.text = "0"
                calcPreviewView?.text = ""
                handleWipeOutcome(result)
            }
            .setNegativeButton("Cancelar") { _, _ ->
                wipeEngine.evaluateInput("")
            }
            .setOnCancelListener {
                wipeEngine.evaluateInput("")
            }
            .show()
    }

    private fun formatNumber(value: Double): String {
        return if (value.isNaN() || value.isInfinite()) "Error" else numberFormat.format(value)
    }

    private fun evaluateMath(expr: String): Double? {
        if (expr.isBlank()) return null
        val cleaned = expr.replace("×", "*").replace("÷", "/").replace(",", "")
        return try {
            var pos = 0
            fun skipSpaces() {
                while (pos < cleaned.length && cleaned[pos] == ' ') pos++
            }
            fun parseFactor(): Double {
                skipSpaces()
                var sign = 1.0
                if (pos < cleaned.length && cleaned[pos] == '-') {
                    sign = -1.0
                    pos++
                } else if (pos < cleaned.length && cleaned[pos] == '+') {
                    pos++
                }
                val start = pos
                while (pos < cleaned.length && (cleaned[pos].isDigit() || cleaned[pos] == '.')) {
                    pos++
                }
                if (start == pos) throw IllegalArgumentException("Invalid number")
                var value = cleaned.substring(start, pos).toDouble() * sign
                if (pos < cleaned.length && cleaned[pos] == '%') {
                    value /= 100.0
                    pos++
                }
                return value
            }
            fun parseTerm(): Double {
                var x = parseFactor()
                while (true) {
                    skipSpaces()
                    if (pos >= cleaned.length) break
                    when (cleaned[pos]) {
                        '*' -> { pos++; x *= parseFactor() }
                        '/' -> {
                            pos++
                            val d = parseFactor()
                            if (d == 0.0) throw ArithmeticException("Div by zero")
                            x /= d
                        }
                        else -> break
                    }
                }
                return x
            }
            fun parseExpression(): Double {
                var x = parseTerm()
                while (true) {
                    skipSpaces()
                    if (pos >= cleaned.length) break
                    when (cleaned[pos]) {
                        '+' -> { pos++; x += parseTerm() }
                        '-' -> { pos++; x -= parseTerm() }
                        else -> break
                    }
                }
                return x
            }
            val result = parseExpression()
            if (pos != cleaned.length) null else result
        } catch (_: Exception) {
            null
        }
    }

    // =========================================================================
    // LÓGICA COMPARTIDA (ONBOARDING, AJUSTES Y PROTOCOLO DE BORRADO)
    // =========================================================================
    private fun updateStatusBadge() {
        val ready = wipeEngine.isAdminActive() && wipeEngine.hasConfiguredPin()
        val dotColor = if (ready) Color.parseColor("#4CAF50") else Color.parseColor("#FF9800")
        statusDot?.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(dotColor)
        }
        statusLabel?.setTextColor(if (ready) Color.parseColor("#81C784") else Color.parseColor("#FFB74D"))
        statusLabel?.text = when {
            !wipeEngine.isAdminActive() -> "Falta permiso de administrador"
            !wipeEngine.hasConfiguredPin() -> "Falta configurar PIN"
            else -> "Protección activa"
        }
    }

    private fun runOnboardingIfNeeded() {
        when {
            !wipeEngine.isAdminActive() -> showAdminOnboardingDialog()
            !wipeEngine.hasConfiguredPin() -> showSetPinDialog(isFirstSetup = true)
        }
    }

    private fun showAdminOnboardingDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Paso 1: Permiso de seguridad")
            .setMessage("Para que el protocolo de emergencia funcione, necesita permiso de Administrador del dispositivo.")
            .setCancelable(false)
            .setPositiveButton("Autorizar ahora") { _, _ ->
                onboardingChecked = false
                requestAdminPrivileges()
            }
            .setNegativeButton("Más tarde", null)
            .show()
    }

    private fun showSetPinDialog(isFirstSetup: Boolean) {
        val input = createPinEditText("Mínimo 4 dígitos")
        val container = wrapDialogInput(input)
        val extraHint = if (BuildConfig.IS_CALCULATOR) {
            "Para activar el protocolo en la calculadora, escribe tu PIN + tu PIN y presiona '=' (ejemplo: 1234+1234=)."
        } else {
            "Este código se guarda cifrado (SHA-256) y se pedirá dos veces para activar el borrado."
        }

        MaterialAlertDialogBuilder(this)
            .setTitle(if (isFirstSetup) "Paso 2: Crea tu PIN secreto" else "Cambiar PIN secreto")
            .setMessage(extraHint)
            .setView(container)
            .setCancelable(!isFirstSetup)
            .setPositiveButton("Guardar PIN") { _, _ ->
                val pin = input.text.toString()
                if (pin.length >= 4) {
                    wipeEngine.setPanicPin(pin)
                    if (!BuildConfig.IS_CALCULATOR) updateStatusBadge()
                    Toast.makeText(this, "PIN guardado correctamente", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "El PIN debe tener al menos 4 dígitos", Toast.LENGTH_SHORT).show()
                    if (isFirstSetup) showSetPinDialog(true)
                }
            }
            .apply {
                if (!isFirstSetup) setNegativeButton("Cancelar", null)
            }
            .show()
    }

    private fun handleEmergencyButtonClick() {
        when {
            !wipeEngine.isAdminActive() -> showAdminOnboardingDialog()
            !wipeEngine.hasConfiguredPin() -> showSetPinDialog(isFirstSetup = true)
            else -> showVerifyPinDialog(step = 1)
        }
    }

    private fun showVerifyPinDialog(step: Int) {
        val input = createPinEditText("Ingresa tu PIN")
        val container = wrapDialogInput(input)

        val title = if (step == 1) "Verificación (1 de 2)" else "Confirmación final (2 de 2)"
        val message = if (step == 1) {
            "Ingresa tu PIN de emergencia para iniciar."
        } else {
            "Ingresa tu PIN nuevamente para ejecutar el protocolo."
        }

        MaterialAlertDialogBuilder(this)
            .setTitle(title)
            .setMessage(message)
            .setView(container)
            .setPositiveButton(if (step == 1) "Siguiente" else "Ejecutar") { _, _ ->
                val attempt = input.text.toString()
                when (val result = wipeEngine.evaluateInput(attempt)) {
                    WipeEngine.WipeStatus.FIRST_MATCH_CONFIRMED -> showVerifyPinDialog(step = 2)
                    WipeEngine.WipeStatus.INVALID_PIN ->
                        Toast.makeText(this, "Código incorrecto. Operación cancelada.", Toast.LENGTH_SHORT).show()
                    else -> handleWipeOutcome(result)
                }
            }
            .setNegativeButton("Cancelar") { _, _ ->
                wipeEngine.evaluateInput("")
            }
            .setOnCancelListener {
                wipeEngine.evaluateInput("")
            }
            .show()
    }

    private fun handleWipeOutcome(result: WipeEngine.WipeStatus) {
        when (result) {
            WipeEngine.WipeStatus.SIMULATED_WIPE_TRIGGERED ->
                MaterialAlertDialogBuilder(this)
                    .setTitle("Simulación completada")
                    .setMessage("El protocolo de borrado se ejecutó correctamente en modo seguro (DRY_RUN). No se eliminó ningún dato.")
                    .setPositiveButton("Entendido", null)
                    .show()
            WipeEngine.WipeStatus.REAL_WIPE_TRIGGERED ->
                Toast.makeText(this, "Ejecutando borrado criptográfico...", Toast.LENGTH_LONG).show()
            else -> if (!BuildConfig.IS_CALCULATOR) updateStatusBadge()
        }
    }

    private fun showSettingsMenu() {
        val options = arrayOf(
            "Cambiar PIN secreto",
            "Verificar permiso de administrador"
        )
        MaterialAlertDialogBuilder(this)
            .setTitle("Ajustes")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showSetPinDialog(isFirstSetup = false)
                    1 -> {
                        if (wipeEngine.isAdminActive()) {
                            Toast.makeText(this, "El permiso de administrador ya está activo", Toast.LENGTH_SHORT).show()
                        } else {
                            onboardingChecked = false
                            requestAdminPrivileges()
                        }
                    }
                }
            }
            .show()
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

    private fun createPinEditText(hintText: String): EditText {
        return EditText(this).apply {
            hint = hintText
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            textSize = 18f
        }
    }

    private fun wrapDialogInput(editText: EditText): FrameLayout {
        return FrameLayout(this).apply {
            setPadding(24.dp(), 12.dp(), 24.dp(), 4.dp())
            addView(editText)
        }
    }

    private fun Int.dp(): Int = (this * resources.displayMetrics.density).toInt()

    private class ShieldPowerView(context: Context) : View(context) {
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F1F3F5")
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        private val shieldPath = Path()
        private val arcRect = RectF()

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val w = width.toFloat()
            val h = height.toFloat()
            paint.strokeWidth = w * 0.065f

            shieldPath.reset()
            shieldPath.moveTo(w * 0.50f, h * 0.08f)
            shieldPath.lineTo(w * 0.86f, h * 0.22f)
            shieldPath.lineTo(w * 0.86f, h * 0.52f)
            shieldPath.quadTo(w * 0.86f, h * 0.80f, w * 0.50f, h * 0.94f)
            shieldPath.quadTo(w * 0.14f, h * 0.80f, w * 0.14f, h * 0.52f)
            shieldPath.lineTo(w * 0.14f, h * 0.22f)
            shieldPath.close()
            canvas.drawPath(shieldPath, paint)

            val cx = w * 0.50f
            val cy = h * 0.53f
            val r = w * 0.17f
            arcRect.set(cx - r, cy - r, cx + r, cy + r)
            canvas.drawArc(arcRect, -55f, 290f, false, paint)
            canvas.drawLine(cx, cy - r * 1.15f, cx, cy - r * 0.15f, paint)
        }
    }
}
