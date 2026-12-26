package com.hoa.catassistant.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hoa.catassistant.data.CatProfileEntity
import com.hoa.catassistant.data.HoaGuidesData
import com.hoa.catassistant.data.ReminderEntity
import com.hoa.catassistant.data.UrgencyLevel
import com.hoa.catassistant.ui.components.PolyCatLogoCanvas
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class HoaTab(val label: String) {
    CARE("Care"),
    LANGUAGE("Cat Language"),
    HEALTH("Health Guide"),
    CATS("Cats")
}

private val REMINDER_FILTERS = listOf("All", "Feeding", "Hydration", "Litter", "Medicine", "Vet")
private val REMINDER_CATEGORIES = listOf("Feeding", "Hydration", "Litter", "Medicine", "Vet")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HoaMainScreen(
    reminders: List<ReminderEntity>,
    cats: List<CatProfileEntity>,
    onAddReminder: (String, String, String, Int, Boolean) -> Unit,
    onToggleComplete: (ReminderEntity) -> Unit,
    onDeleteReminder: (ReminderEntity) -> Unit,
    onAddCat: (String, Float, Float, String) -> Unit,
    onDeleteCat: (CatProfileEntity) -> Unit
) {
    var currentTab by remember { mutableStateOf(HoaTab.CARE) }
    var showReminderDialog by remember { mutableStateOf(false) }
    var showCatDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                HoaTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = currentTab == tab,
                        onClick = { currentTab = tab },
                        icon = {
                            Text(
                                text = when (tab) {
                                    HoaTab.CARE -> "⏰"
                                    HoaTab.LANGUAGE -> "🐈‍⬛"
                                    HoaTab.HEALTH -> "🩺"
                                    HoaTab.CATS -> "🐾"
                                }
                            )
                        },
                        label = { Text(tab.label, maxLines = 1) }
                    )
                }
            }
        },
        floatingActionButton = {
            when (currentTab) {
                HoaTab.CARE -> {
                    FloatingActionButton(
                        onClick = { showReminderDialog = true },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) { Text("+", fontSize = 24.sp, fontWeight = FontWeight.Bold) }
                }
                HoaTab.CATS -> {
                    FloatingActionButton(
                        onClick = { showCatDialog = true },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) { Text("+", fontSize = 24.sp, fontWeight = FontWeight.Bold) }
                }
                else -> Unit
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            HoaHeader(
                activeReminders = reminders.count { !it.isCompleted },
                dailyReminders = reminders.count { it.repeatDaily && !it.isCompleted },
                catCount = cats.size
            )
            when (currentTab) {
                HoaTab.CARE -> CareTab(
                    reminders = reminders,
                    onToggleComplete = onToggleComplete,
                    onDeleteReminder = onDeleteReminder,
                    onQuickWaterReminder = {
                        val cat = cats.firstOrNull()?.name ?: "Mochi"
                        onAddReminder(cat, "Refresh water fountain", "Hydration", 180, true)
                    }
                )
                HoaTab.LANGUAGE -> CatLanguageTab()
                HoaTab.HEALTH -> HealthGuideTab()
                HoaTab.CATS -> CatsProfilesTab(cats = cats, onDeleteCat = onDeleteCat)
            }
        }
    }

    if (showReminderDialog) {
        AddReminderDialog(
            defaultCatName = cats.firstOrNull()?.name ?: "Mochi",
            onDismiss = { showReminderDialog = false },
            onSave = { cat, title, category, delay, repeat ->
                onAddReminder(cat, title, category, delay, repeat)
                showReminderDialog = false
            }
        )
    }

    if (showCatDialog) {
        AddCatDialog(
            onDismiss = { showCatDialog = false },
            onSave = { name, weight, age, notes ->
                onAddCat(name, weight, age, notes)
                showCatDialog = false
            }
        )
    }
}

@Composable
private fun HoaHeader(activeReminders: Int, dailyReminders: Int, catCount: Int) {
    val gradient = Brush.linearGradient(
        listOf(Color(0xFF1D1D24), Color(0xFF2C1F12), Color(0xFF141419))
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(gradient)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0E0E12))
                    .padding(5.dp)
            ) {
                PolyCatLogoCanvas(modifier = Modifier.fillMaxSize())
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    "Hoa - Cat assistant",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "$activeReminders active · $dailyReminders daily · $catCount cats",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun CareTab(
    reminders: List<ReminderEntity>,
    onToggleComplete: (ReminderEntity) -> Unit,
    onDeleteReminder: (ReminderEntity) -> Unit,
    onQuickWaterReminder: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf("All") }
    val formatter = remember { SimpleDateFormat("MMM d · HH:mm", Locale.getDefault()) }

    val filtered = remember(reminders, selectedFilter) {
        if (selectedFilter == "All") reminders else reminders.filter { it.category == selectedFilter }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(REMINDER_FILTERS) { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = { selectedFilter = filter },
                    label = { Text(filter) }
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Cat dad/mom quick action",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(onClick = onQuickWaterReminder) {
                Text("+3h Water Check")
            }
        }

        if (filtered.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text("No reminders in this view. Tap + to schedule one.")
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { item ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = item.isCompleted, onCheckedChange = { onToggleComplete(item) })
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "${item.catName} · ${item.category}" + if (item.repeatDaily) " · Daily" else "",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    item.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    textDecoration = if (item.isCompleted) TextDecoration.LineThrough else null
                                )
                                Text(
                                    formatter.format(Date(item.triggerAtMillis)),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            TextButton(onClick = { onDeleteReminder(item) }) {
                                Text("Delete", color = Color(0xFFEF4444))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CatLanguageTab() {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                "Cat Language Board (Tail, Ears & Situations)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
        items(HoaGuidesData.languageBoard, key = { it.id }) { item ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(item.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("Cue: ${item.cue}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    Text("Mood: ${item.mood}", style = MaterialTheme.typography.bodySmall)
                    Text("Situation: ${item.situation}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Do: ${item.whatToDo}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun HealthGuideTab() {
    var topicFilter by remember { mutableStateOf("All") }
    val topics = listOf("All", "Stool", "Appetite", "Mood", "Food Safety")

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(topics) { t ->
                FilterChip(selected = topicFilter == t, onClick = { topicFilter = t }, label = { Text(t) })
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (topicFilter == "Food Safety" || topicFilter == "All") {
                item {
                    Text("What to Feed vs. What Not to Feed", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                items(HoaGuidesData.foodSafety) { food ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                color = if (food.safe) Color(0xFF14532D) else Color(0xFF7F1D1D),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    if (food.safe) "SAFE" else "TOXIC",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(food.name, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
                                Text(food.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            if (topicFilter != "Food Safety") {
                val filteredHealth = if (topicFilter == "All") HoaGuidesData.healthGuides
                else HoaGuidesData.healthGuides.filter { it.topic == topicFilter }

                item {
                    Text("Stool, Appetite & Mood Guide", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                items(filteredHealth, key = { it.id }) { guide ->
                    val badgeColor = when (guide.urgency) {
                        UrgencyLevel.NORMAL -> Color(0xFF14532D)
                        UrgencyLevel.WATCH -> Color(0xFF78350F)
                        UrgencyLevel.VET_URGENT -> Color(0xFF7F1D1D)
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(color = badgeColor, shape = RoundedCornerShape(8.dp)) {
                                    Text(guide.urgency.label, style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                }
                                Text(guide.topic, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                            Text(guide.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Look: ${guide.appearanceOrSign}", style = MaterialTheme.typography.bodySmall)
                            Text("Meaning: ${guide.likelyMeaning}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Next: ${guide.nextStep}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CatsProfilesTab(
    cats: List<CatProfileEntity>,
    onDeleteCat: (CatProfileEntity) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (cats.isEmpty()) {
            item {
                Text("No cat profiles yet. Tap + to log your cat's weight & age.")
            }
        } else {
            items(cats, key = { it.id }) { cat ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(cat.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${cat.weightKg} kg · ${cat.ageYears} yrs", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            if (cat.notes.isNotBlank()) {
                                Text(cat.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        TextButton(onClick = { onDeleteCat(cat) }) {
                            Text("Remove", color = Color(0xFFEF4444))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddReminderDialog(
    defaultCatName: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Int, Boolean) -> Unit
) {
    var catName by remember { mutableStateOf(defaultCatName) }
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(REMINDER_CATEGORIES.first()) }
    var delay by remember { mutableIntStateOf(60) }
    var repeatDaily by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Hoa Reminder") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = catName, onValueChange = { catName = it }, label = { Text("Cat name") }, singleLine = true)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Task (e.g. Wet food)") }, singleLine = true)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(REMINDER_CATEGORIES) { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(15, 60, 240).forEach { mins ->
                        FilterChip(selected = delay == mins, onClick = { delay = mins }, label = { Text("+${mins}m") })
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Repeat daily")
                    Switch(checked = repeatDaily, onCheckedChange = { repeatDaily = it })
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    catName.trim().ifEmpty { "Cat" },
                    title.trim().ifEmpty { "$category check" },
                    category,
                    delay,
                    repeatDaily
                )
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddCatDialog(
    onDismiss: () -> Unit,
    onSave: (String, Float, Float, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var weightText by remember { mutableStateOf("4.5") }
    var ageText by remember { mutableStateOf("2.0") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Cat Profile") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Cat name") }, singleLine = true)
                OutlinedTextField(value = weightText, onValueChange = { weightText = it }, label = { Text("Weight (kg)") }, singleLine = true)
                OutlinedTextField(value = ageText, onValueChange = { ageText = it }, label = { Text("Age (years)") }, singleLine = true)
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Meds / diet notes") })
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    name.trim().ifEmpty { "Mochi" },
                    weightText.toFloatOrNull() ?: 4.5f,
                    ageText.toFloatOrNull() ?: 1.0f,
                    notes.trim()
                )
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
