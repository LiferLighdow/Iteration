package com.liferlighdow.iteration

import android.graphics.Color
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.ColorDrawable
import android.os.Build
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.liferlighdow.iteration.utils.IconProcessor
import com.liferlighdow.iteration.utils.IconStyle
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class IconProcessorInstrumentedTest {
    @Test
    fun whiteBackgroundTurnsWhiteForegroundBlackAndPreservesColor() {
        assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
        assertEquals(Color.BLACK, render(IconStyle.WHITE, Color.WHITE, Color.WHITE))
        assertEquals(Color.BLUE, render(IconStyle.WHITE, Color.WHITE, Color.BLUE))
    }

    @Test
    fun blackBackgroundTurnsBlackForegroundWhiteAndPreservesColor() {
        assumeTrue(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
        assertEquals(Color.WHITE, render(IconStyle.BLACK, Color.BLACK, Color.BLACK))
        assertEquals(Color.BLUE, render(IconStyle.BLACK, Color.BLACK, Color.BLUE))
    }

    private fun render(style: IconStyle, backgroundColor: Int, foregroundColor: Int): Int {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val icon = AdaptiveIconDrawable(
            ColorDrawable(backgroundColor),
            ColorDrawable(foregroundColor)
        )
        val bitmap = IconProcessor(context).processIcon(
            icon = icon,
            isThemed = false,
            themeColors = null,
            style = style,
            cornerRadiusPercent = 0f,
            sizePx = 48,
            useMonochrome = false
        ).asAndroidBitmap()
        return bitmap.getPixel(bitmap.width / 2, bitmap.height / 2)
    }
}
