package com.example.a212044_ariekasyafiqah_drnazatul_project2.data

import kotlinx.coroutines.flow.Flow

class PawLifeRepository(
    private val workoutDao: WorkoutDao,
    private val sleepDao: SleepDao,
    private val profileDao: ProfileDao,
    private val taskDao: TaskDao
) {

    // ── Workouts ──────────────────────────────────────────────────────────────
    val allWorkouts: Flow<List<WorkoutEntity>> = workoutDao.getAll()

    suspend fun insertWorkout(workout: WorkoutEntity) {
        workoutDao.insert(workout)
    }

    suspend fun deleteWorkout(workout: WorkoutEntity) {
        workoutDao.delete(workout)
    }

    fun getWorkoutsByDate(date: String): Flow<List<WorkoutEntity>> {
        return workoutDao.getByDate(date)
    }

    // ── Sleep ─────────────────────────────────────────────────────────────────
    val allSleep: Flow<List<SleepEntity>> = sleepDao.getAll()

    suspend fun insertSleep(sleep: SleepEntity) {
        sleepDao.insert(sleep)
    }

    suspend fun getSleepByDate(date: String): SleepEntity? {
        return sleepDao.getByDate(date)
    }

    // ── Profile ───────────────────────────────────────────────────────────────
    val profile: Flow<ProfileEntity?> = profileDao.get()

    suspend fun upsertProfile(profile: ProfileEntity) {
        profileDao.upsert(profile)
    }

    suspend fun updateWater(amount: String) {
        profileDao.updateWater(amount)
    }

    // ── Tasks ─────────────────────────────────────────────────────────────────
    val allTasks: Flow<List<TaskEntity>> = taskDao.getAll()

    suspend fun insertTask(task: TaskEntity) {
        taskDao.insert(task)
    }

    suspend fun deleteTask(task: TaskEntity) {
        taskDao.delete(task)
    }

    suspend fun updateTaskChecked(id: Int, checked: Boolean) {
        taskDao.updateChecked(id, checked)
    }

    suspend fun getTaskCount(): Int {
        return taskDao.count()
    }
}