package com.iman0lolal.mealplanner

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class MealPlanStorage(context: Context) {
    private val preferences = context.getSharedPreferences("meal_planner", Context.MODE_PRIVATE)

    fun loadPlan(): Map<String, String> {
        val saved = preferences.getString(PLAN_KEY, null) ?: return sampleMealPlan
        return runCatching {
            val json = JSONObject(saved)
            buildMap {
                val keys = json.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val recipeId = json.optString(key)
                    if (recipes.any { it.id == recipeId }) put(key, recipeId)
                }
            }
        }.getOrDefault(sampleMealPlan)
    }

    fun savePlan(plan: Map<String, String>) {
        val json = JSONObject()
        plan.forEach { (slot, recipeId) ->
            if (recipes.any { it.id == recipeId }) json.put(slot, recipeId)
        }
        preferences.edit().putString(PLAN_KEY, json.toString()).apply()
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

    private companion object {
        const val PLAN_KEY = "weekly_plan"
        const val CHECKED_KEY = "checked_shopping_items"
    }
}
