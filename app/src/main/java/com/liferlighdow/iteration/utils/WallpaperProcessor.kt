package com.liferlighdow.iteration.utils

import android.app.Application
import android.app.WallpaperColors
import android.app.WallpaperManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.os.UserHandle
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import com.rosan.dhizuku.api.Dhizuku
import java.io.File
import java.io.InputStream

/**
 * 專門負責桌布獲取、裁剪與模糊處理的處理器
 */
class WallpaperProcessor(private val context: Application) {

    companion object {
        fun drawableToCroppedBitmap(drawable: android.graphics.drawable.Drawable, targetWidth: Int, targetHeight: Int): Bitmap {
            val intrinsicWidth = if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth else targetWidth
            val intrinsicHeight = if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight else targetHeight

            val bitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
            val canvas = android.graphics.Canvas(bitmap)

            val scaleX = targetWidth.toFloat() / intrinsicWidth.toFloat()
            val scaleY = targetHeight.toFloat() / intrinsicHeight.toFloat()
            val scale = maxOf(scaleX, scaleY)

            val scaledWidth = intrinsicWidth * scale
            val scaledHeight = intrinsicHeight * scale
            val left = (targetWidth - scaledWidth) / 2f
            val top = (targetHeight - scaledHeight) / 2f

            drawable.setBounds(left.toInt(), top.toInt(), (left + scaledWidth).toInt(), (top + scaledHeight).toInt())
            drawable.draw(canvas)
            return bitmap
        }
    }

    data class WallpaperResult(
        val raw: ImageBitmap,
        val blurred: ImageBitmap,
        val isLightWallpaper: Boolean = false
    )

    /**
     * 從系統獲取當前桌布
     */
    @android.annotation.SuppressLint("MissingPermission")
    fun extractSystemWallpaper(): WallpaperResult? {
        // 1. 優先嘗試特權獲取 (Android 13+ 繞過隱私限制)
        val privilegedBitmap = extractWallpaperPrivileged()
        
        // 2. 如果特權獲取成功
        if (privilegedBitmap != null) {
            var isLight = false
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val wm = WallpaperManager.getInstance(context)
                    val colors = wm.getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
                    if (colors != null) {
                        isLight = (colors.colorHints and WallpaperColors.HINT_SUPPORTS_DARK_TEXT) != 0
                    }
                }
            } catch (e: Exception) {}
            return processBitmap(privilegedBitmap, isLight, alignLeft = true)
        }

        // 3. 降級方案：使用傳統 WallpaperManager
        return try {
            val wm = WallpaperManager.getInstance(context)
            var isLight = false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val colors = wm.getWallpaperColors(WallpaperManager.FLAG_SYSTEM)
                if (colors != null) {
                    isLight = (colors.colorHints and WallpaperColors.HINT_SUPPORTS_DARK_TEXT) != 0
                }
            }
            val drawable = wm.drawable ?: return null
            val rawBmp = drawable.toBitmap()
            val dm = context.resources.displayMetrics
            val maxDim = maxOf(dm.widthPixels, dm.heightPixels)
            val constrainedBmp = scaleBitmapPreservingAspectRatio(rawBmp, maxDim)
            processBitmap(constrainedBmp, isLight, alignLeft = true)
        } catch (e: OutOfMemoryError) {
            System.gc()
            null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * 從指定檔案路徑載入並處理桌布
     * 透過 Dhizuku/Shizuku 特權身份直接讀取系統桌布檔案
     * 路徑通常在 /data/system/users/0/wallpaper
     */
    private fun extractWallpaperPrivileged(): Bitmap? {
        return try {
            // 在絕大多數單用戶環境下，主用戶是 0。
            // 嘗試讀取主用戶桌布
            val path = "/data/system/users/0/wallpaper"
            val command = arrayOf("cat", path)

            val inputStream: InputStream? = when {
                Dhizuku.isPermissionGranted() -> {
                    Dhizuku.newProcess(command, null, null).inputStream
                }
                rikka.shizuku.Shizuku.pingBinder() && rikka.shizuku.Shizuku.checkSelfPermission() == android.content.pm.PackageManager.PERMISSION_GRANTED -> {
                    // 使用反射呼叫 Shizuku.newProcess
                    val method = rikka.shizuku.Shizuku::class.java.declaredMethods.find {
                        it.name == "newProcess" && it.parameterTypes.size == 3 
                    }
                    method?.isAccessible = true
                    val process = method?.invoke(null, command, null, null) as? Process
                    process?.inputStream
                }
                else -> null
            }

            inputStream?.use {
                val bmp = BitmapFactory.decodeStream(it)
                if (bmp != null) {
                    val dm = context.resources.displayMetrics
                    val maxDim = maxOf(dm.widthPixels, dm.heightPixels)
                    return scaleBitmapPreservingAspectRatio(bmp, maxDim)
                }
                return bmp
            }
            null
        } catch (e: OutOfMemoryError) {
            System.gc()
            null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * 從指定檔案路徑載入並處理桌布
     */
    fun loadWallpaperFromFile(file: File): WallpaperResult? {
        return try {
            if (!file.exists()) return null
            
            val dm = context.resources.displayMetrics
            val reqW = (dm.widthPixels * 0.5f).toInt()
            val reqH = (dm.heightPixels * 0.5f).toInt()

            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeFile(file.absolutePath, options)
            options.inSampleSize = calculateInSampleSize(options, reqW, reqH)
            options.inJustDecodeBounds = false
            options.inPreferredConfig = Bitmap.Config.ARGB_8888
            
            val bitmap = BitmapFactory.decodeFile(file.absolutePath, options) ?: return null
            val result = processBitmap(bitmap)
            
            // 如果生成的原始 bitmap 大於螢幕解析度，且在處理過程中產生了新的 scaled 副本，
            // 則可以安全地回收這個巨大的原始 bitmap 以節省 RAM。
            if (bitmap.width > reqW || bitmap.height > reqH) {
                // 檢查 result.raw 是否是由 bitmap 轉換而來且解析度已改變
                // 在 processBitmap 中，result.raw 是 scaled.asImageBitmap()
                // 如果 scaled != bitmap，則回收 bitmap
                // 注意：這裡我們使用 ImageBitmap.asAndroidBitmap() 來比較 (需要 import)
                if (result.raw.asAndroidBitmap() != bitmap) {
                    bitmap.recycle()
                }
            }
            
            result
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun scaleBitmapPreservingAspectRatio(bitmap: Bitmap, maxDimension: Int): Bitmap {
        val width = bitmap.width
        val height = bitmap.height
        if (width <= maxDimension && height <= maxDimension) return bitmap

        val aspectRatio = width.toFloat() / height.toFloat()
        val targetWidth: Int
        val targetHeight: Int

        if (width > height) {
            targetWidth = maxDimension
            targetHeight = (maxDimension / aspectRatio).toInt().coerceAtLeast(1)
        } else {
            targetHeight = maxDimension
            targetWidth = (maxDimension * aspectRatio).toInt().coerceAtLeast(1)
        }

        val scaled = Bitmap.createScaledBitmap(bitmap, targetWidth, targetHeight, true)
        if (scaled != bitmap) {
            bitmap.recycle()
        }
        return scaled
    }

    private fun calculateInSampleSize(options: BitmapFactory.Options, reqWidth: Int, reqHeight: Int): Int {
        val (height: Int, width: Int) = options.run { outHeight to outWidth }
        var inSampleSize = 1

        if (height > reqHeight || width > reqWidth) {
            val halfHeight: Int = height / 2
            val halfWidth: Int = width / 2
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }

    /**
     * 核心處理邏輯：裁剪、縮放、二次採樣模糊
     */
    fun processBitmap(rawBitmap: Bitmap, systemSuggestedLight: Boolean? = null, alignLeft: Boolean = false): WallpaperResult {
        val dm = context.resources.displayMetrics
        val screenW = dm.widthPixels
        val screenH = dm.heightPixels

        // 1. 優化：如果是 1x1 的純色圖片，直接返回
        if (rawBitmap.width == 1 && rawBitmap.height == 1) {
            val isLight = systemSuggestedLight ?: run {
                val pixel = rawBitmap.getPixel(0, 0)
                val r = android.graphics.Color.red(pixel) / 255f
                val g = android.graphics.Color.green(pixel) / 255f
                val b = android.graphics.Color.blue(pixel) / 255f
                (0.299f * r + 0.587f * g + 0.114f * b) > 0.5f
            }
            return WallpaperResult(
                raw = rawBitmap.asImageBitmap(),
                blurred = rawBitmap.asImageBitmap(),
                isLightWallpaper = isLight
            )
        }

        // 2. 精確裁剪以符合螢幕比例
        val wallpaperAspectRatio = rawBitmap.width.toFloat() / rawBitmap.height
        val screenAspectRatio = screenW.toFloat() / screenH

        val cropW = if (wallpaperAspectRatio > screenAspectRatio) (rawBitmap.height * screenAspectRatio).toInt() else rawBitmap.width
        val cropH = if (wallpaperAspectRatio > screenAspectRatio) rawBitmap.height else (rawBitmap.width / screenAspectRatio).toInt()

        val cropX = if (alignLeft) 0 else (rawBitmap.width - cropW) / 2
        val cropY = (rawBitmap.height - cropH) / 2

        val cropped = Bitmap.createBitmap(rawBitmap, cropX, cropY, cropW, cropH)

        val targetW = (screenW * 0.75f).toInt()
        val targetH = (screenH * 0.75f).toInt()
        val scaled = Bitmap.createScaledBitmap(cropped, targetW, targetH, true)

        // 如果裁剪後的圖片與縮放後的圖片不是同一個對象，且不再需要，則回收裁剪後的臨時圖片
        if (cropped != scaled && cropped != rawBitmap) {
            cropped.recycle()
        }
        
        // 如果原始圖片與 scaled 不相同，且不等於 cropped，則回收 rawBitmap 以釋放龐大的 Native Heap
        if (rawBitmap != scaled && rawBitmap != cropped) {
            rawBitmap.recycle()
        }

        // 計算頂部區域亮度 (Status Bar 所在位置)
        val isLight = systemSuggestedLight ?: calculateIsLight(scaled)

        // 2. 【Liquid Glass 採樣優化】
        val blurScale = 0.15f
        val bw = (screenW * blurScale).toInt().coerceAtLeast(1)
        val bh = (screenH * blurScale).toInt().coerceAtLeast(1)

        val blurred = Bitmap.createScaledBitmap(scaled, bw, bh, true)
        // 注意：scaled 和 blurred 會轉換為 ImageBitmap 並回傳給 ViewModel 顯示，
        // 所以這兩個絕對不能在這裡 recycle。

        return WallpaperResult(
            raw = scaled.asImageBitmap(),
            blurred = blurred.asImageBitmap(),
            isLightWallpaper = isLight
        )
    }

    private fun calculateIsLight(bitmap: Bitmap): Boolean {
        val width = bitmap.width
        val height = (bitmap.height * 0.05f).toInt().coerceAtLeast(20) // 只取頂部 5%
        if (width <= 0 || height <= 0) return false
        
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
        
        var totalLuminance = 0.0
        for (pixel in pixels) {
            val r = android.graphics.Color.red(pixel)
            val g = android.graphics.Color.green(pixel)
            val b = android.graphics.Color.blue(pixel)
            // 使用 W3C 亮度公式
            totalLuminance += (0.299 * r + 0.587 * g + 0.114 * b)
        }
        
        val avgLuminance = totalLuminance / (width * height)
        return avgLuminance > 170 // 經驗值，大於 170 認為是淺色背景
    }
}
