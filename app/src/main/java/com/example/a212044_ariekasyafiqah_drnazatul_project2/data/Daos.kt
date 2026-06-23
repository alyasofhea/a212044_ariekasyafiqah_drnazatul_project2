package com.example.a212044_ariekasyafiqah_drnazatul_project2.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ─── Workout DAO ──────────────────────────────────────────────────────────────
@Dao
interface WorkoutDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(workout: WorkoutEntity)

    @Delete
    suspend fun delete(workout: WorkoutEntity)

    @Query("SELECT * FROM workouts ORDER BY date DESC")
    fun getAll(): Flow<List<WorkoutEntity>>

    @Query("SELECT * FROM workouts WHERE date = :date")
    fun getByDate(date: String): Flow<List<WorkoutEntity>>
}

// ─── Sleep DAO ────────────────────────────────────────────────────────────────
@Dao
interface SleepDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(sleep: SleepEntity)

    @Query("SELECT * FROM sleep_entries ORDER BY date DESC")
    fun getAll(): Flow<List<SleepEntity>>

    @Query("SELECT * FROM sleep_entries WHERE date = :date LIMIT 1")
    suspend fun getByDate(date: String): SleepEntity?
}

// ─── Profile DAO ──────────────────────────────────────────────────────────────
@Dao
interface ProfileDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: ProfileEntity)

    @Query("SELECT * FROM profile WHERE id = 1 LIMIT 1")
    fun get(): Flow<ProfileEntity?>

    @Query("UPDATE profile SET waterIntake = :amount WHERE id = 1")
    suspend fun updateWater(amount: String)
}

// ─── Task DAO ─────────────────────────────────────────────────────────────────
@Dao
interface TaskDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(task: TaskEntity)

    @Delete
    suspend fun delete(task: TaskEntity)

    @Query("SELECT * FROM tasks ORDER BY id ASC")
    fun getAll(): Flow<List<TaskEntity>>

    @Query("UPDATE tasks SET isChecked = :checked WHERE id = :id")
    suspend fun updateChecked(id: Int, checked: Boolean)

    @Query("SELECT COUNT(*) FROM tasks")
    suspend fun count(): Int
}