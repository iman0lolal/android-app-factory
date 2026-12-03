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
    val description: String,
    val cookMinutes: Int,
    val servings: Int,
    val imageRes: Int,
    val photoCredit: String,
    val photoSourceUrl: String,
    val photoLicense: String,
    val ingredients: List<Ingredient>,
    val steps: List<String>,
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
        description = "Arroz meloso con verduras tiernas, de esos que huelen a casa.",
        cookMinutes = 30,
        servings = 2,
        imageRes = R.drawable.arroz_verduras,
        photoCredit = "Juan Emilio Prades Bel · CC BY 4.0",
        photoSourceUrl = "https://commons.wikimedia.org/wiki/File:Arroz_con_verduras.jpg",
        photoLicense = "https://creativecommons.org/licenses/by/4.0/",
        ingredients = listOf(
            Ingredient("Arroz", 180.0, "g"),
            Ingredient("Zanahoria", 2.0, "ud."),
            Ingredient("Calabacín", 1.0, "ud."),
            Ingredient("Cebolla", 1.0, "ud."),
            Ingredient("Guisantes", 100.0, "g"),
            Ingredient("Caldo de verduras", 450.0, "ml"),
        ),
        steps = listOf(
            "Pica la cebolla y corta la zanahoria y el calabacín en trozos pequeños.",
            "Pocha la cebolla en una cazuela con un chorrito de aceite. Añade el resto de verduras.",
            "Incorpora el arroz y remueve un minuto para que se impregne.",
            "Vierte el caldo caliente y cocina a fuego suave hasta que el arroz esté tierno.",
        ),
    ),
    Recipe(
        id = "lentils",
        name = "Lentejas caseras",
        description = "Un guiso lento y calentito con zanahoria, patata y un toque de chorizo.",
        cookMinutes = 45,
        servings = 2,
        imageRes = R.drawable.lentejas,
        photoCredit = "Horacio Cambeiro · CC BY-SA 3.0",
        photoSourceUrl = "https://commons.wikimedia.org/wiki/File:Guiso_argentino_de_lentejas_servido_en_plato_de_porcelana_floral_azul,_preparado_con_lentejas_marca_%E2%80%9CLa_Granja%E2%80%9D,_carne_vacuna,_zanahorias,_cebolla,_ajo,_cilantro_y_especias,_acompa%C3%B1ado_con_pan_y_galletas_saladas.jpg",
        photoLicense = "https://creativecommons.org/licenses/by-sa/3.0/",
        ingredients = listOf(
            Ingredient("Lentejas", 200.0, "g"),
            Ingredient("Zanahoria", 1.0, "ud."),
            Ingredient("Patata", 1.0, "ud."),
            Ingredient("Cebolla", 1.0, "ud."),
            Ingredient("Chorizo", 100.0, "g"),
            Ingredient("Caldo", 600.0, "ml"),
        ),
        steps = listOf(
            "Pica la cebolla y corta la zanahoria y la patata en dados.",
            "Dora el chorizo unos minutos en una olla. Añade la cebolla y la zanahoria.",
            "Agrega las lentejas, la patata, una hoja de laurel y el caldo.",
            "Cuece a fuego suave hasta que las lentejas estén tiernas y el caldo, meloso.",
        ),
    ),
    Recipe(
        id = "tomato-pasta",
        name = "Pasta con tomate",
        description = "Pasta sencilla con tomate, albahaca y parmesano para una noche tranquila.",
        cookMinutes = 25,
        servings = 2,
        imageRes = R.drawable.pasta_tomate,
        photoCredit = "Luca Nebuloni · CC BY 2.0",
        photoSourceUrl = "https://commons.wikimedia.org/wiki/File:Pasta_with_tomatoes_(7148182009).jpg",
        photoLicense = "https://creativecommons.org/licenses/by/2.0/",
        ingredients = listOf(
            Ingredient("Pasta", 200.0, "g"),
            Ingredient("Tomate triturado", 300.0, "g"),
            Ingredient("Cebolla", 1.0, "ud."),
            Ingredient("Albahaca", 1.0, "manojo"),
            Ingredient("Parmesano", 30.0, "g"),
        ),
        steps = listOf(
            "Cuece la pasta en agua con sal siguiendo el tiempo del paquete.",
            "Pocha la cebolla picada y añade el tomate triturado.",
            "Cocina la salsa unos minutos y añade la albahaca.",
            "Mezcla con la pasta escurrida y termina con parmesano.",
        ),
    ),
    Recipe(
        id = "potato-omelette",
        name = "Tortilla de patata",
        description = "Jugosa, doradita y perfecta con pan y una ensalada al lado.",
        cookMinutes = 35,
        servings = 2,
        imageRes = R.drawable.tortilla_patata,
        photoCredit = "HuevosRotos1991 · CC0 1.0",
        photoSourceUrl = "https://commons.wikimedia.org/wiki/File:Spanish_Omelette_Broken_Eggs.jpg",
        photoLicense = "https://creativecommons.org/publicdomain/zero/1.0/",
        ingredients = listOf(
            Ingredient("Patata", 3.0, "ud."),
            Ingredient("Huevos", 4.0, "ud."),
            Ingredient("Cebolla", 1.0, "ud."),
        ),
        steps = listOf(
            "Pela las patatas y córtalas en láminas finas. Corta también la cebolla.",
            "Cocínalas despacio en una sartén con aceite hasta que estén blanditas.",
            "Bate los huevos, mézclalos con la patata escurrida y deja reposar un minuto.",
            "Cuaja la tortilla por ambos lados al gusto.",
        ),
    ),
    Recipe(
        id = "chickpea-salad",
        name = "Ensalada de garbanzos",
        description = "Fresca y crujiente, con tomate, pepino y un aliño de limón.",
        cookMinutes = 15,
        servings = 2,
        imageRes = R.drawable.ensalada_garbanzos,
        photoCredit = "FitTasteTic · CC BY-SA 2.0",
        photoSourceUrl = "https://commons.wikimedia.org/wiki/File:Colorful_healthy_Chickpea_Salad.jpg",
        photoLicense = "https://creativecommons.org/licenses/by-sa/2.0/",
        ingredients = listOf(
            Ingredient("Garbanzos cocidos", 400.0, "g"),
            Ingredient("Tomate", 2.0, "ud."),
            Ingredient("Pepino", 1.0, "ud."),
            Ingredient("Espinacas", 60.0, "g"),
            Ingredient("Limón", 1.0, "ud."),
        ),
        steps = listOf(
            "Escurre y enjuaga los garbanzos. Sécalos con un paño limpio.",
            "Corta el tomate y el pepino en dados y ponlos en una ensaladera.",
            "Añade los garbanzos y las espinacas.",
            "Aliña con limón, aceite de oliva, sal y pimienta justo antes de servir.",
        ),
    ),
    Recipe(
        id = "vegetable-stew",
        name = "Guiso de verduras",
        description = "Verduras de cuchara con patata, zanahoria y tomate.",
        cookMinutes = 40,
        servings = 2,
        imageRes = R.drawable.guiso_verduras,
        photoCredit = "Tiia Monto · CC BY-SA 3.0",
        photoSourceUrl = "https://commons.wikimedia.org/wiki/File:Vegetable_stew.jpg",
        photoLicense = "https://creativecommons.org/licenses/by-sa/3.0/",
        ingredients = listOf(
            Ingredient("Patata", 2.0, "ud."),
            Ingredient("Zanahoria", 2.0, "ud."),
            Ingredient("Calabacín", 1.0, "ud."),
            Ingredient("Tomate triturado", 200.0, "g"),
            Ingredient("Cebolla", 1.0, "ud."),
            Ingredient("Caldo de verduras", 400.0, "ml"),
        ),
        steps = listOf(
            "Corta todas las verduras en trozos parecidos.",
            "Pocha la cebolla en una olla y añade zanahoria, patata y calabacín.",
            "Incorpora el tomate y el caldo; tapa la olla.",
            "Cuece a fuego suave hasta que la patata esté tierna.",
        ),
    ),
    Recipe(
        id = "roast-chicken",
        name = "Pollo al horno",
        description = "Pollo dorado con patatas y limón, para poner al centro de la mesa.",
        cookMinutes = 50,
        servings = 2,
        imageRes = R.drawable.pollo_horno,
        photoCredit = "safaritravelplus · CC0 1.0",
        photoSourceUrl = "https://commons.wikimedia.org/wiki/File:Roast_Chicken_Hot_Plate.jpg",
        photoLicense = "https://creativecommons.org/publicdomain/zero/1.0/",
        ingredients = listOf(
            Ingredient("Pollo", 2.0, "cuartos"),
            Ingredient("Patata", 3.0, "ud."),
            Ingredient("Limón", 1.0, "ud."),
            Ingredient("Ajo", 2.0, "dientes"),
            Ingredient("Romero", 1.0, "ramita"),
        ),
        steps = listOf(
            "Calienta el horno a 200 °C. Corta las patatas en gajos.",
            "Pon el pollo y las patatas en una fuente con el limón y los ajos.",
            "Añade aceite, sal y romero. Hornea hasta que esté dorado y bien hecho.",
            "Deja reposar unos minutos antes de servir.",
        ),
    ),
    Recipe(
        id = "vegetable-curry",
        name = "Curry suave de verduras",
        description = "Verduras cremosas con especias suaves y arroz blanco.",
        cookMinutes = 30,
        servings = 2,
        imageRes = R.drawable.curry_verduras,
        photoCredit = "pelican · CC BY-SA 2.0",
        photoSourceUrl = "https://commons.wikimedia.org/wiki/File:Vegetable_curry_(3587163023).jpg",
        photoLicense = "https://creativecommons.org/licenses/by-sa/2.0/",
        ingredients = listOf(
            Ingredient("Arroz", 160.0, "g"),
            Ingredient("Patata", 1.0, "ud."),
            Ingredient("Zanahoria", 1.0, "ud."),
            Ingredient("Pimiento", 1.0, "ud."),
            Ingredient("Leche de coco", 200.0, "ml"),
            Ingredient("Cebolla", 1.0, "ud."),
        ),
        steps = listOf(
            "Pon el arroz a cocer en una cazuela aparte.",
            "Pica la cebolla y corta la patata, la zanahoria y el pimiento.",
            "Pocha la cebolla, añade las verduras y una cucharadita de curry suave.",
            "Vierte la leche de coco y cocina a fuego suave hasta que las verduras estén tiernas.",
        ),
    ),
    Recipe(
        id = "caprese-salad",
        name = "Ensalada caprese",
        description = "Tomate, mozzarella y albahaca con un buen aceite de oliva.",
        cookMinutes = 10,
        servings = 2,
        imageRes = R.drawable.ensalada_caprese,
        photoCredit = "Geoff Peters · CC BY 2.0",
        photoSourceUrl = "https://commons.wikimedia.org/wiki/File:Caprese_salad_(3124173264).jpg",
        photoLicense = "https://creativecommons.org/licenses/by/2.0/",
        ingredients = listOf(
            Ingredient("Tomate", 3.0, "ud."),
            Ingredient("Mozzarella", 200.0, "g"),
            Ingredient("Albahaca", 1.0, "manojo"),
            Ingredient("Aceite de oliva", 1.0, "cucharada"),
        ),
        steps = listOf(
            "Corta el tomate y la mozzarella en rodajas.",
            "Alterna las rodajas en un plato y reparte las hojas de albahaca.",
            "Aliña con aceite de oliva, sal y pimienta al momento de servir.",
        ),
    ),
    Recipe(
        id = "seafood-paella",
        name = "Paella de marisco",
        description = "Arroz sabroso con marisco, limón y el aroma del azafrán.",
        cookMinutes = 45,
        servings = 2,
        imageRes = R.drawable.paella,
        photoCredit = "Cragboom · dominio público",
        photoSourceUrl = "https://commons.wikimedia.org/wiki/File:Spanish_paella.jpg",
        photoLicense = "https://commons.wikimedia.org/wiki/File:Spanish_paella.jpg#Licensing",
        ingredients = listOf(
            Ingredient("Arroz", 180.0, "g"),
            Ingredient("Mejillones", 200.0, "g"),
            Ingredient("Gambas", 150.0, "g"),
            Ingredient("Caldo de pescado", 550.0, "ml"),
            Ingredient("Pimiento rojo", 1.0, "ud."),
            Ingredient("Tomate triturado", 150.0, "g"),
            Ingredient("Ajo", 2.0, "dientes"),
            Ingredient("Azafrán", 1.0, "pizca"),
        ),
        steps = listOf(
            "Limpia los mejillones y corta el pimiento en tiras.",
            "Sofríe el pimiento y el ajo picado. Añade el tomate y cocina unos minutos.",
            "Incorpora el arroz y el azafrán; vierte el caldo caliente.",
            "Añade el marisco y cocina a fuego medio hasta que el arroz esté tierno y haya absorbido el caldo.",
        ),
    ),
    Recipe(
        id = "lasagna",
        name = "Lasaña casera",
        description = "Capas de pasta, tomate y queso para una comida de domingo.",
        cookMinutes = 55,
        servings = 2,
        imageRes = R.drawable.lasana,
        photoCredit = "Jon Sullivan · dominio público",
        photoSourceUrl = "https://commons.wikimedia.org/wiki/File:Lasagna_food.jpg",
        photoLicense = "https://commons.wikimedia.org/wiki/File:Lasagna_food.jpg#Licensing",
        ingredients = listOf(
            Ingredient("Placas de lasaña", 6.0, "ud."),
            Ingredient("Carne picada", 250.0, "g"),
            Ingredient("Tomate triturado", 300.0, "g"),
            Ingredient("Cebolla", 1.0, "ud."),
            Ingredient("Bechamel", 250.0, "ml"),
            Ingredient("Queso rallado", 80.0, "g"),
        ),
        steps = listOf(
            "Pica la cebolla y sofríela. Añade la carne y cocina hasta que pierda el color rosado.",
            "Agrega el tomate y deja que la salsa espese a fuego suave.",
            "Alterna en una fuente capas de pasta, salsa y bechamel; termina con queso.",
            "Hornea a 190 °C hasta que la superficie esté dorada y deja reposar antes de cortar.",
        ),
    ),
    Recipe(
        id = "bean-tacos",
        name = "Tacos de frijoles y aguacate",
        description = "Tortillas calentitas con frijoles suaves, aguacate y lima.",
        cookMinutes = 25,
        servings = 2,
        imageRes = R.drawable.tacos,
        photoCredit = "Geoff Peters · CC BY 2.0",
        photoSourceUrl = "https://commons.wikimedia.org/wiki/File:Raw_food_tacos.jpg",
        photoLicense = "https://creativecommons.org/licenses/by/2.0/",
        ingredients = listOf(
            Ingredient("Tortillas de maíz", 6.0, "ud."),
            Ingredient("Frijoles negros cocidos", 240.0, "g"),
            Ingredient("Aguacate", 1.0, "ud."),
            Ingredient("Tomate", 1.0, "ud."),
            Ingredient("Lima", 1.0, "ud."),
            Ingredient("Yogur natural", 80.0, "g"),
        ),
        steps = listOf(
            "Calienta los frijoles en una sartén con comino, pimentón y una pizca de sal.",
            "Machaca el aguacate con unas gotas de lima y una pizca de sal.",
            "Calienta las tortillas y reparte los frijoles, el tomate picado y el aguacate.",
            "Termina con yogur y un poco más de lima.",
        ),
    ),
    Recipe(
        id = "quinoa-peppers",
        name = "Pimientos rellenos de quinoa",
        description = "Pimientos al horno con quinoa, tomate y queso desmenuzado.",
        cookMinutes = 40,
        servings = 2,
        imageRes = R.drawable.pimientos_rellenos,
        photoCredit = "MartinThoma · CC0 1.0",
        photoSourceUrl = "https://commons.wikimedia.org/wiki/File:Filled-pepper.jpg",
        photoLicense = "https://creativecommons.org/publicdomain/zero/1.0/",
        ingredients = listOf(
            Ingredient("Pimientos", 2.0, "ud."),
            Ingredient("Quinoa", 120.0, "g"),
            Ingredient("Tomate", 2.0, "ud."),
            Ingredient("Queso feta", 80.0, "g"),
            Ingredient("Cebolla", 1.0, "ud."),
        ),
        steps = listOf(
            "Cuece la quinoa y calienta el horno a 190 °C.",
            "Corta los pimientos por la mitad y quita las semillas.",
            "Mezcla la quinoa con tomate y cebolla picados y queso feta desmenuzado.",
            "Rellena los pimientos y hornéalos hasta que estén tiernos.",
        ),
    ),
    Recipe(
        id = "baked-salmon",
        name = "Salmón al horno con patata",
        description = "Una bandeja sencilla de salmón, patata y limón.",
        cookMinutes = 35,
        servings = 2,
        imageRes = R.drawable.salmon,
        photoCredit = "Donna Alvita · CC BY-SA 4.0",
        photoSourceUrl = "https://commons.wikimedia.org/wiki/File:Fish_Salmon_for_dinner.jpg",
        photoLicense = "https://creativecommons.org/licenses/by-sa/4.0/",
        ingredients = listOf(
            Ingredient("Salmón", 2.0, "lomos"),
            Ingredient("Patata", 2.0, "ud."),
            Ingredient("Limón", 1.0, "ud."),
            Ingredient("Eneldo", 1.0, "cucharadita"),
        ),
        steps = listOf(
            "Calienta el horno a 200 °C y corta las patatas en rodajas finas.",
            "Pon las patatas en una fuente con aceite y hornéalas 15 minutos.",
            "Añade el salmón con limón y eneldo; hornea hasta que esté hecho y jugoso.",
        ),
    ),
    Recipe(
        id = "spinach-quiche",
        name = "Quiche de espinacas",
        description = "Tarta salada dorada con espinacas y queso, rica también al día siguiente.",
        cookMinutes = 50,
        servings = 2,
        imageRes = R.drawable.quiche_espinacas,
        photoCredit = "Andy Li · CC0 1.0",
        photoSourceUrl = "https://commons.wikimedia.org/wiki/File:Spinach_Quiche_-_Julien_Plumart_2025-10-14.jpg",
        photoLicense = "https://creativecommons.org/publicdomain/zero/1.0/",
        ingredients = listOf(
            Ingredient("Masa quebrada", 1.0, "ud."),
            Ingredient("Espinacas", 120.0, "g"),
            Ingredient("Huevos", 3.0, "ud."),
            Ingredient("Nata", 150.0, "ml"),
            Ingredient("Queso rallado", 80.0, "g"),
        ),
        steps = listOf(
            "Coloca la masa en un molde y pínchala con un tenedor.",
            "Saltea las espinacas hasta que pierdan volumen y repártelas sobre la masa.",
            "Bate los huevos con la nata y el queso; viértelos en el molde.",
            "Hornea a 180 °C hasta que el centro cuaje y la superficie quede dorada.",
        ),
    ),
    Recipe(
        id = "meatballs",
        name = "Albóndigas con tomate",
        description = "Albóndigas tiernas en salsa de tomate para mojar pan.",
        cookMinutes = 45,
        servings = 2,
        imageRes = R.drawable.albondigas,
        photoCredit = "Juan Emilio Prades Bel · CC BY 4.0",
        photoSourceUrl = "https://commons.wikimedia.org/wiki/File:Meatballs_with_tomato_sauce_(Spain).jpg",
        photoLicense = "https://creativecommons.org/licenses/by/4.0/",
        ingredients = listOf(
            Ingredient("Carne picada", 300.0, "g"),
            Ingredient("Huevo", 1.0, "ud."),
            Ingredient("Pan rallado", 30.0, "g"),
            Ingredient("Tomate triturado", 400.0, "g"),
            Ingredient("Cebolla", 1.0, "ud."),
            Ingredient("Ajo", 1.0, "diente"),
        ),
        steps = listOf(
            "Mezcla la carne con el huevo, el pan rallado y una pizca de sal; forma bolas pequeñas.",
            "Dora las albóndigas por todos lados y resérvalas.",
            "Sofríe la cebolla y el ajo; añade el tomate y cocina 10 minutos.",
            "Devuelve las albóndigas a la salsa y guisa a fuego suave hasta que estén hechas.",
        ),
    ),
    Recipe(
        id = "minestrone",
        name = "Minestrone de verduras",
        description = "Sopa italiana de alubias, verduras y pasta para las noches frescas.",
        cookMinutes = 40,
        servings = 2,
        imageRes = R.drawable.minestrone,
        photoCredit = "HaJunkiyada · CC BY-SA 4.0",
        photoSourceUrl = "https://commons.wikimedia.org/wiki/File:Liat_Portal_for_Foodie_Disorder_-_Homemade_minestrone_soup.jpg",
        photoLicense = "https://creativecommons.org/licenses/by-sa/4.0/",
        ingredients = listOf(
            Ingredient("Alubias blancas cocidas", 240.0, "g"),
            Ingredient("Pasta corta", 100.0, "g"),
            Ingredient("Zanahoria", 1.0, "ud."),
            Ingredient("Apio", 1.0, "rama"),
            Ingredient("Tomate triturado", 200.0, "g"),
            Ingredient("Caldo de verduras", 700.0, "ml"),
        ),
        steps = listOf(
            "Corta la zanahoria y el apio en dados pequeños.",
            "Sofríelos unos minutos y añade el tomate y el caldo.",
            "Cuando hierva, incorpora la pasta y cuece el tiempo indicado en el paquete.",
            "Añade las alubias al final y calienta unos minutos más antes de servir.",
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

fun nextRecipe(
    likedRecipeIds: List<String>,
    passedRecipeIds: List<String>,
    recipeOrder: List<String> = recipes.map(Recipe::id),
): Recipe? {
    val likedIds = likedRecipeIds.toSet()
    val passedIds = passedRecipeIds.toSet()
    val recipeById = recipes.associateBy(Recipe::id)
    val orderedRecipes = (recipeOrder + recipes.map(Recipe::id))
        .distinct()
        .mapNotNull(recipeById::get)
    return orderedRecipes.firstOrNull { it.id !in likedIds && it.id !in passedIds }
        ?: passedRecipeIds.asSequence()
            .mapNotNull { id -> recipes.firstOrNull { it.id == id } }
            .firstOrNull { it.id !in likedIds }
}

fun buildMenuPlan(likedRecipeIds: List<String>, days: Int): Map<String, String> {
    if (days !in 1..weekDays.size) return emptyMap()
    val knownIds = recipes.map(Recipe::id).toSet()
    return likedRecipeIds
        .distinct()
        .filter(knownIds::contains)
        .take(days)
        .mapIndexed { index, recipeId -> mealSlotKey(index, MealType.LUNCH) to recipeId }
        .toMap()
}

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
