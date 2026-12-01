package io.appfactory.crumbratio.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Light Palette — Einkorn Flour & Caramelized Crust
val EinkornParchment = Color(0xFFFAF5EC)
val WarmFlourWhite = Color(0xFFFFFDF9)
val HearthCreamLow = Color(0xFFF5EFE3)
val HearthCream = Color(0xFFEFE7D8)
val HearthCreamHigh = Color(0xFFE6DCC9)
val CaramelizedCrustAmber = Color(0xFFB45309)
val WarmAmberContainer = Color(0xFFFDE6C4)
val RoastedCrustInk = Color(0xFF3F1B00)
val RyeBerryBurgundy = Color(0xFF881337)
val RyeBerryContainer = Color(0xFFFADCE5)
val DeepBurgundyInk = Color(0xFF3A0616)
val StarterSage = Color(0xFF3D6B4F)
val StarterSageContainer = Color(0xFFD7ECDD)
val DeepSageInk = Color(0xFF0F2E1C)
val HearthEspressoInk = Color(0xFF1F1713)
val StoneMilledMuted = Color(0xFF5E5046)
val StoneOutline = Color(0xFF8B7B6E)
val LedgerHairline = Color(0xFFDDD2C0)
val BakeWarningLight = Color(0xFFB3261E)

// Dark Palette — Cast-Iron Dutch Oven Espresso
val CastIronEspresso = Color(0xFF1A1412)
val CastIronRecessed = Color(0xFF120E0C)
val EspressoLow = Color(0xFF221B18)
val EspressoContainer = Color(0xFF2A211E)
val EspressoHigh = Color(0xFF352A26)
val GoldenCrustAmber = Color(0xFFF5A65B)
val GoldenAmberContainer = Color(0xFF6E3204)
val PaleCrustCream = Color(0xFFFFE0BE)
val RyeBerryRose = Color(0xFFF08CA8)
val DeepWineInk = Color(0xFF4E081F)
val BurgundyDarkContainer = Color(0xFF66102B)
val PaleRoseInk = Color(0xFFFFD9E3)
val LuminousSage = Color(0xFF85C79B)
val DarkSageContainer = Color(0xFF234B33)
val PaleSageInk = Color(0xFFCFEFD9)
val FlourDustInk = Color(0xFFF4EBE1)
val WarmGrainMuted = Color(0xFFC7B8AA)
val EspressoOutline = Color(0xFF918174)
val EspressoHairline = Color(0xFF3E332D)
val BakeWarningDark = Color(0xFFF2B8B5)

// Canvas Flour Wheel Semantic Swatches
val FlourSwatchBread = Color(0xFFD99B52)
val FlourSwatchWholeWheat = Color(0xFFB45309)
val FlourSwatchRye = Color(0xFF881337)
val FlourSwatchSpelt = Color(0xFF9C7A3C)
val FlourSwatchTipo00 = Color(0xFFE7C798)
val FlourSwatchAllPurpose = Color(0xFFC8A679)
val FlourSwatchSemolina = Color(0xFFD4A236)

val CrumbLightColors =
    lightColorScheme(
        primary = CaramelizedCrustAmber,
        onPrimary = WarmFlourWhite,
        primaryContainer = WarmAmberContainer,
        onPrimaryContainer = RoastedCrustInk,
        secondary = RyeBerryBurgundy,
        onSecondary = WarmFlourWhite,
        secondaryContainer = RyeBerryContainer,
        onSecondaryContainer = DeepBurgundyInk,
        tertiary = StarterSage,
        onTertiary = Color.White,
        tertiaryContainer = StarterSageContainer,
        onTertiaryContainer = DeepSageInk,
        background = EinkornParchment,
        onBackground = HearthEspressoInk,
        surface = EinkornParchment,
        onSurface = HearthEspressoInk,
        surfaceVariant = HearthCream,
        onSurfaceVariant = StoneMilledMuted,
        surfaceContainerLowest = WarmFlourWhite,
        surfaceContainerLow = HearthCreamLow,
        surfaceContainer = HearthCream,
        surfaceContainerHigh = HearthCreamHigh,
        outline = StoneOutline,
        outlineVariant = LedgerHairline,
        error = BakeWarningLight,
        onError = Color.White,
    )

val CrumbDarkColors =
    darkColorScheme(
        primary = GoldenCrustAmber,
        onPrimary = RoastedCrustInk,
        primaryContainer = GoldenAmberContainer,
        onPrimaryContainer = PaleCrustCream,
        secondary = RyeBerryRose,
        onSecondary = DeepWineInk,
        secondaryContainer = BurgundyDarkContainer,
        onSecondaryContainer = PaleRoseInk,
        tertiary = LuminousSage,
        onTertiary = Color(0xFF0C331D),
        tertiaryContainer = DarkSageContainer,
        onTertiaryContainer = PaleSageInk,
        background = CastIronEspresso,
        onBackground = FlourDustInk,
        surface = CastIronEspresso,
        onSurface = FlourDustInk,
        surfaceVariant = EspressoContainer,
        onSurfaceVariant = WarmGrainMuted,
        surfaceContainerLowest = CastIronRecessed,
        surfaceContainerLow = EspressoLow,
        surfaceContainer = EspressoContainer,
        surfaceContainerHigh = EspressoHigh,
        outline = EspressoOutline,
        outlineVariant = EspressoHairline,
        error = BakeWarningDark,
        onError = Color(0xFF601410),
    )
