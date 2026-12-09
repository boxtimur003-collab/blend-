package com.example.blendviewer

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView
    private val openFile = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 36, 28, 36)
            setBackgroundColor(0xFF111827.toInt())
        }
        val title = TextView(this).apply {
            text = "Blend Viewer"
            textSize = 30f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }
        val intro = TextView(this).apply {
            text = "Локальный просмотрщик 3D-файлов"
            textSize = 16f
            setTextColor(0xFFD1D5DB.toInt())
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 24)
        }
        val button = Button(this).apply {
            text = "Открыть 3D-файл"
            setOnClickListener { chooseFile() }
        }
        status = TextView(this).apply {
            text = "Поддержка просмотра моделей будет добавлена следующим этапом.\n\nВажно: .blend — внутренний формат Blender. Для корректного просмотра нужны импортёр .blend и 3D-рендерер. Этот стартовый проект пока не заявляет, что умеет отображать .blend."
            textSize = 14f
            setTextColor(0xFFE5E7EB.toInt())
            setPadding(0, 24, 0, 0)
        }
        layout.addView(title)
        layout.addView(intro)
        layout.addView(button)
        layout.addView(status)
        setContentView(layout)
    }

    private fun chooseFile() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            putExtra(Intent.EXTRA_MIME_TYPES, arrayOf(
                "application/octet-stream", "model/gltf-binary",
                "model/gltf+json", "text/plain"
            ))
        }
        startActivityForResult(intent, openFile)
    }

    @Deprecated("Deprecated in Android API, kept for broad compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == openFile && resultCode == Activity.RESULT_OK) {
            val uri: Uri = data?.data ?: return
            val name = uri.lastPathSegment ?: "выбранный файл"
            status.text = "Выбран файл: $name\n\nЭто стартовая сборка интерфейса. Рендеринг моделей и импорт .blend ещё не реализованы."
        }
    }
}
