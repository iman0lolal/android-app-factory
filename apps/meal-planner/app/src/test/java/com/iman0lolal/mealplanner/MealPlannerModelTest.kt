package com.iman0lolal.mealplanner

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MealPlannerModelTest {
    @Test
    fun combinesTheSameIngredientAcrossPlannedMeals() {
        val plan = mapOf(
            "0_LUNCH" to "vegetable-rice",
            "1_LUNCH" to "lentils",
        )

        val onion = buildShoppingList(plan).single { it.name == "Cebolla" }
        val carrot = buildShoppingList(plan).single { it.name == "Zanahoria" }

        assertEquals(2.0, onion.amount, 0.0)
        assertEquals("ud.", onion.unit)
        assertEquals(3.0, carrot.amount, 0.0)
    }

    @Test
    fun ignoresUnknownRecipeIdsWhenBuildingShoppingList() {
        assertTrue(buildShoppingList(mapOf("0_LUNCH" to "missing-recipe")).isEmpty())
    }

    @Test
    fun emptyPlanHasNoShoppingItems() {
        assertTrue(buildShoppingList(emptyMap()).isEmpty())
    }

    @Test
    fun formatsWholeAndFractionalQuantitiesForSpanishUi() {
        assertEquals("3", formatQuantity(3.0))
        assertEquals("2,5", formatQuantity(2.5))
    }
}
