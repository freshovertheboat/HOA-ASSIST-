package com.hoa.catassistant.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val catName: String,
    val title: String,
    val category: String,
    val triggerAtMillis: Long,
    val repeatDaily: Boolean = false,
    val isCompleted: Boolean = false
)
