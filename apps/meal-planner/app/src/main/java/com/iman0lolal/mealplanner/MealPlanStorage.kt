package com.iman0lolal.mealplanner

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class MealPlanStorage(context: Context) {
    private val preferences = context.getSharedPreferences("meal_planner", Context.MODE_PRIVATE)

    fun loadPlan(): Map<String, String> {
        val saved = preferences.getString(PLAN_KEY, null) ?: return emptyMap()
        val plan = runCatching {
            val json = JSONObject(saved)
            buildMap {
                val keys = json.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val recipeId = json.optString(key)
                    if (recipes.any { it.id == recipeId }) put(key, recipeId)
                }
            }
        }.getOrDefault(emptyMap())
        // Earlier prototypes wrote this exact sample menu on first launch.
        // Migrate only that untouched demo so the new discovery flow starts clean.
        return if (plan == sampleMealPlan) emptyMap() else plan
    }

    fun savePlan(plan: Map<String, String>) {
        val json = JSONObject()
        plan.forEach { (slot, recipeId) ->
            if (recipes.any { it.id == recipeId }) json.put(slot, recipeId)
        }
        preferences.edit().putString(PLAN_KEY, json.toString()).apply()
    }

    fun loadMenuDays(): Int = preferences.getInt(MENU_DAYS_KEY, DEFAULT_MENU_DAYS).coerceIn(1, weekDays.size)

    fun saveMenuDays(days: Int) {
        preferences.edit().putInt(MENU_DAYS_KEY, days.coerceIn(1, weekDays.size)).apply()
    }

    fun loadLikedRecipeIds(): List<String> = loadRecipeIds(LIKED_KEY)

    fun saveLikedRecipeIds(recipeIds: List<String>) = saveRecipeIds(LIKED_KEY, recipeIds)

    fun loadPassedRecipeIds(): List<String> = loadRecipeIds(PASSED_KEY)

    fun savePassedRecipeIds(recipeIds: List<String>) = saveRecipeIds(PASSED_KEY, recipeIds)

    fun loadDeckOrder(): List<String> {
        val saved = preferences.getString(DECK_ORDER_KEY, null) ?: return emptyList()
        val order = runCatching {
            val json = JSONArray(saved)
            buildList {
                for (index in 0 until json.length()) {
                    val id = json.getString(index)
                    if (recipes.any { it.id == id } && id !in this) add(id)
                }
            }
        }.getOrDefault(emptyList())
        return order + recipes.map(Recipe::id).filterNot(order::contains)
    }

    fun saveDeckOrder(recipeIds: List<String>) {
        val knownIds = recipes.map(Recipe::id).toSet()
        val json = JSONArray()
        recipeIds.distinct().filter(knownIds::contains).forEach(json::put)
        preferences.edit().putString(DECK_ORDER_KEY, json.toString()).apply()
    }

    fun loadCheckedItems(): Set<String> {
        val saved = preferences.getString(CHECKED_KEY, null) ?: return emptySet()
        return runCatching {
            val json = JSONArray(saved)
            buildSet {
                for (index in 0 until json.length()) add(json.getString(index))
            }
        }.getOrDefault(emptySet())
    }

    fun saveCheckedItems(checkedItems: Set<String>) {
        val json = JSONArray()
        checkedItems.sorted().forEach(json::put)
        preferences.edit().putString(CHECKED_KEY, json.toString()).apply()
    }

    private fun loadRecipeIds(key: String): List<String> {
        val saved = preferences.getString(key, null) ?: return emptyList()
        return runCatching {
            val json = JSONArray(saved)
            buildList {
                for (index in 0 until json.length()) {
                    val id = json.getString(index)
                    if (recipes.any { it.id == id } && id !in this) add(id)
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun saveRecipeIds(key: String, recipeIds: List<String>) {
        val knownIds = recipes.map(Recipe::id).toSet()
        val json = JSONArray()
        recipeIds.distinct().filter(knownIds::contains).forEach(json::put)
        preferences.edit().putString(key, json.toString()).apply()
    }

    private companion object {
        const val PLAN_KEY = "weekly_plan"
        const val CHECKED_KEY = "checked_shopping_items"
        const val MENU_DAYS_KEY = "menu_days"
        const val LIKED_KEY = "liked_recipe_ids"
        const val PASSED_KEY = "passed_recipe_ids"
        const val DECK_ORDER_KEY = "deck_order_ids"
        const val DEFAULT_MENU_DAYS = 3
    }
}
