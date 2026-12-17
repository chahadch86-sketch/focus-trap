package com.focustrap

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.*

class FocusActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val root=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL; gravity=Gravity.CENTER; setPadding(28,28,28,28) }
        root.addView(TextView(this).apply { text="FOCUS SESSION"; textSize=30f; gravity=Gravity.CENTER })
        root.addView(TextView(this).apply { text="09:00 – 12:00\n\nYour export work comes first. Stay with the task."; textSize=20f; gravity=Gravity.CENTER; setPadding(0,30,0,30) })
        root.addView(Button(this).apply { text="Back to work"; setOnClickListener { finish() } })
        root.addView(Button(this).apply { text="Emergency exit"; setOnClickListener { finish() } })
        setContentView(root)
    }
}
