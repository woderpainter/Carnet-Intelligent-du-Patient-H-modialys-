package com.example.ui.screens

import com.example.util.AppStrings
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.domain.DialysisFoodDatabase
import com.example.data.domain.DialysisFoodItem
import com.example.data.domain.DialysisRecipeSuggestion
import com.example.data.domain.FoodSafetyLevel
import com.example.data.local.DailyLogEntity
import com.example.data.local.MealItemEntity
import com.example.ui.components.HydrationGauge
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GlassBorderColor
import com.example.ui.theme.PrimaryOcean
import com.example.ui.theme.SecondaryWater
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningAmber
import com.example.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Data model for individual drink logs of the day
data class FluidLogEntry(
    val id: String = java.util.UUID.randomUUID().toString(),
    val timestamp: String,
    val name: String,
    val amountMl: Int,
    val category: String // "water", "coffee", "soup", "ice", "other"
)

@Composable
fun HydrationScreen(
    viewModel: MainViewModel
) {
    val dailyLogs by viewModel.dailyLogs.collectAsState()
    val profile by viewModel.profile.collectAsState()
    val currentLang by viewModel.currentLanguage.collectAsState()
    val latestLog = dailyLogs.firstOrNull()

    val targetFluid = profile?.targetDailyFluidMl ?: 750
    val diuresisMl = latestLog?.diuresisMl ?: 300
    val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    // In-memory list of today's drink entries for fine-grained breakdown
    val drinkEntries = remember {
        mutableStateListOf(
            FluidLogEntry(timestamp = "08:15", name = "Eau du matin", amountMl = 150, category = "water"),
            FluidLogEntry(timestamp = "09:30", name = "Café avec traitement", amountMl = 100, category = "coffee"),
            FluidLogEntry(timestamp = "12:45", name = "Bouillon léger", amountMl = 150, category = "soup"),
            FluidLogEntry(timestamp = "15:20", name = "Glaçon citron", amountMl = 50, category = "ice")
        )
    }

    val totalLoggedMl = drinkEntries.sumOf { it.amountMl }
    val currentFluid = if (drinkEntries.isNotEmpty()) totalLoggedMl else (latestLog?.fluidsDrunkMl ?: 450)

    val remainingMl = targetFluid - currentFluid
    val isOverGoal = currentFluid > targetFluid
    val isNearGoal = currentFluid > (targetFluid * 0.85f) && !isOverGoal
    val progressRatio = (currentFluid.toFloat() / targetFluid.toFloat()).coerceIn(0f, 1f)

    // Calculated weight gain estimation from fluid (1000 ml = 1.0 kg)
    val estimatedWeightGainKg = currentFluid / 1000.0

    // Modal state for custom goal edit
    var showGoalDialog by remember { mutableStateOf(false) }
    var tempGoalInput by remember { mutableFloatStateOf(targetFluid.toFloat()) }

    // Custom logger state
    var selectedCategory by remember { mutableStateOf("water") }
    var customVolumeMl by remember { mutableFloatStateOf(150f) }
    var customNote by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Screen Header
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = AppStrings.hydrationTitle(currentLang),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = PrimaryOcean,
                    fontSize = 20.sp
                )
            )
            Text(
                text = AppStrings.hydrationSubtitle(currentLang),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp
                )
            )
        }

        // Daily Goal & Fluid Allowance Card
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.5.dp, PrimaryOcean.copy(alpha = 0.3f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = PrimaryOcean.copy(alpha = 0.12f),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.WaterDrop, contentDescription = null, tint = PrimaryOcean)
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = AppStrings.dailyGoal(currentLang),
                                style = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                            Text(
                                text = "$targetFluid mL / jour",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, color = PrimaryOcean)
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            tempGoalInput = targetFluid.toFloat()
                            showGoalDialog = true
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, PrimaryOcean.copy(alpha = 0.5f))
                    ) {
                        Text(AppStrings.editGoal(currentLang), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Breakdown: Base Allowance + Diuresis
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PrimaryOcean.copy(alpha = 0.05f), RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "💡 Formule Dialyse : 500 mL (base) + Diurèse ($diuresisMl mL)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp
                            )
                        )
                        Text(
                            text = AppStrings.idwgWeightGainImpact(currentLang, estimatedWeightGainKg),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isOverGoal) DangerRed else PrimaryOcean,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        )
                    }
                }
            }
        }

        // Main Circular Hydration Gauge & Progress Status
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, GlassBorderColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HydrationGauge(
                    currentMl = currentFluid,
                    targetMl = targetFluid,
                    modifier = Modifier.size(190.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Status Pill
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = when {
                        isOverGoal -> DangerRed.copy(alpha = 0.15f)
                        isNearGoal -> WarningAmber.copy(alpha = 0.15f)
                        else -> SuccessGreen.copy(alpha = 0.15f)
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = when {
                                isOverGoal -> Icons.Default.Warning
                                isNearGoal -> Icons.Default.Info
                                else -> Icons.Default.CheckCircle
                            },
                            contentDescription = null,
                            tint = when {
                                isOverGoal -> DangerRed
                                isNearGoal -> WarningAmber
                                else -> SuccessGreen
                            },
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                isOverGoal -> "⚠️ " + AppStrings.exceeded(currentLang) + " (+${currentFluid - targetFluid} mL)"
                                isNearGoal -> "🟡 Attention : Proche du plafond autorisé"
                                else -> "🟢 Consommation sûre (${(progressRatio * 100).toInt()}%)"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    isOverGoal -> DangerRed
                                    isNearGoal -> WarningAmber
                                    else -> SuccessGreen
                                },
                                fontSize = 12.sp
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Quick Summary Stats Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = AppStrings.totalConsumed(currentLang),
                            style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                        Text(
                            text = "$currentFluid mL",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = PrimaryOcean)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(30.dp)
                            .background(GlassBorderColor)
                    )

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = AppStrings.remainingAllowance(currentLang),
                            style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                        Text(
                            text = if (remainingMl >= 0) "$remainingMl mL" else "0 mL",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (remainingMl < 0) DangerRed else SuccessGreen
                            )
                        )
                    }
                }
            }
        }

        // Category Visual Breakdown Progress Bars
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, GlassBorderColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = AppStrings.fluidBreakdown(currentLang),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = PrimaryOcean)
                )

                Spacer(modifier = Modifier.height(14.dp))

                val waterMl = drinkEntries.filter { it.category == "water" }.sumOf { it.amountMl }
                val coffeeMl = drinkEntries.filter { it.category == "coffee" }.sumOf { it.amountMl }
                val soupMl = drinkEntries.filter { it.category == "soup" }.sumOf { it.amountMl }
                val iceMl = drinkEntries.filter { it.category == "ice" }.sumOf { it.amountMl }
                val otherMl = drinkEntries.filter { it.category == "other" }.sumOf { it.amountMl }

                FluidCategoryProgressBar(label = "💧 Eau pure", amountMl = waterMl, totalMl = targetFluid, color = SecondaryWater)
                Spacer(modifier = Modifier.height(10.dp))
                FluidCategoryProgressBar(label = "☕ Café & Thé", amountMl = coffeeMl, totalMl = targetFluid, color = PrimaryOcean)
                Spacer(modifier = Modifier.height(10.dp))
                FluidCategoryProgressBar(label = "🥣 Bouillon & Soupe", amountMl = soupMl, totalMl = targetFluid, color = WarningAmber)
                Spacer(modifier = Modifier.height(10.dp))
                FluidCategoryProgressBar(label = "🧊 Glaçons & Glace", amountMl = iceMl, totalMl = targetFluid, color = AccentCyan)
                Spacer(modifier = Modifier.height(10.dp))
                FluidCategoryProgressBar(label = "🧃 Jus & Autres", amountMl = otherMl, totalMl = targetFluid, color = Color(0xFF9C27B0))
            }
        }

        // Quick Add Beverage Preset Buttons
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, GlassBorderColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = AppStrings.quickAddDrink(currentLang),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = PrimaryOcean)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickFluidButton(amountMl = 50, label = "Glaçon (50ml)", category = "ice", modifier = Modifier.weight(1f)) {
                        val newEntry = FluidLogEntry(
                            timestamp = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
                            name = "Glaçon au citron",
                            amountMl = 50,
                            category = "ice"
                        )
                        drinkEntries.add(newEntry)
                        updateFluid(viewModel, latestLog, drinkEntries.sumOf { it.amountMl }, todayStr)
                    }
                    QuickFluidButton(amountMl = 60, label = "Espresso (60ml)", category = "coffee", modifier = Modifier.weight(1f)) {
                        val newEntry = FluidLogEntry(
                            timestamp = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
                            name = "Espresso",
                            amountMl = 60,
                            category = "coffee"
                        )
                        drinkEntries.add(newEntry)
                        updateFluid(viewModel, latestLog, drinkEntries.sumOf { it.amountMl }, todayStr)
                    }
                    QuickFluidButton(amountMl = 120, label = "Thé (120ml)", category = "coffee", modifier = Modifier.weight(1f)) {
                        val newEntry = FluidLogEntry(
                            timestamp = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
                            name = "Tasse de Thé",
                            amountMl = 120,
                            category = "coffee"
                        )
                        drinkEntries.add(newEntry)
                        updateFluid(viewModel, latestLog, drinkEntries.sumOf { it.amountMl }, todayStr)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QuickFluidButton(amountMl = 150, label = "Verre Eau (150ml)", category = "water", modifier = Modifier.weight(1f)) {
                        val newEntry = FluidLogEntry(
                            timestamp = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
                            name = "Verre d'eau",
                            amountMl = 150,
                            category = "water"
                        )
                        drinkEntries.add(newEntry)
                        updateFluid(viewModel, latestLog, drinkEntries.sumOf { it.amountMl }, todayStr)
                    }
                    QuickFluidButton(amountMl = 150, label = "Soupe (150ml)", category = "soup", modifier = Modifier.weight(1f)) {
                        val newEntry = FluidLogEntry(
                            timestamp = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
                            name = "Bouillon potage",
                            amountMl = 150,
                            category = "soup"
                        )
                        drinkEntries.add(newEntry)
                        updateFluid(viewModel, latestLog, drinkEntries.sumOf { it.amountMl }, todayStr)
                    }
                    QuickFluidButton(amountMl = 330, label = "Bouteille (330ml)", category = "water", modifier = Modifier.weight(1f)) {
                        val newEntry = FluidLogEntry(
                            timestamp = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
                            name = "Petite bouteille",
                            amountMl = 330,
                            category = "water"
                        )
                        drinkEntries.add(newEntry)
                        updateFluid(viewModel, latestLog, drinkEntries.sumOf { it.amountMl }, todayStr)
                    }
                }
            }
        }

        // Custom Fluid Entry Logger Form
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, GlassBorderColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = AppStrings.customLog(currentLang),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = PrimaryOcean)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Category Chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val categories = listOf(
                        "water" to "💧 Eau",
                        "coffee" to "☕ Café/Thé",
                        "soup" to "🥣 Soupe",
                        "ice" to "🧊 Glaçon",
                        "other" to "🧃 Autre"
                    )
                    items(categories) { (catKey, catLabel) ->
                        FilterChip(
                            selected = selectedCategory == catKey,
                            onClick = { selectedCategory = catKey },
                            label = { Text(catLabel, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = PrimaryOcean,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Volume Selector Slider & Stepper
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Volume : ${customVolumeMl.toInt()} mL",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = PrimaryOcean)
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { customVolumeMl = (customVolumeMl - 25f).coerceAtLeast(25f) },
                            shape = CircleShape,
                            modifier = Modifier.size(36.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                        ) {
                            Text("-", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        OutlinedButton(
                            onClick = { customVolumeMl = (customVolumeMl + 25f).coerceAtMost(1000f) },
                            shape = CircleShape,
                            modifier = Modifier.size(36.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                        ) {
                            Text("+", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }

                Slider(
                    value = customVolumeMl,
                    onValueChange = { customVolumeMl = it },
                    valueRange = 25f..800f,
                    steps = 30,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = customNote,
                    onValueChange = { customNote = it },
                    placeholder = { Text("Note facultative (ex: café du déjeuner)", fontSize = 12.sp) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        val name = customNote.ifBlank {
                            when (selectedCategory) {
                                "coffee" -> "Café / Thé"
                                "soup" -> "Soupe / Bouillon"
                                "ice" -> "Glaçon"
                                "other" -> "Boisson"
                                else -> "Eau pure"
                            }
                        }
                        val entry = FluidLogEntry(
                            timestamp = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()),
                            name = name,
                            amountMl = customVolumeMl.toInt(),
                            category = selectedCategory
                        )
                        drinkEntries.add(entry)
                        updateFluid(viewModel, latestLog, drinkEntries.sumOf { it.amountMl }, todayStr)
                        customNote = ""
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOcean),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Enregistrer ${customVolumeMl.toInt()} mL", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Today's Drink History Timeline
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, GlassBorderColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = AppStrings.todayLogs(currentLang),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = PrimaryOcean)
                    )

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = PrimaryOcean.copy(alpha = 0.1f)
                    ) {
                        Text(
                            text = "${drinkEntries.size} saisies",
                            style = MaterialTheme.typography.labelSmall.copy(color = PrimaryOcean, fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (drinkEntries.isEmpty()) {
                    Text(
                        text = "Aucune boisson enregistrée pour l'instant aujourd'hui.",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                } else {
                    drinkEntries.forEach { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = when (entry.category) {
                                        "coffee" -> PrimaryOcean.copy(alpha = 0.15f)
                                        "soup" -> WarningAmber.copy(alpha = 0.15f)
                                        "ice" -> AccentCyan.copy(alpha = 0.15f)
                                        else -> SecondaryWater.copy(alpha = 0.15f)
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = when (entry.category) {
                                                "coffee" -> Icons.Default.LocalDrink
                                                "soup" -> Icons.Default.Restaurant
                                                "ice" -> Icons.Default.WaterDrop
                                                else -> Icons.Default.WaterDrop
                                            },
                                            contentDescription = null,
                                            tint = when (entry.category) {
                                                "coffee" -> PrimaryOcean
                                                "soup" -> WarningAmber
                                                "ice" -> AccentCyan
                                                else -> SecondaryWater
                                            },
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(10.dp))

                                Column {
                                    Text(
                                        text = entry.name,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "${entry.timestamp} • ${entry.amountMl} mL",
                                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                                    )
                                }
                            }

                            IconButton(
                                onClick = {
                                    drinkEntries.remove(entry)
                                    updateFluid(viewModel, latestLog, drinkEntries.sumOf { it.amountMl }, todayStr)
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Supprimer", tint = DangerRed.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }

        // Anti-Thirst Hemodialysis Tips Card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SecondaryWater.copy(alpha = 0.08f)),
            border = BorderStroke(1.dp, SecondaryWater.copy(alpha = 0.25f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = AppStrings.thirstControlTips(currentLang),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = PrimaryOcean
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "• 🍋 **Glaçon citronné** : Sucez un petit glaçon avec quelques gouttes de citron sans avaler beaucoup d'eau.\n" +
                            "• 🧂 **Réduction du Sel** : Le sodium est la cause #1 de la soif intense entre deux séances.\n" +
                            "• 🪥 **Hygiène buccale** : Rincez-vous la bouche à l'eau fraîche et brossez-vous les dents souvent.\n" +
                            "• 🍲 **Liquides masqués** : N'oubliez pas de compter le liquide des yaourts, bouillons, glaces et compotes !",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }

    // Modal Dialog to edit Target Fluid Allowance
    if (showGoalDialog) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showGoalDialog = false },
            title = {
                Text(
                    text = AppStrings.editGoal(currentLang),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = PrimaryOcean)
                )
            },
            text = {
                Column {
                    Text(
                        text = "Ajustez la limite maximale de boissons quotidiennes recommandée par votre néphrologue (ex: 500 mL + diurèse).",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Nouvel Objectif : ${tempGoalInput.toInt()} mL / jour",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = PrimaryOcean)
                    )
                    Slider(
                        value = tempGoalInput,
                        onValueChange = { tempGoalInput = it },
                        valueRange = 400f..2000f,
                        steps = 32,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val updatedProfile = (profile ?: com.example.data.local.PatientProfileEntity()).copy(
                            targetDailyFluidMl = tempGoalInput.toInt()
                        )
                        viewModel.saveProfile(updatedProfile)
                        showGoalDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOcean)
                ) {
                    Text("Valider", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showGoalDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }
}

@Composable
fun FluidCategoryProgressBar(
    label: String,
    amountMl: Int,
    totalMl: Int,
    color: Color
) {
    val progress = if (totalMl > 0) (amountMl.toFloat() / totalMl.toFloat()).coerceIn(0f, 1f) else 0f
    val percent = (progress * 100).toInt()

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
            )
            Text(
                text = "$amountMl mL ($percent%)",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = color, fontSize = 11.sp)
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(7.dp)
                .clip(CircleShape),
            color = color,
            trackColor = color.copy(alpha = 0.15f)
        )
    }
}

private fun updateFluid(viewModel: MainViewModel, latestLog: DailyLogEntity?, newFluid: Int, date: String) {
    val existing = latestLog ?: DailyLogEntity(date = date, weight = 69.4)
    viewModel.addDailyLog(existing.copy(fluidsDrunkMl = newFluid))
}

@Composable
fun QuickFluidButton(amountMl: Int, label: String, category: String = "water", modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SecondaryWater.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, SecondaryWater.copy(alpha = 0.25f)),
        modifier = modifier.clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = when (category) {
                    "coffee" -> Icons.Default.LocalDrink
                    "soup" -> Icons.Default.Restaurant
                    "ice" -> Icons.Default.WaterDrop
                    else -> Icons.Default.WaterDrop
                },
                contentDescription = null,
                tint = SecondaryWater,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp))
        }
    }
}

// Data class for items currently placed on the calculation plate
data class PlateItem(
    val foodName: String,
    val portionGrams: Int,
    val potassiumMg: Int,
    val phosphorusMg: Int,
    val sodiumMg: Int,
    val proteinG: Double,
    val safetyLevel: FoodSafetyLevel,
    val advice: String
)

@Composable
fun NutritionScreen(
    viewModel: MainViewModel
) {
    val currentLang by viewModel.currentLanguage.collectAsState()
    val savedMeals by viewModel.meals.collectAsState()
    val foodAiResult by viewModel.foodAiResult.collectAsState()
    val isAnalyzingFood by viewModel.isAnalyzingFood.collectAsState()

    val recipeSuggestions by viewModel.recipeSuggestions.collectAsState()
    val isGeneratingRecipes by viewModel.isGeneratingRecipes.collectAsState()

    var selectedTabIndex by remember { mutableStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Tous") }

    var selectedFood by remember { mutableStateOf<DialysisFoodItem?>(DialysisFoodDatabase.foodItems.first()) }
    var portionGrams by remember { mutableFloatStateOf(100f) }

    // Gemini AI food search input states
    var aiFoodInput by remember { mutableStateOf("") }
    var aiPortionInput by remember { mutableStateOf("150") }

    // Custom food entry states
    var customName by remember { mutableStateOf("") }
    var customPotassium by remember { mutableStateOf("") }
    var customPhosphorus by remember { mutableStateOf("") }
    var customSodium by remember { mutableStateOf("") }
    var customPortion by remember { mutableStateOf("100") }

    // Plate calculation state
    val plateItems = remember { mutableStateListOf<PlateItem>() }

    val categories = listOf("Tous", "Fruits", "Légumes", "Viandes & Poissons", "Produits Laitiers", "Féculents", "Boissons & Douceurs", "Condiments")

    val filteredFoods = remember(searchQuery, selectedCategory) {
        DialysisFoodDatabase.foodItems.filter { food ->
            val matchesCat = selectedCategory == "Tous" || food.category.equals(selectedCategory, ignoreCase = true)
            val matchesQuery = searchQuery.isBlank() || food.name.lowercase().contains(searchQuery.trim().lowercase())
            matchesCat && matchesQuery
        }
    }

    val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
    val savedTodayMeals = savedMeals.filter { it.date == todayStr }
    val currentK = savedTodayMeals.sumOf { it.potassiumMg } + plateItems.sumOf { it.potassiumMg }
    val currentP = savedTodayMeals.sumOf { it.phosphorusMg } + plateItems.sumOf { it.phosphorusMg }
    val currentNa = savedTodayMeals.sumOf { it.sodiumMg } + plateItems.sumOf { it.sodiumMg }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Calculateur & Sécurité Alimentaire Dialyse",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = PrimaryOcean
            )
        )

        // Visual Progress Dashboard with Circular Progress Indicators
        NutrientProgressDashboard(
            currentK = currentK,
            currentP = currentP,
            currentNa = currentNa,
            lang = currentLang
        )

        // Navigation Tabs
        TabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = PrimaryOcean,
            modifier = Modifier.clip(RoundedCornerShape(16.dp))
        ) {
            Tab(
                selected = selectedTabIndex == 0,
                onClick = { selectedTabIndex = 0 },
                text = { Text("Base Aliments", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                icon = { Icon(Icons.Default.Restaurant, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
            Tab(
                selected = selectedTabIndex == 1,
                onClick = { selectedTabIndex = 1 },
                text = { Text("✨ Analyseur IA", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                icon = { Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp), tint = PrimaryOcean) }
            )
            Tab(
                selected = selectedTabIndex == 2,
                onClick = { selectedTabIndex = 2 },
                text = { Text("Assiette (${plateItems.size})", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                icon = { Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp)) }
            )
            Tab(
                selected = selectedTabIndex == 3,
                onClick = { selectedTabIndex = 3 },
                text = { Text("🍳 Recettes IA", fontWeight = FontWeight.Bold, fontSize = 11.sp) },
                icon = { Icon(Icons.Default.Psychology, contentDescription = null, modifier = Modifier.size(18.dp), tint = PrimaryOcean) }
            )
        }

        if (selectedTabIndex == 0) {
            // TAB 0: FOOD CALCULATOR & INSPECTOR

            // Quick Banner for Gemini AI Analyzer
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PrimaryOcean.copy(alpha = 0.08f)),
                border = BorderStroke(1.dp, PrimaryOcean.copy(alpha = 0.3f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedTabIndex = 1 }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(PrimaryOcean, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Nouveau : Analyseur Nutritionnel Gemini IA",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = PrimaryOcean)
                        )
                        Text(
                            text = "Analysez n'importe quel plat cuisiné (Couscous, Tajine, Smoothie...) en temps réel",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                        )
                    }
                }
            }

            // Search input
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                label = { Text("Rechercher un aliment (ex: Banane, Poulet, Pommes de terre)") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = PrimaryOcean) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )

            // Category Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PrimaryOcean,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            // Food List Quick Selector Carousel
            Text("Sélectionner un aliment dans la base :", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(filteredFoods) { food ->
                    val isSelected = selectedFood?.id == food.id
                    val levelColor = when (food.safetyLevel) {
                        FoodSafetyLevel.ALLOWED -> SuccessGreen
                        FoodSafetyLevel.MODERATE -> WarningAmber
                        FoodSafetyLevel.FORBIDDEN -> DangerRed
                    }

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) PrimaryOcean.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(if (isSelected) 2.dp else 1.dp, if (isSelected) PrimaryOcean else GlassBorderColor),
                        modifier = Modifier
                            .width(150.dp)
                            .clickable {
                                selectedFood = food
                                portionGrams = 100f
                            }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = levelColor.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = when (food.safetyLevel) {
                                        FoodSafetyLevel.ALLOWED -> "AUTORISÉ"
                                        FoodSafetyLevel.MODERATE -> "MODÉRÉ"
                                        FoodSafetyLevel.FORBIDDEN -> "INTERDIT"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = levelColor,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp
                                    ),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = food.name,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "K+: ${food.potassiumMg100g} mg/100g",
                                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                            )
                        }
                    }
                }
            }

            // SELECTED FOOD CALCULATOR & SAFETY ANALYSIS CARD
            selectedFood?.let { food ->
                val portion = portionGrams.toInt()
                val calcK = (food.potassiumMg100g * portion) / 100
                val calcP = (food.phosphorusMg100g * portion) / 100
                val calcNa = (food.sodiumMg100g * portion) / 100
                val calcProt = (food.proteinG100g * portion) / 100.0

                val statusColor = when (food.safetyLevel) {
                    FoodSafetyLevel.ALLOWED -> SuccessGreen
                    FoodSafetyLevel.MODERATE -> WarningAmber
                    FoodSafetyLevel.FORBIDDEN -> DangerRed
                }

                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(2.dp, statusColor.copy(alpha = 0.5f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = food.name,
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, color = PrimaryOcean)
                                )
                                Text(
                                    text = "Catégorie : ${food.category}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = statusColor.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, statusColor)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (food.safetyLevel == FoodSafetyLevel.ALLOWED) Icons.Default.CheckCircle else Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = statusColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = when (food.safetyLevel) {
                                            FoodSafetyLevel.ALLOWED -> "AUTORISÉ À MANGER"
                                            FoodSafetyLevel.MODERATE -> "AVEC MODÉRATION"
                                            FoodSafetyLevel.FORBIDDEN -> "DÉCONSEILLÉ / INTERDIT"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = statusColor,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Portion Slider & Quick Buttons
                        Text(
                            text = "Portion choisie : $portion g",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Slider(
                            value = portionGrams,
                            onValueChange = { portionGrams = it },
                            valueRange = 25f..350f,
                            steps = 12,
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryOcean).let {
                                androidx.compose.material3.SliderDefaults.colors(
                                    thumbColor = PrimaryOcean,
                                    activeTrackColor = PrimaryOcean
                                )
                            }
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(50, 100, 150, 200).forEach { p ->
                                OutlinedButton(
                                    onClick = { portionGrams = p.toFloat() },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (portion == p) PrimaryOcean.copy(alpha = 0.12f) else Color.Transparent
                                    )
                                ) {
                                    Text("${p}g", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Calculated Nutrients Grid for this Portion
                        Text(
                            text = "Bilan des Apports pour $portion g :",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            NutrientBadge(
                                label = "Potassium (K+)",
                                value = "$calcK mg",
                                color = if (calcK > 300) DangerRed else PrimaryOcean,
                                modifier = Modifier.weight(1f)
                            )
                            NutrientBadge(
                                label = "Phosphore (P)",
                                value = "$calcP mg",
                                color = if (calcP > 200) WarningAmber else SecondaryWater,
                                modifier = Modifier.weight(1f)
                            )
                            NutrientBadge(
                                label = "Sodium (Sel)",
                                value = "$calcNa mg",
                                color = if (calcNa > 500) DangerRed else AccentCyan,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Clinical advice container
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = statusColor.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, statusColor.copy(alpha = 0.2f))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = statusColor)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = food.advice,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 12.sp
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Add to plate button
                        Button(
                            onClick = {
                                plateItems.add(
                                    PlateItem(
                                        foodName = "${food.name} ($portion g)",
                                        portionGrams = portion,
                                        potassiumMg = calcK,
                                        phosphorusMg = calcP,
                                        sodiumMg = calcNa,
                                        proteinG = calcProt,
                                        safetyLevel = food.safetyLevel,
                                        advice = food.advice
                                    )
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryOcean),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Ajouter à Mon Assiette du Repas", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Custom Manual Entry
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, GlassBorderColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "➕ Saisie Manuelle de Nutriments",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "Entrez des valeurs connues pour les ajouter à votre assiette",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = customName,
                        onValueChange = { customName = it },
                        label = { Text("Nom de l'aliment") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = customPotassium,
                            onValueChange = { customPotassium = it },
                            label = { Text("Potassium (mg)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = customPhosphorus,
                            onValueChange = { customPhosphorus = it },
                            label = { Text("Phosphore (mg)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = customSodium,
                            onValueChange = { customSodium = it },
                            label = { Text("Sodium (mg)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = customPortion,
                            onValueChange = { customPortion = it },
                            label = { Text("Portion (g)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val kVal = customPotassium.toIntOrNull() ?: 0
                    val pVal = customPhosphorus.toIntOrNull() ?: 0
                    val naVal = customSodium.toIntOrNull() ?: 0
                    val portionVal = customPortion.toIntOrNull() ?: 100

                    val customSafety = DialysisFoodDatabase.evaluateFoodSafety(
                        potassium100g = if (portionVal > 0) (kVal * 100) / portionVal else kVal,
                        phosphorus100g = if (portionVal > 0) (pVal * 100) / portionVal else pVal,
                        sodium100g = if (portionVal > 0) (naVal * 100) / portionVal else naVal
                    )

                    Button(
                        onClick = {
                            if (customName.isNotBlank()) {
                                plateItems.add(
                                    PlateItem(
                                        foodName = "$customName (${portionVal}g)",
                                        portionGrams = portionVal,
                                        potassiumMg = kVal,
                                        phosphorusMg = pVal,
                                        sodiumMg = naVal,
                                        proteinG = 0.0,
                                        safetyLevel = customSafety,
                                        advice = "Aliment saisi manuellement."
                                    )
                                )
                                customName = ""
                                customPotassium = ""
                                customPhosphorus = ""
                                customSodium = ""
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SecondaryWater),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Évaluer & Ajouter à Mon Assiette", fontWeight = FontWeight.Bold)
                    }
                }
            }

        } else if (selectedTabIndex == 1) {
            // TAB 1: GEMINI AI FOOD CALCULATOR & REAL-TIME SAFETY ANALYZER

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, PrimaryOcean.copy(alpha = 0.4f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(PrimaryOcean, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Analyseur de Plat par IA Gemini",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = PrimaryOcean)
                            )
                            Text(
                                text = "Estimation Potassium, Phosphore, Sodium & Eau en temps réel",
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = aiFoodInput,
                        onValueChange = { aiFoodInput = it },
                        label = { Text("Entrez un plat (ex: Couscous royal, Tajine d'agneau, Frites)") },
                        placeholder = { Text("Ex: Soupe Harira, Omelette au fromage, Smoothie fraise-banane") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = aiPortionInput,
                            onValueChange = { aiPortionInput = it },
                            label = { Text("Portion (g)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp)
                        )

                        Button(
                            onClick = {
                                val portion = aiPortionInput.toIntOrNull() ?: 150
                                if (aiFoodInput.isNotBlank()) {
                                    viewModel.analyzeFoodItemWithGemini(aiFoodInput, portion)
                                }
                            },
                            enabled = !isAnalyzingFood && aiFoodInput.isNotBlank(),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryOcean),
                            modifier = Modifier
                                .weight(2f)
                                .height(56.dp)
                        ) {
                            if (isAnalyzingFood) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Analyse IA...", fontSize = 12.sp)
                            } else {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Analyser par IA", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Suggestion pills for quick testing
                    Text("Exemples de plats à tester :", style = MaterialTheme.typography.labelMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("Tajine Poulet Olives", "Couscous Légumes", "Smoothie Banane-Lait", "Grillade de Poisson", "Soupe Lentilles")) { sample ->
                            SuggestionPill(text = sample) {
                                aiFoodInput = sample
                                aiPortionInput = "200"
                                viewModel.analyzeFoodItemWithGemini(sample, 200)
                            }
                        }
                    }
                }
            }

            // GEMINI RESULT CARD
            foodAiResult?.let { res ->
                val resultColor = when (res.safetyLevel) {
                    FoodSafetyLevel.ALLOWED -> SuccessGreen
                    FoodSafetyLevel.MODERATE -> WarningAmber
                    FoodSafetyLevel.FORBIDDEN -> DangerRed
                }

                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(2.dp, resultColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = PrimaryOcean.copy(alpha = 0.12f)
                                    ) {
                                        Text(
                                            text = if (res.isAiGenerated) "🤖 ESTIMATION GEMINI IA" else "📊 ESTIMATION LOCALE",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = PrimaryOcean),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = res.foodName,
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, color = PrimaryOcean)
                                )
                                Text(
                                    text = "Portion analysée : ${res.portionGrams} grammes",
                                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = resultColor.copy(alpha = 0.15f),
                                border = BorderStroke(1.5.dp, resultColor)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (res.safetyLevel == FoodSafetyLevel.ALLOWED) Icons.Default.CheckCircle else Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = resultColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = when (res.safetyLevel) {
                                            FoodSafetyLevel.ALLOWED -> "🟢 AUTORISÉ"
                                            FoodSafetyLevel.MODERATE -> "🟠 MODÉRÉ"
                                            FoodSafetyLevel.FORBIDDEN -> "🔴 DANGER / INTERDIT"
                                        },
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = resultColor,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Grid of Nutrients estimated by Gemini
                        Text(
                            text = "Composition Nutritionnelle Estimée :",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            NutrientBadge(
                                label = "Potassium (K+)",
                                value = "${res.potassiumMg} mg",
                                color = if (res.potassiumMg > 300) DangerRed else PrimaryOcean,
                                modifier = Modifier.weight(1f)
                            )
                            NutrientBadge(
                                label = "Phosphore (P)",
                                value = "${res.phosphorusMg} mg",
                                color = if (res.phosphorusMg > 200) WarningAmber else SecondaryWater,
                                modifier = Modifier.weight(1f)
                            )
                            NutrientBadge(
                                label = "Sodium (Sel)",
                                value = "${res.sodiumMg} mg",
                                color = if (res.sodiumMg > 500) DangerRed else AccentCyan,
                                modifier = Modifier.weight(1f)
                            )
                            if (res.fluidMl > 0) {
                                NutrientBadge(
                                    label = "Eau (Liquide)",
                                    value = "${res.fluidMl} ml",
                                    color = SecondaryWater,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Real-time Consumption Safety Alert Advice
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = resultColor.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, resultColor.copy(alpha = 0.3f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "💡 Conseil Sécurité Dialyse :",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = resultColor)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = res.advice,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 13.sp
                                    )
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                plateItems.add(
                                    PlateItem(
                                        foodName = "${res.foodName} (IA ${res.portionGrams}g)",
                                        portionGrams = res.portionGrams,
                                        potassiumMg = res.potassiumMg,
                                        phosphorusMg = res.phosphorusMg,
                                        sodiumMg = res.sodiumMg,
                                        proteinG = res.proteinG,
                                        safetyLevel = res.safetyLevel,
                                        advice = res.advice
                                    )
                                )
                                viewModel.clearFoodAiResult()
                                selectedTabIndex = 2 // Switch to plate view
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryOcean),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Ajouter cette Analyse Gemini à Mon Assiette", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

        } else if (selectedTabIndex == 2) {
            // TAB 2: MY PLATE / MEAL SUMMARY CALCULATOR

            val totalK = plateItems.sumOf { it.potassiumMg }
            val totalP = plateItems.sumOf { it.phosphorusMg }
            val totalNa = plateItems.sumOf { it.sodiumMg }

            // Thresholds for meal (Meal budgets: K+ <= 700mg, P <= 350mg, Na <= 700mg)
            val isKExcess = totalK > 750
            val isPExcess = totalP > 400
            val isNaExcess = totalNa > 800

            val mealStatusColor = when {
                isKExcess -> DangerRed
                isPExcess || isNaExcess -> WarningAmber
                else -> SuccessGreen
            }

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(2.dp, mealStatusColor.copy(alpha = 0.6f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "🍽️ Bilan Cumulé de Mon Assiette",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = PrimaryOcean)
                    )
                    Text(
                        text = "${plateItems.size} aliment(s) sélectionné(s)",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Gauges for Meal Nutrients
                    NutrientProgressBar(
                        label = "Potassium Total",
                        current = totalK,
                        max = 750,
                        unit = "mg",
                        color = if (totalK > 750) DangerRed else PrimaryOcean
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    NutrientProgressBar(
                        label = "Phosphore Total",
                        current = totalP,
                        max = 400,
                        unit = "mg",
                        color = if (totalP > 400) WarningAmber else SecondaryWater
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    NutrientProgressBar(
                        label = "Sodium Total",
                        current = totalNa,
                        max = 800,
                        unit = "mg",
                        color = if (totalNa > 800) DangerRed else AccentCyan
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Overall Meal Verdict Box
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = mealStatusColor.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, mealStatusColor)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (!isKExcess) Icons.Default.CheckCircle else Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = mealStatusColor
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = when {
                                        isKExcess -> "⚠️ ALERTE DANGER HYPERKALÉMIE !"
                                        isPExcess -> "⚠️ ATTENTION : PHOSPHORE ÉLEVÉ"
                                        isNaExcess -> "💧 EXCÈS DE SODIUM (SEL)"
                                        else -> "🟢 REPAS CONFORME À LA DIALYSE"
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = mealStatusColor)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = when {
                                    isKExcess -> "Ce repas dépasse le seuil de sécurité en potassium ($totalK mg). Risque de troubles cardiaques. Diminuez les portions ou éliminez les aliments rouges."
                                    isPExcess -> "Apport en phosphore de $totalP mg. Prenez impérativement vos chélateurs de phosphore (ex: Renvela / Calcium) au milieu du repas !"
                                    isNaExcess -> "Teneur en sel élevée ($totalNa mg). Risque de soif intense et de rétention d'eau."
                                    else -> "Ce repas est bien équilibré en potassium et en phosphore pour votre hémodialyse."
                                },
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // List of Plate Items
                    Text("Détail des aliments de l'assiette :", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))

                    Spacer(modifier = Modifier.height(8.dp))

                    if (plateItems.isEmpty()) {
                        Text(
                            text = "Aucun aliment ajouté dans l'assiette. Allez dans l'onglet 'Base Aliments' ou 'Analyseur IA' pour composer votre repas.",
                            style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    } else {
                        plateItems.forEachIndexed { index, item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.foodName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                                    Text(
                                        "K: ${item.potassiumMg}mg | P: ${item.phosphorusMg}mg | Na: ${item.sodiumMg}mg",
                                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                                    )
                                }

                                IconButton(onClick = { plateItems.removeAt(index) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Supprimer", tint = DangerRed)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { plateItems.clear() },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Vider L'Assiette")
                        }

                        Button(
                            onClick = {
                                if (plateItems.isNotEmpty()) {
                                    val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                                    val combinedName = plateItems.joinToString(", ") { it.foodName }
                                    viewModel.addMeal(
                                        MealItemEntity(
                                            date = todayStr,
                                            mealType = "Repas Évalué",
                                            foodName = combinedName,
                                            potassiumMg = totalK,
                                            phosphorusMg = totalP,
                                            sodiumMg = totalNa
                                        )
                                    )
                                    plateItems.clear()
                                }
                            },
                            enabled = plateItems.isNotEmpty(),
                            modifier = Modifier.weight(1.5f),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryOcean)
                        ) {
                            Text("Enregistrer dans le Journal", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // AI Recipe Generator CTA Card
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = PrimaryOcean.copy(alpha = 0.08f)),
                border = BorderStroke(1.dp, PrimaryOcean.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(PrimaryOcean, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Psychology, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Idées de Recettes Gemini IA",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = PrimaryOcean)
                        )
                        Text(
                            text = "Générez des repas pauvres en potassium & sel adaptés à votre budget restant",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                    Button(
                        onClick = {
                            val remK = maxOf(150, 2000 - totalK)
                            val remP = maxOf(80, 800 - totalP)
                            val remNa = maxOf(150, 1500 - totalNa)
                            viewModel.fetchRecipeSuggestions(remK, remP, remNa, 300)
                            selectedTabIndex = 3
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOcean)
                    ) {
                        Text("Recettes", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

        } else {
            // TAB 3: GEMINI DIALYSIS RECIPE SUGGESTIONS ENGINE

            val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val savedTodayK = savedMeals.filter { it.date == todayStr }.sumOf { it.potassiumMg }
            val savedTodayP = savedMeals.filter { it.date == todayStr }.sumOf { it.phosphorusMg }
            val savedTodayNa = savedMeals.filter { it.date == todayStr }.sumOf { it.sodiumMg }

            val totalPlateK = plateItems.sumOf { it.potassiumMg }
            val totalPlateP = plateItems.sumOf { it.phosphorusMg }
            val totalPlateNa = plateItems.sumOf { it.sodiumMg }

            val totalKUsed = savedTodayK + totalPlateK
            val totalPUsed = savedTodayP + totalPlateP
            val totalNaUsed = savedTodayNa + totalPlateNa

            val remK = maxOf(150, 2000 - totalKUsed)
            val remP = maxOf(80, 800 - totalPUsed)
            val remNa = maxOf(150, 1500 - totalNaUsed)
            val remFluid = 300

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, PrimaryOcean.copy(alpha = 0.4f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .background(PrimaryOcean, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Psychology, contentDescription = null, tint = Color.White)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Moteur de Recettes Dialyse Gemini IA",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = PrimaryOcean)
                            )
                            Text(
                                text = "Suggestions de repas personnalisés basés sur vos limites quotidiennes",
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Limites maximales estimées pour votre prochain repas :",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        NutrientBadge("Potassium (K+)", "$remK mg", if (remK < 400) DangerRed else PrimaryOcean, Modifier.weight(1f))
                        NutrientBadge("Phosphore (P)", "$remP mg", if (remP < 200) WarningAmber else SecondaryWater, Modifier.weight(1f))
                        NutrientBadge("Sodium (Sel)", "$remNa mg", AccentCyan, Modifier.weight(1f))
                        NutrientBadge("Eau (Liquide)", "$remFluid ml", SecondaryWater, Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            viewModel.fetchRecipeSuggestions(remK, remP, remNa, remFluid)
                        },
                        enabled = !isGeneratingRecipes,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOcean),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        if (isGeneratingRecipes) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Génération des Recettes Gemini...", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Générer des Recettes Sur-Mesure IA", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }

            if (recipeSuggestions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Recettes Dialyse Proposées par Dr. Néphro-IA (${recipeSuggestions.size}) :",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = PrimaryOcean)
                )

                recipeSuggestions.forEach { recipe ->
                    RecipeSuggestionCard(
                        recipe = recipe,
                        onAddToPlate = {
                            plateItems.add(
                                PlateItem(
                                    foodName = "${recipe.title} (Recette IA)",
                                    portionGrams = 200,
                                    potassiumMg = recipe.potassiumMg,
                                    phosphorusMg = recipe.phosphorusMg,
                                    sodiumMg = recipe.sodiumMg,
                                    proteinG = recipe.proteinG,
                                    safetyLevel = FoodSafetyLevel.ALLOWED,
                                    advice = recipe.dialysisTip
                                )
                            )
                            selectedTabIndex = 2 // Switch to plate view
                        }
                    )
                }
            } else if (!isGeneratingRecipes) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Psychology, contentDescription = null, tint = PrimaryOcean, modifier = Modifier.size(44.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Aucune recette générée pour l'instant",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Cliquez sur 'Générer des Recettes Sur-Mesure IA' pour créer des menus personnalisés respectant vos contraintes d'hémodialyse.",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        }

        // SAVED MEALS HISTORY CARD
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, GlassBorderColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "📜 Historique des Repas Enregistrés",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = PrimaryOcean)
                )

                Spacer(modifier = Modifier.height(10.dp))

                if (savedMeals.isEmpty()) {
                    Text(
                        text = "Aucun repas enregistré pour le moment.",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                } else {
                    savedMeals.take(5).forEach { meal ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(meal.foodName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                                Text(
                                    "Date: ${meal.date} | K+: ${meal.potassiumMg}mg | P: ${meal.phosphorusMg}mg | Na: ${meal.sodiumMg}mg",
                                    style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
                                )
                            }
                            IconButton(onClick = { viewModel.deleteMeal(meal.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Supprimer", tint = DangerRed)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
fun SuggestionPill(text: String, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = PrimaryOcean.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, PrimaryOcean.copy(alpha = 0.2f)),
        modifier = Modifier.clickable { onClick() }
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                color = PrimaryOcean,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp
            ),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
fun NutrientBadge(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp))
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = color))
        }
    }
}

@Composable
fun NutrientProgressBar(label: String, current: Int, max: Int, unit: String, color: Color) {
    val progress = (current.toFloat() / max.toFloat()).coerceIn(0f, 1f)
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
            Text("$current / $max $unit", style = MaterialTheme.typography.labelMedium.copy(color = color, fontWeight = FontWeight.Bold))
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}

@Composable
fun NutrientCircularProgressItem(
    label: String,
    current: Int,
    max: Int,
    unit: String,
    baseColor: Color,
    lang: String = "fr",
    modifier: Modifier = Modifier
) {
    val progress = (current.toFloat() / max.toFloat()).coerceIn(0f, 1f)
    val percentInt = (progress * 100).toInt()
    val isOverLimit = current > max
    val isWarning = current > max * 0.85f && !isOverLimit

    val statusColor = when {
        isOverLimit -> DangerRed
        isWarning -> WarningAmber
        else -> baseColor
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = statusColor.copy(alpha = 0.06f)),
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.25f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface
                ),
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(76.dp)
            ) {
                CircularProgressIndicator(
                    progress = { 1f },
                    modifier = Modifier.fillMaxSize(),
                    color = statusColor.copy(alpha = 0.15f),
                    strokeWidth = 7.dp
                )

                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxSize(),
                    color = statusColor,
                    strokeWidth = 7.dp
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$percentInt%",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = statusColor,
                            fontSize = 13.sp
                        )
                    )
                    if (isOverLimit) {
                        Text(
                            text = AppStrings.exceeded(lang),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = DangerRed,
                                fontSize = 8.sp
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "$current / $max",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = statusColor,
                    fontSize = 11.sp
                )
            )

            Text(
                text = unit,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 9.sp
                )
            )
        }
    }
}

@Composable
fun NutrientProgressDashboard(
    currentK: Int,
    targetK: Int = 2000,
    currentP: Int,
    targetP: Int = 800,
    currentNa: Int,
    targetNa: Int = 1500,
    lang: String = "fr"
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, PrimaryOcean.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = AppStrings.dailyNutrientSummary(lang),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = PrimaryOcean
                        )
                    )
                    Text(
                        text = AppStrings.circularGaugeSubtitle(lang),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = PrimaryOcean.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = AppStrings.hemodialysisTag(lang),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = PrimaryOcean,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        ),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NutrientCircularProgressItem(
                    label = AppStrings.potassium(lang),
                    current = currentK,
                    max = targetK,
                    unit = "mg",
                    baseColor = PrimaryOcean,
                    lang = lang,
                    modifier = Modifier.weight(1f)
                )
                NutrientCircularProgressItem(
                    label = AppStrings.phosphorus(lang),
                    current = currentP,
                    max = targetP,
                    unit = "mg",
                    baseColor = SecondaryWater,
                    lang = lang,
                    modifier = Modifier.weight(1f)
                )
                NutrientCircularProgressItem(
                    label = AppStrings.sodium(lang),
                    current = currentNa,
                    max = targetNa,
                    unit = "mg",
                    baseColor = AccentCyan,
                    lang = lang,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun RecipeSuggestionCard(
    recipe: DialysisRecipeSuggestion,
    onAddToPlate: () -> Unit
) {
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, PrimaryOcean.copy(alpha = 0.3f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = recipe.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = PrimaryOcean)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = recipe.description,
                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = PrimaryOcean.copy(alpha = 0.08f)
                ) {
                    Text(
                        text = "⏱️ Prep: ${recipe.prepTime} | Cuisson: ${recipe.cookingTime}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, color = PrimaryOcean),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SuccessGreen.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = "🥩 Protéines: ${recipe.proteinG}g",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, color = SuccessGreen, fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                NutrientBadge("Potassium", "${recipe.potassiumMg} mg", if (recipe.potassiumMg > 300) DangerRed else PrimaryOcean, Modifier.weight(1f))
                NutrientBadge("Phosphore", "${recipe.phosphorusMg} mg", SecondaryWater, Modifier.weight(1f))
                NutrientBadge("Sodium", "${recipe.sodiumMg} mg", AccentCyan, Modifier.weight(1f))
                if (recipe.fluidMl > 0) {
                    NutrientBadge("Eau", "${recipe.fluidMl} ml", SecondaryWater, Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = WarningAmber.copy(alpha = 0.1f),
                border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = WarningAmber, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Astuce Dialyse : ${recipe.dialysisTip}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            TextButton(
                onClick = { isExpanded = !isExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isExpanded) "Masquer Ingrédients & Étapes ▲" else "Voir Ingrédients & Étapes de Préparation ▼",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = PrimaryOcean)
                )
            }

            if (isExpanded) {
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    Text("🛒 Ingrédients :", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    recipe.ingredients.forEach { ing ->
                        Text("• $ing", style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant))
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text("👨‍🍳 Étapes de Préparation :", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                    recipe.instructions.forEachIndexed { idx, step ->
                        Text("${idx + 1}. $step", style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant))
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onAddToPlate,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryOcean),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Ajouter cette Recette à Mon Assiette", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
    }
}
