package io.appfactory.crumbratio.domain.backup

import io.appfactory.crumbratio.domain.model.BreadFormula
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class CrumbRecipePack(
    val formatVersion: Int = 1,
    val app: String = "CrumbRatio",
    val exportedAtMs: Long,
    val formulas: List<BreadFormula>,
)

object RecipePackCodec {
    private val json =
        Json {
            prettyPrint = true
            ignoreUnknownKeys = true
            encodeDefaults = true
        }

    fun encodePack(
        formulas: List<BreadFormula>,
        exportedAtMs: Long,
    ): String = json.encodeToString(CrumbRecipePack(exportedAtMs = exportedAtMs, formulas = formulas))

    fun decodePack(rawJson: String): Result<CrumbRecipePack> =
        runCatching {
            val pack = json.decodeFromString<CrumbRecipePack>(rawJson.trim())
            require(pack.formulas.isNotEmpty()) { "Recipe pack contains no formulas." }
            pack
        }

    fun encodeFormula(formula: BreadFormula): String = json.encodeToString(formula)

    fun decodeFormula(rawJson: String): Result<BreadFormula> =
        runCatching { json.decodeFromString<BreadFormula>(rawJson) }
}
