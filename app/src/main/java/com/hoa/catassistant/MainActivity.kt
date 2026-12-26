package com.hoa.catassistant

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.hoa.catassistant.data.CatProfileEntity
import com.hoa.catassistant.data.ReminderEntity
import com.hoa.catassistant.notifications.ReminderScheduler
import com.hoa.catassistant.ui.HoaMainScreen
import com.hoa.catassistant.ui.theme.HoaCatAssistantTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestNotificationPermissionIfNeeded()

        val dao = (application as HoaCatApp).database.reminderDao()

        setContent {
            HoaCatAssistantTheme {
                val reminders by dao.observeAll().collectAsState(initial = emptyList())
                val cats by dao.observeCats().collectAsState(initial = emptyList())

                HoaMainScreen(
                    reminders = reminders,
                    cats = cats,
                    onAddReminder = { catName, title, category, delayMinutes, repeatDaily ->
                        lifecycleScope.launch {
                            val triggerAt = System.currentTimeMillis() + delayMinutes * 60_000L
                            val id = dao.insert(
                                ReminderEntity(
                                    catName = catName,
                                    title = title,
                                    category = category,
                                    triggerAtMillis = triggerAt,
                                    repeatDaily = repeatDaily
                                )
                            )
                            val saved = ReminderEntity(
                                id = id,
                                catName = catName,
                                title = title,
                                category = category,
                                triggerAtMillis = triggerAt,
                                repeatDaily = repeatDaily
                            )
                            ReminderScheduler.schedule(this@MainActivity, saved)
                        }
                    },
                    onToggleComplete = { item ->
                        lifecycleScope.launch {
                            val updated = item.copy(isCompleted = !item.isCompleted)
                            dao.update(updated)
                            if (updated.isCompleted) {
                                ReminderScheduler.cancel(this@MainActivity, updated.id)
                            } else {
                                ReminderScheduler.schedule(this@MainActivity, updated)
                            }
                        }
                    },
                    onDeleteReminder = { item ->
                        lifecycleScope.launch {
                            ReminderScheduler.cancel(this@MainActivity, item.id)
                            dao.delete(item)
                        }
                    },
                    onAddCat = { name, weightKg, ageYears, notes ->
                        lifecycleScope.launch {
                            dao.insertCat(
                                CatProfileEntity(
                                    name = name,
                                    weightKg = weightKg,
                                    ageYears = ageYears,
                                    notes = notes
                                )
                            )
                        }
                    },
                    onDeleteCat = { cat ->
                        lifecycleScope.launch {
                            dao.deleteCat(cat)
                        }
                    }
                )
            }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
}
