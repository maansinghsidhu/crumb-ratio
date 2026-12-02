package io.appfactory.crumbratio.ui.screens.formulas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.appfactory.crumbratio.domain.engine.DdtCalculatorEngine
import io.appfactory.crumbratio.domain.model.BreadFormula
import io.appfactory.crumbratio.domain.model.FormulaCategory
import io.appfactory.crumbratio.ui.CrumbAction
import io.appfactory.crumbratio.ui.CrumbRatioUiState
import io.appfactory.crumbratio.ui.components.EditorialSectionHeader
import io.appfactory.crumbratio.ui.components.HearthCard

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FormulasLibraryScreen(state: CrumbRatioUiState, onAction: (CrumbAction) -> Unit, modifier: Modifier = Modifier) {
    val query = state.formulaSearchQuery.trim()
    val filtered =
        state.formulas.filter { formula ->
            val matchesCategory = state.selectedCategory == null || formula.category == state.selectedCategory
            val matchesQuery =
                query.isBlank() ||
                    formula.name.contains(query, ignoreCase = true) ||
                    formula.description.contains(query, ignoreCase = true) ||
                    formula.category.label.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("formulas_library_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "header") {
            EditorialSectionHeader(
                title = "Formula Ledger (${state.formulas.size})",
                subtitle = "26+ offline classic artisan breads, pizzas, sourdoughs & rye loaves",
            )
        }

        item(key = "search_filter") {
            FormulaSearchAndFilterBar(state = state, onAction = onAction)
        }

        if (filtered.isEmpty()) {
            item(key = "empty") {
                HearthCard {
                    Text(
                        text = "No formulas match \"$query\"",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Try clearing your search or switching category filters.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            items(items = filtered, key = { it.id }) { formula ->
                FormulaLibraryCard(
                    formula = formula,
                    isSelected = formula.id == state.activeFormula.id,
                    useCelsius = state.preferences.useCelsius,
                    onOpen = { onAction(CrumbAction.SelectFormula(formula.id, switchToScale = true)) },
                    onToggleFav = { onAction(CrumbAction.ToggleFavorite(formula.id, !formula.isFavorite)) },
                    onDelete = { onAction(CrumbAction.DeleteCustomFormula(formula.id)) },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FormulaSearchAndFilterBar(state: CrumbRatioUiState, onAction: (CrumbAction) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = state.formulaSearchQuery,
            onValueChange = { onAction(CrumbAction.SetSearchQuery(it)) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            placeholder = { Text("Search Boule, Ciabatta, Pizza, Rye...") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("formula_search_input"),
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            FilterChip(
                selected = state.selectedCategory == null,
                onClick = { onAction(CrumbAction.SetCategoryFilter(null)) },
                label = { Text("All", maxLines = 1) },
            )
            FormulaCategory.entries.forEach { category ->
                FilterChip(
                    selected = state.selectedCategory == category,
                    onClick = {
                        val next = if (state.selectedCategory == category) null else category
                        onAction(CrumbAction.SetCategoryFilter(next))
                    },
                    label = { Text(category.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FormulaLibraryCard(
    formula: BreadFormula,
    isSelected: Boolean,
    useCelsius: Boolean,
    onOpen: () -> Unit,
    onToggleFav: () -> Unit,
    onDelete: () -> Unit,
) {
    HearthCard(
        modifier = Modifier.clickable(onClick = onOpen).testTag("formula_card_${formula.id}"),
    ) {
        FormulaCardHeader(
            formula = formula,
            isSelected = isSelected,
            onToggleFav = onToggleFav,
            onDelete = onDelete,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = formula.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(8.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            MetricBadge("${formula.waterPercent.toInt()}% Hyd")
            MetricBadge("${formula.defaultTotalWeightG.toInt()}g")
            MetricBadge(DdtCalculatorEngine.formatTemp(formula.bakeTempC.toDouble(), useCelsius))
        }
    }
}

@Composable
private fun FormulaCardHeader(
    formula: BreadFormula,
    isSelected: Boolean,
    onToggleFav: () -> Unit,
    onDelete: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = formula.category.label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 1,
                )
                if (isSelected) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = "ACTIVE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            maxLines = 1,
                        )
                    }
                }
            }
            Text(
                text = formula.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row {
            IconButton(
                onClick = onToggleFav,
                modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
            ) {
                Icon(
                    imageVector = if (formula.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Toggle favorite ${formula.name}",
                    tint =
                    if (formula.isFavorite) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        MaterialTheme.colorScheme.outline
                    },
                )
            }
            if (!formula.isBundled) {
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete custom formula",
                        tint = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricBadge(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(8.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            maxLines = 1,
        )
    }
}
