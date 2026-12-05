package com.webview.browser

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import com.google.android.material.textfield.TextInputLayout

class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        val urlField = findViewById<TextInputLayout>(R.id.urlField)
        val urlInput = findViewById<EditText>(R.id.urlInput)
        val saveButton = findViewById<Button>(R.id.saveButton)

        urlInput.setText(prefs.getString("url", ""))
        urlInput.doAfterTextChanged { urlField.error = null }
        urlInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_GO) saveButton.performClick() else false
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N_MR1) {
            findViewById<TextView>(R.id.settingsTip).setText(R.string.legacy_settings_tip)
        }

        saveButton.setOnClickListener {
            val input = urlInput.text.toString()
            val url = normalizeWebUrl(input)
            if (url == null) {
                val message = if (input.isBlank()) R.string.url_required else R.string.url_invalid
                urlInput.requestFocus()
                urlField.error = getString(message)
                return@setOnClickListener
            }

            prefs.edit().putString("url", url).apply()
            startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP))
            finish()
        }
    }
}
