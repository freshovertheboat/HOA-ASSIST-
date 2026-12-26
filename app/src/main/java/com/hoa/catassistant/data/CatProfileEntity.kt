package com.hoa.catassistant.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cat_profiles")
data class CatProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val weightKg: Float,
    val ageYears: Float,
    val notes: String = ""
)
