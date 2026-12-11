package com.example.icelauncher

import android.content.ComponentName
import android.content.Intent
import android.content.pm.ResolveInfo
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private var apps: List<ResolveInfo> = emptyList()

    private val navPackages = listOf(
        "ru.yandex.yandexnavi",
        "ru.yandex.yandexmaps",
        "ru.dublgis.dgismobile",
        "com.google.android.apps.maps",
        "com.waze"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        bindTile(R.id.tileRadio, "Радио")
        bindTile(R.id.tileMusic, "Музыка")
        bindTile(R.id.tileBt, "Bluetooth")
        bindTile(R.id.tileAux, "AUX")
        bindTile(R.id.tileCar, "Информация об автомобиле")
        bindTile(R.id.tileSettings, "Настройки")
        findViewById<View>(R.id.tileNav).setOnClickListener { launchNavigator() }
    }

    override fun onResume() {
        super.onResume()
        loadApps()
        fillAppsGrid()
    }

    private fun label(app: ResolveInfo): String =
        app.loadLabel(packageManager).toString()

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun toast(text: String) =
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show()

    private fun loadApps() {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        apps = packageManager.queryIntentActivities(intent, 0)
            .filter { it.activityInfo.packageName != packageName }
            .sortedBy { label(it).lowercase() }
    }

    private fun bindTile(viewId: Int, name: String) {
        findViewById<View>(viewId).setOnClickListener {
            val app = apps.firstOrNull { label(it).equals(name, ignoreCase = true) }
                ?: apps.firstOrNull { label(it).contains(name, ignoreCase = true) }
            if (app != null) open(app) else toast("Не найдено: $name")
        }
    }

    private fun launchNavigator() {
        val app = navPackages.firstNotNullOfOrNull { pkg ->
            apps.firstOrNull { it.activityInfo.packageName == pkg }
        }
        if (app != null) open(app) else toast("Навигатор не установлен")
    }

    private fun open(app: ResolveInfo) {
        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setComponent(ComponentName(app.activityInfo.packageName, app.activityInfo.name))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        startActivity(intent)
    }

    private fun fillAppsGrid() {
        val grid = findViewById<GridLayout>(R.id.appsGrid)
        grid.removeAllViews()

        for (app in apps) {
            val cell = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(6), dp(8), dp(6), dp(8))
            }
            val icon = ImageView(this).apply {
                setImageDrawable(app.loadIcon(packageManager))
                layoutParams = LinearLayout.LayoutParams(dp(56), dp(56))
            }
            val title = TextView(this).apply {
                text = label(app)
                setTextColor(0xFFFFFFFF.toInt())
                textSize = 13f
                maxLines = 1
                gravity = Gravity.CENTER
            }
            cell.addView(icon)
            cell.addView(title)
            cell.setOnClickListener { open(app) }
            grid.addView(cell)
        }
    }
}
