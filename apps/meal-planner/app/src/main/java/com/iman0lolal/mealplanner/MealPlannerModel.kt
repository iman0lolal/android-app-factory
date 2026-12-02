package com.iman0lolal.mealplanner

import java.util.Locale

enum class MealType(val label: String) {
    LUNCH("Comida"),
    DINNER("Cena"),
}

data class Ingredient(
    val name: String,
    val amount: Double,
    val unit: String,
)

data class Recipe(
    val id: String,
    val name: String,
    val ingredients: List<Ingredient>,
)

data class ShoppingItem(
    val key: String,
    val name: String,
    val amount: Double,
    val unit: String,
)

val weekDays = listOf("Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo")

val recipes = listOf(
    Recipe(
        id = "vegetable-rice",
        name = "Arroz con verduras",
        ingredients = listOf(
            Ingredient("Arroz", 180.0, "g"),
            Ingredient("Zanahoria", 2.0, "ud."),
            Ingredient("Calabacín", 1.0, "ud."),
            Ingredient("Cebolla", 1.0, "ud."),
        ),
    ),
    Recipe(
        id = "lentils",
        name = "Lentejas con verduras",
        ingredients = listOf(
            Ingredient("Lentejas", 200.0, "g"),
            Ingredient("Zanahoria", 1.0, "ud."),
            Ingredient("Patata", 1.0, "ud."),
            Ingredient("Cebolla", 1.0, "ud."),
        ),
    ),
    Recipe(
        id = "tomato-pasta",
        name = "Pasta con tomate",
        ingredients = listOf(
            Ingredient("Pasta", 200.0, "g"),
            Ingredient("Tomate triturado", 300.0, "g"),
            Ingredient("Cebolla", 1.0, "ud."),
        ),
    ),
    Recipe(
        id = "potato-omelette",
        name = "Tortilla de patata",
        ingredients = listOf(
            Ingredient("Patata", 3.0, "ud."),
            Ingredient("Huevos", 4.0, "ud."),
            Ingredient("Cebolla", 1.0, "ud."),
        ),
    ),
    Recipe(
        id = "chickpea-salad",
        name = "Ensalada de garbanzos",
        ingredients = listOf(
            Ingredient("Garbanzos cocidos", 400.0, "g"),
            Ingredient("Tomate", 2.0, "ud."),
            Ingredient("Pepino", 1.0, "ud."),
        ),
    ),
)

val sampleMealPlan = mapOf(
    "0_LUNCH" to "vegetable-rice",
    "1_LUNCH" to "lentils",
    "2_LUNCH" to "tomato-pasta",
    "3_LUNCH" to "potato-omelette",
    "4_LUNCH" to "chickpea-salad",
)

fun mealSlotKey(dayIndex: Int, mealType: MealType): String = "${dayIndex}_${mealType.name}"

fun buildShoppingList(plan: Map<String, String>): List<ShoppingItem> {
    data class Total(var name: String, var amount: Double, val unit: String)

    val recipeById = recipes.associateBy(Recipe::id)
    val totals = linkedMapOf<Pair<String, String>, Total>()
    plan.values.mapNotNull(recipeById::get).forEach { recipe ->
        recipe.ingredients.forEach { ingredient ->
            val normalizedName = ingredient.name.trim().lowercase(Locale.ROOT)
            val key = normalizedName to ingredient.unit
            val total = totals.getOrPut(key) {
                Total(ingredient.name, 0.0, ingredient.unit)
            }
            total.amount += ingredient.amount
        }
    }

    return totals.map { (key, total) ->
        ShoppingItem(
            key = "${key.first}|${key.second}",
            name = total.name,
            amount = total.amount,
            unit = total.unit,
        )
    }.sortedBy { it.name.lowercase(Locale.ROOT) }
}

fun formatQuantity(amount: Double): String {
    val raw = if (amount % 1.0 == 0.0) amount.toLong().toString() else amount.toString()
    return raw.replace('.', ',')
}
