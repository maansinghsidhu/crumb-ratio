package io.appfactory.crumbratio.domain.engine

import io.appfactory.crumbratio.domain.model.DdtInput
import io.appfactory.crumbratio.domain.model.DdtResult
import io.appfactory.crumbratio.domain.model.WaterTempStatus
import kotlin.math.round

/**
 * Desired Dough Temperature (DDT) Water-Temperature Calculator.
 *
 * Uses the standard artisan baking 4-factor formula (with preferment/levain) or 3-factor formula
 * (direct dough without preferment). All internal math runs in Celsius for precision.
 */
object DdtCalculatorEngine {
    fun calculate(input: DdtInput): DdtResult {
        val multiplier = if (input.includeStarter) 4 else 3
        val sumKnown =
            input.ambientTempC + input.flourTempC + input.frictionFactorC +
                if (input.includeStarter) input.starterTempC else 0.0
        val requiredC = round1((input.desiredDoughTempC * multiplier) - sumKnown)

        val (status, advisory) =
            when {
                requiredC < 4.0 -> {
                    WaterTempStatus.ICE_WATER to
                        "Replace 20-35% of water weight with crushed ice to avoid overheating dough."
                }
                requiredC < 14.0 -> {
                    WaterTempStatus.CHILLED to
                        "Use refrigerator-chilled water to keep bulk fermentation controlled."
                }
                requiredC < 21.0 -> {
                    WaterTempStatus.COOL to
                        "Cool tap water hits target DDT cleanly without stressing gluten."
                }
                requiredC < 29.0 -> {
                    WaterTempStatus.ROOM to
                        "Ideal room-temperature water band for steady wild yeast activity."
                }
                requiredC <= 42.0 -> {
                    WaterTempStatus.WARM to
                        "Warm water gently lifts cold flour; verify with an instant-read thermometer."
                }
                else -> {
                    WaterTempStatus.HOT_CAUTION to
                        "Water above 42°C risks scalding wild yeast; warm flour or bowl instead."
                }
            }

        return DdtResult(
            requiredWaterTempC = requiredC,
            status = status,
            factorMultiplier = multiplier,
            advisory = advisory,
        )
    }

    fun celsiusToFahrenheit(c: Double): Double = round1((c * 9.0 / 5.0) + 32.0)

    fun fahrenheitToCelsius(f: Double): Double = round1((f - 32.0) * 5.0 / 9.0)

    fun formatTemp(
        tempC: Double,
        useCelsius: Boolean,
    ): String =
        if (useCelsius) {
            "${round1(tempC)}°C"
        } else {
            "${celsiusToFahrenheit(tempC)}°F"
        }

    private fun round1(value: Double): Double = round(value * 10.0) / 10.0
}
