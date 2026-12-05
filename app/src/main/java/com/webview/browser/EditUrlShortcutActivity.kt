package com.webview.browser

import android.app.Activity
import android.content.Intent
import android.os.Bundle

class EditUrlShortcutActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (intent.action == "com.webview.browser.action.EDIT_URL") {
            // 桌面快捷方式清除的是独立的入口任务，网页任务仍保留在设置页下方。
            startActivity(
                Intent(this, SettingsActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            )
        }
        finish()
    }
}
