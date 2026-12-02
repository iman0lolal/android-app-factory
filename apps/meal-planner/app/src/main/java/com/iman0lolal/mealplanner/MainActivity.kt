package com.iman0lolal.mealplanner

import android.os.Bundle
import android.os.Build
import android.view.View
import android.view.WindowInsetsController
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureSystemBars()
        setContent { MealPlannerApp() }
    }
}

@Suppress("DEPRECATION")
private fun ComponentActivity.configureSystemBars() {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        window.insetsController?.setSystemBarsAppearance(
            WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS,
            WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS,
        )
    } else {
        window.decorView.systemUiVisibility =
            window.decorView.systemUiVisibility or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
    }
}

@Composable
private fun MealPlannerApp() {
    val context = androidx.compose.ui.platform.LocalContext.current.applicationContext
    val storage = remember(context) { MealPlanStorage(context) }
    var plan by remember(storage) { mutableStateOf(storage.loadPlan()) }
    var checkedItems by remember(storage) { mutableStateOf(storage.loadCheckedItems()) }
    var showingShoppingList by remember { mutableStateOf(false) }

    fun setPlan(next: Map<String, String>) {
        plan = next
        storage.savePlan(next)
        val validKeys = buildShoppingList(next).map(ShoppingItem::key).toSet()
        checkedItems = checkedItems.intersect(validKeys)
        storage.saveCheckedItems(checkedItems)
    }

    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text("Menú de la Semana", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Organiza tus comidas y aprovecha los mismos ingredientes.",
                    style = MaterialTheme.typography.bodyLarge,
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!showingShoppingList) {
                        Button(onClick = { showingShoppingList = false }, modifier = Modifier.weight(1f)) {
                            Text("Plan semanal")
                        }
                    } else {
                        OutlinedButton(onClick = { showingShoppingList = false }, modifier = Modifier.weight(1f)) {
                            Text("Plan semanal")
                        }
                    }
                    if (showingShoppingList) {
                        Button(onClick = { showingShoppingList = true }, modifier = Modifier.weight(1f)) {
                            Text("Lista de compra")
                        }
                    } else {
                        OutlinedButton(onClick = { showingShoppingList = true }, modifier = Modifier.weight(1f)) {
                            Text("Lista de compra")
                        }
                    }
                }

                if (showingShoppingList) {
                    ShoppingListScreen(
                        items = buildShoppingList(plan),
                        checkedItems = checkedItems,
                        onCheckedChange = { item, checked ->
                            checkedItems = if (checked) checkedItems + item.key else checkedItems - item.key
                            storage.saveCheckedItems(checkedItems)
                        },
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Tu semana", style = MaterialTheme.typography.titleLarge)
                        OutlinedButton(onClick = { setPlan(emptyMap()) }) {
                            Text("Vaciar")
                        }
                    }
                    Text(
                        "Hemos cargado un menú de ejemplo. Puedes cambiarlo o vaciarlo.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        "Cantidades orientativas: ajústalas a tu hogar.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    weekDays.forEachIndexed { dayIndex, day ->
                        DayCard(
                            day = day,
                            dayIndex = dayIndex,
                            plan = plan,
                            onMealSelected = { key, recipeId ->
                                val next = plan.toMutableMap()
                                if (recipeId == null) next.remove(key) else next[key] = recipeId
                                setPlan(next)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCard(
    day: String,
    dayIndex: Int,
    plan: Map<String, String>,
    onMealSelected: (String, String?) -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(day, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            MealType.entries.forEach { mealType ->
                val slotKey = mealSlotKey(dayIndex, mealType)
                MealPicker(
                    label = mealType.label,
                    selectedRecipe = recipes.firstOrNull { it.id == plan[slotKey] },
                    onSelected = { recipeId -> onMealSelected(slotKey, recipeId) },
                )
            }
        }
    }
}

@Composable
private fun MealPicker(
    label: String,
    selectedRecipe: Recipe?,
    onSelected: (String?) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Box {
            OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
                Text(selectedRecipe?.name ?: "Elegir plato")
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                DropdownMenuItem(
                    text = { Text("Sin asignar") },
                    onClick = {
                        expanded = false
                        onSelected(null)
                    },
                )
                recipes.forEach { recipe ->
                    DropdownMenuItem(
                        text = { Text(recipe.name) },
                        onClick = {
                            expanded = false
                            onSelected(recipe.id)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun ShoppingListScreen(
    items: List<ShoppingItem>,
    checkedItems: Set<String>,
    onCheckedChange: (ShoppingItem, Boolean) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Lista de compra", style = MaterialTheme.typography.titleLarge)
        if (items.isEmpty()) {
            Text("Añade platos al plan y aquí aparecerán los ingredientes.")
            return@Column
        }

        val checkedCount = items.count { it.key in checkedItems }
        Text("$checkedCount de ${items.size} ingredientes marcados")
        HorizontalDivider()
        items.forEach { item ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(
                    checked = item.key in checkedItems,
                    onCheckedChange = { checked -> onCheckedChange(item, checked) },
                )
                Column(modifier = Modifier.padding(start = 4.dp)) {
                    Text(item.name, style = MaterialTheme.typography.bodyLarge)
                    Text("${formatQuantity(item.amount)} ${item.unit}", style = MaterialTheme.typography.bodyMedium)
                }
            }
            HorizontalDivider()
        }
        Spacer(modifier = Modifier.height(4.dp))
    }
}
