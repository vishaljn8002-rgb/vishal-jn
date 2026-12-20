package com.focusshield.app

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class BlockActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(TextView(this).apply {
            text = "Ruk jao.\n\nYe site block hai. 5 second saans lo, phir koi kaam shuru karo."
            textSize = 22f
            setPadding(64, 200, 64, 64)
        })
    }
}
