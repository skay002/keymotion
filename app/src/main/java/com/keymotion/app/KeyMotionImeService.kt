package com.keymotion.app

import android.inputmethodservice.InputMethodService
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout

class KeyMotionImeService : InputMethodService() {
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var theme: ThemeStore.KeyTheme
    private var mascot: IdleMascotView? = null
    private var keyboardContainer: LinearLayout? = null
    private var idleRunnable: Runnable? = null
    private var deleteRepeatRunnable: Runnable? = null
    private var language = KeyboardLanguage.TR
    private var layer = KeyboardLayer.LETTERS
    private var shifted = false
    private var passwordField = false

    override fun onCreateInputView(): View {
        theme = ThemeStore.get(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(theme.background)
        }

        mascot = IdleMascotView(this).apply {
            setTheme(theme)
            setActive(false)
            val params = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(88)
            )
            params.setMargins(dp(8), dp(6), dp(8), dp(4))
            layoutParams = params
        }
        root.addView(mascot)

        keyboardContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(theme.background)
        }
        root.addView(
            keyboardContainer,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        )

        buildKeyboard()
        hideMascotNow()
        scheduleIdle()
        return root
    }

    override fun onStartInputView(info: EditorInfo, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        passwordField = isPasswordField(info)
        mascot?.visibility = if (passwordField) View.GONE else View.VISIBLE
        hideMascotNow()
        if (passwordField) {
            stopIdle()
        } else {
            scheduleIdle()
        }
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        stopIdle()
        stopDeleteRepeat()
        mascot?.setActive(false)
        super.onFinishInputView(finishingInput)
    }

    override fun onDestroy() {
        stopIdle()
        stopDeleteRepeat()
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    override fun onComputeInsets(outInsets: InputMethodService.Insets) {
        super.onComputeInsets(outInsets)
        outInsets.contentTopInsets = outInsets.visibleTopInsets
        outInsets.touchableInsets = InputMethodService.Insets.TOUCHABLE_INSETS_CONTENT
    }

    private fun buildKeyboard() {
        val container = keyboardContainer ?: return
        container.removeAllViews()
        when (layer) {
            KeyboardLayer.LETTERS -> buildLetterKeyboard(container)
            KeyboardLayer.SYMBOLS -> buildSymbolKeyboard(container)
            KeyboardLayer.EMOJI -> buildEmojiKeyboard(container)
        }
        container.addView(createBottomRow())
    }

    private fun buildLetterKeyboard(container: LinearLayout) {
        KeyboardLayout.letterRows(language).forEachIndexed { index, keys ->
            val row = createRow()
            if (index == 2) addShiftKey(row)
            keys.forEach { key ->
                val output = KeyboardLayout.committedKey(key, language, shifted)
                addKey(
                    row = row,
                    label = KeyboardLayout.displayKey(key, language, shifted),
                    onClick = { commitCharacter(output) }
                )
            }
            container.addView(row)
        }
    }

    private fun buildSymbolKeyboard(container: LinearLayout) {
        KeyboardLayout.symbolRows().forEach { keys ->
            val row = createRow()
            keys.forEach { key ->
                addKey(row, key, onClick = { commitCharacter(key) })
            }
            container.addView(row)
        }
    }

    private fun buildEmojiKeyboard(container: LinearLayout) {
        KeyboardLayout.emojiRows().forEach { keys ->
            val row = createRow()
            keys.forEach { key ->
                addKey(row, key, textSize = 20f, onClick = { commitCharacter(key) })
            }
            container.addView(row)
        }
    }

    private fun createBottomRow(): LinearLayout {
        val row = createRow()
        val layerLabel = if (layer == KeyboardLayer.LETTERS) "?123" else "ABC"
        addKey(row, layerLabel, weight = 0.18f, onClick = { switchLayer() })
        addKey(
            row,
            if (language == KeyboardLanguage.TR) "TR" else "EN",
            weight = 0.18f,
            onClick = { toggleLanguage() }
        )
        addKey(row, "😀", weight = 0.18f, onClick = { toggleEmoji() })
        addKey(
            row,
            if (language == KeyboardLanguage.TR) "Boşluk" else "Space",
            weight = 0.42f,
            onClick = { commitCharacter(" ") }
        )
        addKey(row, "↵", weight = 0.22f, onClick = { performEnter() })
        addKey(
            row = row,
            label = "⌫",
            weight = 0.22f,
            onClick = { deleteBackward() },
            onLongClick = { startDeleteRepeat() }
        )
        return row
    }

    private fun createRow(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER
    }

    private fun addShiftKey(row: LinearLayout) {
        addKey(
            row = row,
            label = if (shifted) "SHIFT" else "⇧",
            weight = 1.2f,
            onClick = {
                shifted = !shifted
                buildKeyboard()
            }
        )
    }

    private fun addKey(
        row: LinearLayout,
        label: String,
        weight: Float = 1f,
        textSize: Float = 14f,
        onClick: () -> Unit,
        onLongClick: (() -> Unit)? = null
    ) {
        val button = Button(this).apply {
            setText(label)
            setTextSize(textSize)
            setTextColor(theme.keyText)
            setBackgroundColor(theme.key)
            setPadding(dp(1), dp(6), dp(1), dp(6))
            minWidth = 0
            minimumWidth = 0
            setOnClickListener {
                showTypingState()
                onClick()
            }
            if (onLongClick != null) {
                setOnLongClickListener {
                    showTypingState()
                    onLongClick()
                    true
                }
                setOnTouchListener { _, event ->
                    if (event.actionMasked == MotionEvent.ACTION_UP ||
                        event.actionMasked == MotionEvent.ACTION_CANCEL
                    ) {
                        stopDeleteRepeat()
                    }
                    false
                }
            }
            val params = LinearLayout.LayoutParams(0, dp(46), weight)
            params.setMargins(dp(1), dp(2), dp(1), dp(2))
            layoutParams = params
        }
        row.addView(button)
    }

    private fun commitCharacter(text: String) {
        val connection = getCurrentInputConnection() ?: return
        connection.commitText(text, 1)
        if (layer == KeyboardLayer.LETTERS && shifted && KeyboardLayout.isLetter(text)) {
            shifted = false
            buildKeyboard()
        }
    }

    private fun deleteBackward() {
        getCurrentInputConnection()?.deleteSurroundingText(1, 0)
    }

    private fun startDeleteRepeat() {
        stopDeleteRepeat()
        deleteBackward()
        val runnable = object : Runnable {
            override fun run() {
                showTypingState()
                deleteBackward()
                handler.postDelayed(this, 80)
            }
        }
        deleteRepeatRunnable = runnable
        handler.postDelayed(runnable, 400)
    }

    private fun stopDeleteRepeat() {
        deleteRepeatRunnable?.let { handler.removeCallbacks(it) }
        deleteRepeatRunnable = null
    }

    private fun performEnter() {
        val connection = getCurrentInputConnection() ?: return
        val info = currentInputEditorInfo
        val action = info.imeOptions and EditorInfo.IME_MASK_ACTION
        if (action != EditorInfo.IME_ACTION_NONE) {
            connection.performEditorAction(action)
        } else {
            connection.commitText("\n", 1)
        }
    }

    private fun switchLayer() {
        layer = when (layer) {
            KeyboardLayer.LETTERS -> KeyboardLayer.SYMBOLS
            KeyboardLayer.SYMBOLS, KeyboardLayer.EMOJI -> KeyboardLayer.LETTERS
        }
        shifted = false
        buildKeyboard()
    }

    private fun toggleLanguage() {
        language = if (language == KeyboardLanguage.TR) {
            KeyboardLanguage.EN
        } else {
            KeyboardLanguage.TR
        }
        shifted = false
        buildKeyboard()
    }

    private fun toggleEmoji() {
        layer = if (layer == KeyboardLayer.EMOJI) {
            KeyboardLayer.LETTERS
        } else {
            KeyboardLayer.EMOJI
        }
        shifted = false
        buildKeyboard()
    }

    private fun scheduleIdle() {
        stopIdle()
        if (passwordField) return
        val runnable = Runnable {
            mascot?.setActive(true)
        }
        idleRunnable = runnable
        handler.postDelayed(runnable, IDLE_DELAY_MS)
    }

    private fun showTypingState() {
        hideMascotNow()
        scheduleIdle()
    }

    private fun hideMascotNow() {
        mascot?.setActive(false)
    }

    private fun stopIdle() {
        idleRunnable?.let { handler.removeCallbacks(it) }
        idleRunnable = null
    }

    private fun isPasswordField(info: EditorInfo): Boolean {
        return when (info.inputType and EditorInfo.TYPE_MASK_VARIATION) {
            EditorInfo.TYPE_TEXT_VARIATION_PASSWORD,
            EditorInfo.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
            EditorInfo.TYPE_TEXT_VARIATION_WEB_PASSWORD,
            EditorInfo.TYPE_NUMBER_VARIATION_PASSWORD -> true
            else -> false
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private companion object {
        const val IDLE_DELAY_MS = 3000L
    }
}
