package com.zoltex.dexlicious.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.os.Build
import android.view.View
import android.widget.RemoteViews
import androidx.annotation.LayoutRes
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.createBitmap
import com.zoltex.dexlicious.AppLocale
import com.zoltex.dexlicious.MainActivity
import com.zoltex.dexlicious.R
import com.zoltex.dexlicious.container
import com.zoltex.dexlicious.data.Product
import com.zoltex.dexlicious.data.Settings
import com.zoltex.dexlicious.data.ThemeMode
import com.zoltex.dexlicious.ui.theme.Palette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.min

abstract class DexWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val pending = goAsync()
        context.container.appScope.launch {
            try {
                DexWidgets.refresh(context)
            } finally {
                pending.finish()
            }
        }
    }
}

class DexWidgetLarge : DexWidget()

class DexWidgetSmall : DexWidget()

object DexWidgets {
    const val ACTION_SCAN = "com.zoltex.dexlicious.action.SCAN"
    const val ACTION_COLLECTION = "com.zoltex.dexlicious.action.COLLECTION"

    private const val THUMB_SIZE = 240

    suspend fun refresh(context: Context) {
        val container = context.container
        render(context, container.repository.products.first(), container.settingsStore.settings.first())
    }

    suspend fun render(context: Context, products: List<Product>, settings: Settings) = withContext(Dispatchers.IO) {
        val manager = AppWidgetManager.getInstance(context)
        val largeIds = manager.getAppWidgetIds(ComponentName(context, DexWidgetLarge::class.java))
        val smallIds = manager.getAppWidgetIds(ComponentName(context, DexWidgetSmall::class.java))
        if (largeIds.isEmpty() && smallIds.isEmpty()) return@withContext

        val res = AppLocale.wrap(context).resources
        val systemDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        val dark = when (settings.themeMode) {
            ThemeMode.LIGHT -> false
            ThemeMode.SYSTEM -> systemDark
            ThemeMode.DARK -> true
        }
        val palette = Palette.of(settings.accent, dark)
        val count = products.size
        val countLabel = res.getString(if (count == 1) R.string.discovered_one else R.string.discovered_many)
        val latest = products.maxByOrNull { it.addedAt }

        fun views(@LayoutRes layout: Int) = RemoteViews(context.packageName, layout).apply {
            setInt(R.id.widget_root, "setBackgroundResource", if (dark) R.drawable.widget_bg_dark else R.drawable.widget_bg_light)
            setTextColor(R.id.widget_count, palette.muted.toArgb())
            setTextViewText(R.id.widget_scan, res.getString(R.string.scan))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                setColorStateList(R.id.widget_scan, "setBackgroundTintList", ColorStateList.valueOf(palette.accent.toArgb()))
            }
            setOnClickPendingIntent(R.id.widget_root, launch(context, ACTION_COLLECTION, 0))
            setOnClickPendingIntent(R.id.widget_scan, launch(context, ACTION_SCAN, 1))
        }

        if (largeIds.isNotEmpty()) {
            val large = views(R.layout.widget_large).apply {
                setTextViewText(R.id.widget_count, "$count $countLabel")
                setTextColor(R.id.widget_name, palette.ink.toArgb())
                setTextViewText(R.id.widget_name, latest?.name?.ifBlank { null } ?: res.getString(R.string.widget_empty))
                setTextColor(R.id.widget_stars, palette.accent.toArgb())
                setTextViewText(R.id.widget_stars, latest?.let { "★".repeat(it.rating) + "☆".repeat(5 - it.rating) }.orEmpty())
                setViewVisibility(R.id.widget_stars, if (latest == null) View.GONE else View.VISIBLE)
                val thumb = latest?.photoPath?.let(::thumbnail)
                if (thumb != null) setImageViewBitmap(R.id.widget_photo, thumb)
                setViewVisibility(R.id.widget_photo, if (thumb == null) View.GONE else View.VISIBLE)
            }
            manager.updateAppWidget(largeIds, large)
        }
        if (smallIds.isNotEmpty()) {
            val small = views(R.layout.widget_small).apply {
                setTextViewText(R.id.widget_number, count.toString())
                setTextColor(R.id.widget_number, palette.accent.toArgb())
                setTextViewText(R.id.widget_count, countLabel)
            }
            manager.updateAppWidget(smallIds, small)
        }
    }

    private fun launch(context: Context, action: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
            .setAction(action)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        return PendingIntent.getActivity(context, requestCode, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }

    private fun thumbnail(path: String): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (min(bounds.outWidth, bounds.outHeight) / (sample * 2) >= THUMB_SIZE) sample *= 2
        val source = BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = sample }) ?: return null
        val scale = THUMB_SIZE.toFloat() / min(source.width, source.height)
        val shader = BitmapShader(source, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP).apply {
            setLocalMatrix(
                Matrix().apply {
                    setScale(scale, scale)
                    postTranslate((THUMB_SIZE - source.width * scale) / 2, (THUMB_SIZE - source.height * scale) / 2)
                },
            )
        }
        val output = createBitmap(THUMB_SIZE, THUMB_SIZE)
        val radius = THUMB_SIZE / 6f
        Canvas(output).drawRoundRect(RectF(0f, 0f, THUMB_SIZE.toFloat(), THUMB_SIZE.toFloat()), radius, radius, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.shader = shader })
        source.recycle()
        return output
    }
}
