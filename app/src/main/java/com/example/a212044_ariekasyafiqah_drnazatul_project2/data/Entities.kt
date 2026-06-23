package com.example.a212044_ariekasyafiqah_drnazatul_project2.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// ─── Workout table ────────────────────────────────────────────────────────────
@Entity(tableName = "workouts")
data class WorkoutEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val minutes: String,
    val time: String,
    val date: String
)

// ─── Sleep table ──────────────────────────────────────────────────────────────
@Entity(tableName = "sleep_entries")
data class SleepEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val hours: Float,
    val date: String
)

// ─── Profile table (always one row, id = 1) ───────────────────────────────────
@Entity(tableName = "profile")
data class ProfileEntity(
    @PrimaryKey
    val id: Int = 1,
    val name: String = "",
    val nickname: String = "",
    val gender: String = "",
    val height: String = "",
    val weight: String = "",
    val birthday: String = "",
    val avatar: String = "🐱",
    val waterIntake: String = "0"
)

// ─── Task table ───────────────────────────────────────────────────────────────
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val emoji: String,
    val label: String,
    val subtitle: String,

    @get:JvmName("getIsChecked") // Tells Kotlin to generate getIsChecked() for Room
    val isChecked: Boolean = false,

    @get:JvmName("getIsDefault") // Tells Kotlin to generate getIsDefault() for Room
    val isDefault: Boolean = false
)