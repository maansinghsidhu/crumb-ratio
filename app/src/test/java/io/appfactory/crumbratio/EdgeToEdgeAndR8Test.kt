package io.appfactory.crumbratio

import android.view.WindowManager
import androidx.core.view.WindowCompat
import io.appfactory.crumbratio.domain.backup.RecipePackCodec
import io.appfactory.crumbratio.domain.catalog.BundledFormulasCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class EdgeToEdgeAndR8Test {
    @Test
    @Config(qualifiers = "notnight")
    fun mainActivityEnablesEdgeToEdgeWithLightSystemBars() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        val activity = controller.get()
        val window = activity.window
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        assertFalse(window.decorView.fitsSystemWindows)
        assertTrue(insetsController.isAppearanceLightStatusBars)
        assertTrue(insetsController.isAppearanceLightNavigationBars)
        assertEquals(
            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS,
            window.attributes.layoutInDisplayCutoutMode,
        )
        controller.pause().stop().destroy()
    }

    @Test
    @Config(qualifiers = "night")
    fun mainActivityEnablesEdgeToEdgeWithDarkSystemBars() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        val activity = controller.get()
        val window = activity.window
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        assertFalse(window.decorView.fitsSystemWindows)
        assertFalse(insetsController.isAppearanceLightStatusBars)
        assertFalse(insetsController.isAppearanceLightNavigationBars)
        assertEquals(
            WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS,
            window.attributes.layoutInDisplayCutoutMode,
        )
        controller.pause().stop().destroy()
    }

    @Test
    fun recipePackCodecRoundTripsBundledFormulas() {
        val sample = BundledFormulasCatalog.all().take(3)
        val encoded = RecipePackCodec.encodePack(sample, exportedAtMs = 1_700_000_000_000L)
        val decoded = RecipePackCodec.decodePack(encoded).getOrThrow()
        assertEquals(sample.size, decoded.formulas.size)
        assertEquals(sample.map { it.id }, decoded.formulas.map { it.id })
    }
}
