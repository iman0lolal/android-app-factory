package com.iman0lolal.mealplanner

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

private val Cream = Color(0xFFF7F2E8)
private val CardCream = Color(0xFFFFFCF6)
private val Ink = Color(0xFF342F28)
private val MutedInk = Color(0xFF786F64)
private val Olive = Color(0xFF626D4D)
private val Terracotta = Color(0xFFB9684E)
private val PaleOlive = Color(0xFFE7EBDD)
private val PaleTerracotta = Color(0xFFF2DFD7)
private val Honey = Color(0xFFE9C987)

private val cozyColors = lightColorScheme(
    primary = Olive,
    onPrimary = Color.White,
    secondary = Terracotta,
    onSecondary = Color.White,
    background = Cream,
    onBackground = Ink,
    surface = CardCream,
    onSurface = Ink,
    surfaceVariant = PaleOlive,
    onSurfaceVariant = MutedInk,
)

private enum class AppScreen { SETUP, SWIPE, MENU, SHOPPING, RECIPE }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = true
        setContent { MesaMiaApp() }
    }
}

@Composable
private fun MesaMiaApp() {
    val context = LocalContext.current.applicationContext
    val storage = remember(context) { MealPlanStorage(context) }
    var plan by remember(storage) { mutableStateOf(storage.loadPlan()) }
    var checkedItems by remember(storage) { mutableStateOf(storage.loadCheckedItems()) }
    val savedPlan = remember(storage) { storage.loadPlan() }
    var menuDays by remember(storage) {
        mutableIntStateOf(savedPlan.size.takeIf { it > 0 } ?: storage.loadMenuDays())
    }
    var likedIds by remember(storage) { mutableStateOf(storage.loadLikedRecipeIds()) }
    var passedIds by remember(storage) { mutableStateOf(storage.loadPassedRecipeIds()) }
    var deckOrderIds by remember(storage) { mutableStateOf(storage.loadDeckOrder()) }
    var selectedRecipeId by remember { mutableStateOf<String?>(null) }
    var screen by remember(storage) {
        mutableStateOf(
            when {
                storage.loadPlan().isNotEmpty() -> AppScreen.MENU
                storage.loadLikedRecipeIds().isNotEmpty() || storage.loadPassedRecipeIds().isNotEmpty() -> AppScreen.SWIPE
                else -> AppScreen.SETUP
            },
        )
    }
    val plannedRecipe = recipes.firstOrNull { it.id == selectedRecipeId }

    fun startDiscovery() {
        likedIds = emptyList()
        passedIds = emptyList()
        deckOrderIds = recipes.shuffled().map(Recipe::id)
        storage.saveLikedRecipeIds(likedIds)
        storage.savePassedRecipeIds(passedIds)
        storage.saveDeckOrder(deckOrderIds)
        screen = AppScreen.SWIPE
    }

    fun voteForCurrentRecipe(like: Boolean) {
        if (likedIds.size >= menuDays) return
        val current = nextRecipe(likedIds, passedIds, deckOrderIds) ?: return
        if (like) {
            likedIds = likedIds + current.id
            storage.saveLikedRecipeIds(likedIds)
        } else {
            passedIds = (passedIds - current.id) + current.id
            storage.savePassedRecipeIds(passedIds)
        }
    }

    fun createMenu() {
        val nextPlan = buildMenuPlan(likedIds, menuDays)
        if (nextPlan.size != menuDays) return
        plan = nextPlan
        storage.savePlan(nextPlan)
        checkedItems = emptySet()
        storage.saveCheckedItems(checkedItems)
        screen = AppScreen.MENU
    }

    fun goBack() {
        screen = when (screen) {
            AppScreen.RECIPE -> AppScreen.MENU
            AppScreen.SHOPPING -> AppScreen.MENU
            AppScreen.MENU -> AppScreen.SETUP
            AppScreen.SWIPE -> AppScreen.SETUP
            AppScreen.SETUP -> AppScreen.SETUP
        }
    }

    BackHandler(enabled = screen != AppScreen.SETUP) { goBack() }

    MaterialTheme(colorScheme = cozyColors) {
        Surface(modifier = Modifier.fillMaxSize(), color = Cream) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                BrandHeader(
                    onBack = if (screen == AppScreen.SETUP) null else ::goBack,
                )

                when (screen) {
                    AppScreen.SETUP -> SetupScreen(
                        selectedDays = menuDays,
                        onDaysSelected = {
                            menuDays = it
                            storage.saveMenuDays(it)
                        },
                        onStart = ::startDiscovery,
                    )

                    AppScreen.SWIPE -> DiscoveryScreen(
                        selectedDays = menuDays,
                        likedCount = likedIds.size,
                        currentRecipe = if (likedIds.size < menuDays) nextRecipe(likedIds, passedIds, deckOrderIds) else null,
                        isLooping = likedIds.size < menuDays &&
                            recipes.none { it.id !in likedIds && it.id !in passedIds },
                        onVote = ::voteForCurrentRecipe,
                        onCreateMenu = ::createMenu,
                    )

                    AppScreen.MENU -> MenuScreen(
                        plan = plan,
                        selectedDays = menuDays,
                        onOpenRecipe = { recipeId ->
                            selectedRecipeId = recipeId
                            screen = AppScreen.RECIPE
                        },
                        onShoppingList = { screen = AppScreen.SHOPPING },
                        onChangeSelection = ::startDiscovery,
                    )

                    AppScreen.SHOPPING -> ShoppingListScreen(
                        items = buildShoppingList(plan),
                        checkedItems = checkedItems,
                        onCheckedChange = { item, checked ->
                            checkedItems = if (checked) checkedItems + item.key else checkedItems - item.key
                            storage.saveCheckedItems(checkedItems)
                        },
                    )

                    AppScreen.RECIPE -> plannedRecipe?.let { recipe ->
                        RecipeDetailScreen(recipe = recipe)
                    }
                }
            }
        }
    }
}

@Composable
private fun BrandHeader(onBack: (() -> Unit)?) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                "mesa mía",
                color = Olive,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
            )
            Text("COCINA DE CASA", color = MutedInk, fontSize = 9.sp, letterSpacing = 2.sp)
        }
        if (onBack != null) {
            TextButton(onClick = onBack) { Text("Volver", color = Olive) }
        }
    }
}

@Composable
private fun SetupScreen(
    selectedDays: Int,
    onDaysSelected: (Int) -> Unit,
    onStart: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = PaleOlive,
            shape = RoundedCornerShape(28.dp),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 22.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("MENOS PENSAR. MÁS DISFRUTAR.", color = Olive, fontSize = 10.sp, letterSpacing = 1.5.sp)
                Text(
                    "Una semana rica,\na tu manera.",
                    style = MaterialTheme.typography.headlineLarge.copy(fontFamily = FontFamily.Serif),
                    color = Ink,
                    lineHeight = 38.sp,
                )
                Text(
                    "Elige los platos que te apetecen. Nosotros te dejamos el menú y la compra listos.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MutedInk,
                )
            }
        }

        Text("¿Para cuántos días cocinamos?", style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Serif))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(3, 5, 7).forEach { days ->
                val selected = days == selectedDays
                Surface(
                    modifier = Modifier.weight(1f).clickable { onDaysSelected(days) },
                    shape = RoundedCornerShape(20.dp),
                    color = if (selected) Olive else CardCream,
                    shadowElevation = if (selected) 3.dp else 0.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(1.dp),
                    ) {
                        Text("$days", color = if (selected) Color.White else Ink, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                        Text("días", color = if (selected) Color.White else MutedInk, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        Text("Platos sencillos, fotos de verdad y una lista que se hace sola.", color = MutedInk, style = MaterialTheme.typography.bodyMedium)
        Button(
            onClick = onStart,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
        ) {
            Text("Elegir mis platos  →", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        Text("Sin cuenta · Tus datos se quedan en este dispositivo", color = MutedInk, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun DiscoveryScreen(
    selectedDays: Int,
    likedCount: Int,
    currentRecipe: Recipe?,
    isLooping: Boolean,
    onVote: (Boolean) -> Unit,
    onCreateMenu: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            "¿Qué te apetece?",
            style = MaterialTheme.typography.headlineMedium.copy(fontFamily = FontFamily.Serif),
            color = Ink,
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("$likedCount de $selectedDays platos elegidos", color = Olive, fontWeight = FontWeight.SemiBold)
            Text("Desliza sí → · ← paso", color = MutedInk, style = MaterialTheme.typography.labelMedium)
        }
        CozyProgress(progress = (likedCount.toFloat() / selectedDays).coerceIn(0f, 1f))

        if (isLooping) {
            Text(
                "Ya has pasado por todos: vuelven los que descartaste hasta completar tus $selectedDays platos.",
                color = MutedInk,
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        if (currentRecipe != null) {
            SwipeRecipeCard(recipe = currentRecipe, onVote = onVote)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { onVote(false) },
                    modifier = Modifier.weight(1f).height(54.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Terracotta),
                ) { Text("←  Paso") }
                Button(
                    onClick = { onVote(true) },
                    modifier = Modifier.weight(1.25f).height(54.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Olive),
                ) { Text("Me apetece  ♥") }
            }
        } else {
            Card(
                colors = CardDefaults.cardColors(containerColor = PaleTerracotta),
                shape = RoundedCornerShape(24.dp),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        if (likedCount >= selectedDays) "¡Tu selección está lista!" else "No hay más platos en este catálogo",
                        style = MaterialTheme.typography.titleLarge,
                        color = Ink,
                    )
                    Text(
                        if (likedCount >= selectedDays) "Tu selección está lista para convertirse en menú."
                        else "Has elegido $likedCount de $selectedDays. Añade más platos al catálogo para poder continuar.",
                        color = MutedInk,
                    )
                }
            }
        }

        if (likedCount >= selectedDays) {
            Button(
                onClick = onCreateMenu,
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(18.dp),
            ) { Text("Montar mi menú  ✨", fontSize = 16.sp) }
        }
    }
}

@Composable
private fun SwipeRecipeCard(recipe: Recipe, onVote: (Boolean) -> Unit) {
    var dragX by remember(recipe.id) { mutableFloatStateOf(0f) }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                translationX = dragX
                rotationZ = (dragX / 32f).coerceIn(-14f, 14f)
            }
            .pointerInput(recipe.id) {
                detectDragGestures(
                    onDragEnd = {
                        when {
                            dragX > 120f -> onVote(true)
                            dragX < -120f -> onVote(false)
                        }
                        dragX = 0f
                    },
                    onDragCancel = { dragX = 0f },
                ) { change, amount ->
                    change.consume()
                    dragX += amount.x
                }
            },
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = CardCream),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Column {
            Box {
                Image(
                    painter = painterResource(recipe.imageRes),
                    contentDescription = recipe.name,
                    modifier = Modifier.fillMaxWidth().height(280.dp).clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
                    contentScale = ContentScale.Crop,
                )
                Surface(
                    modifier = Modifier.align(Alignment.TopStart).padding(14.dp),
                    color = CardCream.copy(alpha = 0.94f),
                    shape = CircleShape,
                ) {
                    Text("${recipe.cookMinutes} min  ·  ${recipe.servings} raciones", modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), color = Ink, style = MaterialTheme.typography.labelMedium)
                }
                if (dragX > 70f) VoteStamp("SÍ, QUÉ RICO", Olive, Modifier.align(Alignment.TopStart).padding(18.dp).padding(top = 48.dp))
                if (dragX < -70f) VoteStamp("HOY NO", Terracotta, Modifier.align(Alignment.TopEnd).padding(18.dp).padding(top = 48.dp))
            }
            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text(recipe.name, style = MaterialTheme.typography.headlineSmall.copy(fontFamily = FontFamily.Serif), color = Ink, fontWeight = FontWeight.SemiBold)
                Text(recipe.description, color = MutedInk, style = MaterialTheme.typography.bodyMedium)
                Text("Lleva: ${recipe.ingredients.take(3).joinToString { it.name.lowercase() }}", color = Olive, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun VoteStamp(label: String, color: Color, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, color = color.copy(alpha = 0.92f), shape = RoundedCornerShape(12.dp)) {
        Text(label, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
    }
}

@Composable
private fun CozyProgress(progress: Float) {
    Box(modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape).background(PaleOlive)) {
        Box(modifier = Modifier.fillMaxWidth(progress).fillMaxHeight().clip(CircleShape).background(Terracotta))
    }
}

@Composable
private fun MenuScreen(
    plan: Map<String, String>,
    selectedDays: Int,
    onOpenRecipe: (String) -> Unit,
    onShoppingList: () -> Unit,
    onChangeSelection: () -> Unit,
) {
    val days = weekDays.indices.mapNotNull { index ->
        plan[mealSlotKey(index, MealType.LUNCH)]?.let { id -> recipes.firstOrNull { it.id == id }?.let { weekDays[index] to it } }
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Tu menú rico", style = MaterialTheme.typography.headlineMedium.copy(fontFamily = FontFamily.Serif), color = Ink)
        Text("$selectedDays días elegidos por ti. Toca un plato para ver cómo se prepara.", color = MutedInk)

        if (days.isEmpty()) {
            Card(colors = CardDefaults.cardColors(containerColor = PaleOlive), shape = RoundedCornerShape(22.dp)) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Empecemos por lo que te apetece", style = MaterialTheme.typography.titleLarge)
                    Text("Elige la duración y desliza algunos platos para montar tu primer menú.", color = MutedInk)
                    Button(onClick = onChangeSelection, shape = RoundedCornerShape(16.dp)) { Text("Descubrir platos") }
                }
            }
        } else {
            days.forEach { (day, recipe) ->
                MenuRecipeRow(day = day, recipe = recipe, onClick = { onOpenRecipe(recipe.id) })
            }
            Button(
                onClick = onShoppingList,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Terracotta),
            ) { Text("Preparar mi lista de compra  →", fontSize = 16.sp) }
        }

        OutlinedButton(onClick = onChangeSelection, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
            Text(if (days.isEmpty()) "Empezar" else "Cambiar platos")
        }
    }
}

@Composable
private fun MenuRecipeRow(day: String, recipe: Recipe, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = CardCream),
        shape = RoundedCornerShape(21.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp),
        ) {
            Image(
                painter = painterResource(recipe.imageRes),
                contentDescription = null,
                modifier = Modifier.size(74.dp).clip(RoundedCornerShape(17.dp)),
                contentScale = ContentScale.Crop,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(day, color = Terracotta, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Text(recipe.name, color = Ink, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text("${recipe.cookMinutes} min · Ver receta  →", color = MutedInk, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun RecipeDetailScreen(recipe: Recipe) {
    val context = LocalContext.current
    Column(verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Image(
            painter = painterResource(recipe.imageRes),
            contentDescription = recipe.name,
            modifier = Modifier.fillMaxWidth().height(230.dp).clip(RoundedCornerShape(26.dp)),
            contentScale = ContentScale.Crop,
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetaPill("◷  ${recipe.cookMinutes} min", PaleOlive)
            MetaPill("♡  ${recipe.servings} raciones", PaleTerracotta)
        }
        Text(recipe.name, style = MaterialTheme.typography.headlineMedium.copy(fontFamily = FontFamily.Serif), color = Ink)
        Text(recipe.description, color = MutedInk, style = MaterialTheme.typography.bodyLarge)
        Text("Lo que necesitas", style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Serif), color = Ink)
        Card(colors = CardDefaults.cardColors(containerColor = CardCream), shape = RoundedCornerShape(20.dp)) {
            Column(modifier = Modifier.fillMaxWidth().padding(15.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                recipe.ingredients.forEach { ingredient ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("•  ${ingredient.name}", color = Ink)
                        Text("${formatQuantity(ingredient.amount)} ${ingredient.unit}", color = Olive, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        Text("A cocinar", style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Serif), color = Ink)
        recipe.steps.forEachIndexed { index, step ->
            Row(horizontalArrangement = Arrangement.spacedBy(11.dp), verticalAlignment = Alignment.Top) {
                Surface(color = Honey, shape = CircleShape, modifier = Modifier.size(27.dp)) {
                    Box(contentAlignment = Alignment.Center) { Text("${index + 1}", color = Ink, fontWeight = FontWeight.Bold) }
                }
                Text(step, modifier = Modifier.weight(1f), color = Ink, style = MaterialTheme.typography.bodyMedium)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = PaleOlive), shape = RoundedCornerShape(18.dp)) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Foto: ${recipe.photoCredit}", style = MaterialTheme.typography.labelMedium, color = MutedInk)
                Row {
                    TextButton(onClick = { openLink(context, recipe.photoSourceUrl) }) { Text("Ver fuente") }
                    TextButton(onClick = { openLink(context, recipe.photoLicense) }) { Text("Ver licencia") }
                }
            }
        }
    }
}

private fun openLink(context: android.content.Context, url: String) {
    runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
}

@Composable
private fun MetaPill(label: String, color: Color) {
    Surface(color = color, shape = CircleShape) {
        Text(label, modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp), color = Ink, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun ShoppingListScreen(
    items: List<ShoppingItem>,
    checkedItems: Set<String>,
    onCheckedChange: (ShoppingItem, Boolean) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("La compra, sin vueltas", style = MaterialTheme.typography.headlineMedium.copy(fontFamily = FontFamily.Serif), color = Ink)
        if (items.isEmpty()) {
            Card(colors = CardDefaults.cardColors(containerColor = PaleOlive), shape = RoundedCornerShape(22.dp)) {
                Text("Primero elige algunos platos y aquí aparecerán todos sus ingredientes.", modifier = Modifier.padding(18.dp), color = MutedInk)
            }
            return@Column
        }
        val checkedCount = items.count { it.key in checkedItems }
        Text("$checkedCount de ${items.size} ingredientes en la cesta", color = Olive, fontWeight = FontWeight.SemiBold)
        CozyProgress(progress = if (items.isEmpty()) 0f else checkedCount.toFloat() / items.size)
        Card(colors = CardDefaults.cardColors(containerColor = CardCream), shape = RoundedCornerShape(22.dp)) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp)) {
                items.forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = item.key in checkedItems,
                            onCheckedChange = { checked -> onCheckedChange(item, checked) },
                            colors = CheckboxDefaults.colors(checkedColor = Terracotta),
                        )
                        Text(item.name, modifier = Modifier.weight(1f), color = Ink, fontWeight = FontWeight.Medium)
                        Text("${formatQuantity(item.amount)} ${item.unit}", color = MutedInk, style = MaterialTheme.typography.labelLarge)
                    }
                    if (index < items.lastIndex) {
                        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Cream))
                    }
                }
            }
        }
        Text("Las cantidades suman lo que necesitas para todos los platos del menú.", color = MutedInk, style = MaterialTheme.typography.bodySmall)
    }
}
