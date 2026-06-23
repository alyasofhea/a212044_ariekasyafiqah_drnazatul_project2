package com.example.a212044_ariekasyafiqah_drnazatul_project2

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.a212044_ariekasyafiqah_drnazatul_project2.data.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

// ── Domain models ─────────────────────────────────────────────────────────────

data class Workout(
    val id: Int = 0,
    val title: String,
    val minutes: String,
    val time: String,
    val date: LocalDate = LocalDate.now()
)

data class SleepEntry(
    val id: Int = 0,
    val hours: Float,
    val date: LocalDate = LocalDate.now()
)

data class Task(
    val id: Int = 0,
    val emoji: String,
    val label: String,
    val subtitle: String,
    val isChecked: Boolean = false,
    val isDefault: Boolean = false
)

// ── UI States ─────────────────────────────────────────────────────────────────

sealed class WeatherUiState {
    object Loading : WeatherUiState()
    data class Success(val data: WeatherResponse) : WeatherUiState()
    data class Error(val message: String) : WeatherUiState()
}

sealed class FirestoreUiState {
    object Idle : FirestoreUiState()
    object Loading : FirestoreUiState()
    object Success : FirestoreUiState()
    data class Error(val message: String) : FirestoreUiState()
}

// ── Default Tasks ─────────────────────────────────────────────────────────────

private val defaultTasks = listOf(
    Task(emoji = "💧", label = "Drink Water",   subtitle = "2000ml daily goal",   isDefault = true),
    Task(emoji = "🏋️", label = "Workout",       subtitle = "Stay active today",   isDefault = true),
    Task(emoji = "📖", label = "Read",           subtitle = "10 minutes minimum",  isDefault = true),
    Task(emoji = "😴", label = "Sleep Early",   subtitle = "Before 11 PM",        isDefault = true),
    Task(emoji = "🧘", label = "Meditate",      subtitle = "5 minutes of calm",   isDefault = true),
    Task(emoji = "🥗", label = "Eat Healthy",   subtitle = "Balanced meals",      isDefault = true),
    Task(emoji = "🚶", label = "Walk",           subtitle = "5000 steps goal",     isDefault = true),
    Task(emoji = "💊", label = "Take Vitamins", subtitle = "Don't forget!",       isDefault = true)
)

// ── ViewModel ─────────────────────────────────────────────────────────────────

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: PawLifeRepository = run {
        val db = PawLifeDatabase.getDatabase(application)
        PawLifeRepository(db.workoutDao(), db.sleepDao(), db.profileDao(), db.taskDao())
    }

    // ── Profile ───────────────────────────────────────────────────────────────

    var userName = mutableStateOf("")
        private set
    var userNickname = mutableStateOf("")
        private set
    var userGender = mutableStateOf("")
        private set
    var userHeight = mutableStateOf("")
        private set
    var userWeight = mutableStateOf("")
        private set
    var userBirthday = mutableStateOf("")
        private set
    var userAvatar = mutableStateOf("🐱")
        private set
    var waterIntake = mutableStateOf("0")
        private set

    init {
        viewModelScope.launch {
            repository.profile.collect { p ->
                if (p != null) {
                    userName.value     = p.name
                    userNickname.value = p.nickname
                    userGender.value   = p.gender
                    userHeight.value   = p.height
                    userWeight.value   = p.weight
                    userBirthday.value = p.birthday
                    userAvatar.value   = p.avatar
                    waterIntake.value  = p.waterIntake
                }
            }
        }

        viewModelScope.launch {
            val count = repository.getTaskCount()
            if (count == 0) {
                defaultTasks.forEach { task ->
                    repository.insertTask(
                        TaskEntity(
                            emoji     = task.emoji,
                            label     = task.label,
                            subtitle  = task.subtitle,
                            isChecked = false,
                            isDefault = true
                        )
                    )
                }
            }
        }
    }

    // ── Workouts ──────────────────────────────────────────────────────────────

    val workoutsFlow: StateFlow<List<Workout>> = repository.allWorkouts
        .map { list ->
            list.map { e ->
                Workout(id = e.id, title = e.title, minutes = e.minutes,
                    time = e.time, date = LocalDate.parse(e.date))
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val workouts: List<Workout>
        get() = workoutsFlow.value

    // ── Sleep ─────────────────────────────────────────────────────────────────

    val sleepFlow: StateFlow<List<SleepEntry>> = repository.allSleep
        .map { list ->
            list.map { e ->
                SleepEntry(id = e.id, hours = e.hours, date = LocalDate.parse(e.date))
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val sleepEntries: List<SleepEntry>
        get() = sleepFlow.value

    // ── Tasks ─────────────────────────────────────────────────────────────────

    val tasksFlow: StateFlow<List<Task>> = repository.allTasks
        .map { list ->
            list.map { e ->
                Task(id = e.id, emoji = e.emoji, label = e.label,
                    subtitle = e.subtitle, isChecked = e.isChecked, isDefault = e.isDefault)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // ── Public write functions ────────────────────────────────────────────────

    fun addWorkout(title: String, minutes: String, time: String) {
        viewModelScope.launch {
            repository.insertWorkout(
                WorkoutEntity(title = title, minutes = minutes,
                    time = time, date = LocalDate.now().toString())
            )
        }
    }

    fun addSleep(hours: Float) {
        viewModelScope.launch {
            repository.insertSleep(
                SleepEntity(hours = hours, date = LocalDate.now().toString())
            )
        }
    }

    fun addTask(emoji: String, label: String, subtitle: String) {
        viewModelScope.launch {
            repository.insertTask(
                TaskEntity(emoji = emoji, label = label,
                    subtitle = subtitle, isChecked = false, isDefault = false)
            )
        }
    }

    fun toggleTask(id: Int, checked: Boolean) {
        viewModelScope.launch {
            repository.updateTaskChecked(id, checked)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(
                TaskEntity(id = task.id, emoji = task.emoji, label = task.label,
                    subtitle = task.subtitle, isChecked = task.isChecked, isDefault = task.isDefault)
            )
        }
    }

    fun updateWater(amount: String) {
        waterIntake.value = amount
        viewModelScope.launch { repository.upsertProfile(buildCurrentProfile()) }
    }

    fun updateName(name: String)       { userName.value = name;         saveProfile() }
    fun updateNickname(n: String)      { userNickname.value = n;        saveProfile() }
    fun updateGender(g: String)        { userGender.value = g;          saveProfile() }
    fun updateHeight(h: String)        { userHeight.value = h;          saveProfile() }
    fun updateWeight(w: String)        { userWeight.value = w;          saveProfile() }
    fun updateBirthday(b: String)      { userBirthday.value = b;        saveProfile() }
    fun updateAvatar(a: String)        { userAvatar.value = a;          saveProfile() }

    private fun saveProfile() {
        viewModelScope.launch { repository.upsertProfile(buildCurrentProfile()) }
    }

    private fun buildCurrentProfile() = ProfileEntity(
        id = 1, name = userName.value, nickname = userNickname.value,
        gender = userGender.value, height = userHeight.value,
        weight = userWeight.value, birthday = userBirthday.value,
        avatar = userAvatar.value, waterIntake = waterIntake.value
    )

    // ── Helpers ───────────────────────────────────────────────────────────────

    fun getTodaySleep(): Float {
        return sleepEntries.firstOrNull { it.date == LocalDate.now() }?.hours ?: 0f
    }

    fun getWorkoutsForDate(date: LocalDate): List<Workout> {
        return workouts.filter { it.date == date }
    }

    fun getTodayWater(): Int {
        return waterIntake.value.toIntOrNull() ?: 0
    }

    // ── Weather (API) ─────────────────────────────────────────────────────────

    var weatherState = mutableStateOf<WeatherUiState>(WeatherUiState.Loading)
        private set

    fun fetchWeather(latLng: com.example.a212044_ariekasyafiqah_drnazatul_project2.LatLng? = null) {
        viewModelScope.launch {
            weatherState.value = WeatherUiState.Loading
            try {
                val lat = latLng?.lat ?: 3.1390
                val lon = latLng?.lon ?: 101.6869
                val result = RetrofitInstance.api.getWeather(lat, lon)
                weatherState.value = WeatherUiState.Success(result)
            } catch (e: Exception) {
                weatherState.value = WeatherUiState.Error("Could not load weather data.")
            }
        }
    }

    // Add this to store last known location
    var lastLocation = mutableStateOf<LatLng?>(null)
        private set

    fun updateLocation(latLng: LatLng) {
        lastLocation.value = latLng
        fetchWeather(latLng)
    }

    // ── Firestore (Community) ─────────────────────────────────────────────────

    var communityPosts = mutableStateOf<List<CommunityPost>>(emptyList())
        private set

    var firestoreState = mutableStateOf<FirestoreUiState>(FirestoreUiState.Idle)
        private set

    fun shareWorkoutToCommunity(activity: String, minutes: String) {
        viewModelScope.launch {
            firestoreState.value = FirestoreUiState.Loading
            val post = CommunityPost(
                userName = userNickname.value.ifBlank { userName.value.ifBlank { "PawLife User" } },
                activity = activity,
                minutes = minutes
            )
            val success = FirestoreRepository.postWorkout(post)
            firestoreState.value = if (success) FirestoreUiState.Success
            else FirestoreUiState.Error("Failed to share. Check connection.")
        }
    }

    fun loadCommunityPosts() {
        viewModelScope.launch {
            val posts = FirestoreRepository.getCommunityPosts()
            communityPosts.value = posts
        }
    }
}