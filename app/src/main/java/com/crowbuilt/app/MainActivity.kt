package com.crowbuilt.app

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var listBox: LinearLayout
    private lateinit var input: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(CrowDesign.bg); setPadding(40, 56, 40, 40)
        }
        root.addView(TextView(this).apply {
            text = "Lumen Notes"; textSize = 28f
            setTextColor(CrowDesign.accent); gravity = Gravity.CENTER
        })
        input = EditText(this).apply {
            hint = "اكتب ملاحظة جديدة…"; setTextColor(CrowDesign.text)
            background = CrowDesign.input(); setPadding(24, 20, 24, 20)
            setHintTextColor(CrowDesign.dim)
        }
        root.addView(input)
        root.addView(Button(this).apply {
            text = "إضافة ملاحظة"; textSize = 18f
            typeface = CrowDesign.arabicFontBold
            setTextColor(CrowDesign.text); background = CrowDesign.primary()
            setOnClickListener {
                val t = input.text.toString().trim()
                if (t.isNotEmpty()) { save(load() + t); input.setText(""); render() }
            }
        })
        listBox = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        root.addView(ScrollView(this).apply { addView(listBox) })
        setContentView(CrowNav.wrap(this, root)); render()
    }

    private fun load(): List<String> =
        getSharedPreferences("notes", MODE_PRIVATE)
            .getString("items", "")!!.split("\n").filter { it.isNotBlank() }

    private fun save(items: List<String>) =
        getSharedPreferences("notes", MODE_PRIVATE).edit()
            .putString("items", items.joinToString("\n")).apply()

    private fun render() {
        listBox.removeAllViews()
        val items = load()
        if (items.isEmpty()) listBox.addView(TextView(this).apply {
            text = "لا ملاحظات بعد"; setTextColor(CrowDesign.dim); textSize = 16f
        })
        items.forEachIndexed { i, item ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL; setPadding(0, 12, 0, 12)
            }
            row.addView(TextView(this).apply {
                text = item; setTextColor(CrowDesign.text); textSize = 17f
                layoutParams = LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })
            row.addView(Button(this).apply {
                text = "حذف"; setTextColor(CrowDesign.text)
                background = CrowDesign.ghost()
                setOnClickListener { save(load().filterIndexed { j, _ -> j != i }); render() }
            })
            listBox.addView(row)
        }
    }
}
