package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.db.FavoriteEntity
import com.example.data.db.JournalEntryEntity
import com.example.data.db.PrayerLogEntity
import com.example.data.model.*
import com.example.data.repository.NoorRepository
import com.example.util.AudioHelper
import com.example.util.CityLocation
import com.example.util.HapticHelper
import com.example.util.PrayerTimeCalculator
import com.example.util.PrayerTimings
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

sealed interface AiCounselUiState {
    object Idle : AiCounselUiState
    object Loading : AiCounselUiState
    data class Success(val responseText: String) : AiCounselUiState
    data class Error(val message: String) : AiCounselUiState
}

data class DhikrPreset(
    val title: String,
    val arabic: String,
    val transliteration: String,
    val translation: String,
    val defaultTarget: Int = 33
)

class NoorViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    val repository = NoorRepository(database)
    val audioHelper = AudioHelper(application)
    val hapticHelper = HapticHelper(application)

    // --- 99 Names Deck State ---
    private val allNamesList = repository.getAllNames()
    private val _currentNameIndex = MutableStateFlow(0)
    val currentNameIndex: StateFlow<Int> = _currentNameIndex.asStateFlow()

    val currentName: StateFlow<AllahName> = _currentNameIndex.map { index ->
        allNamesList.getOrElse(index) { allNamesList[0] }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, allNamesList[0])

    private val _nameSearchQuery = MutableStateFlow("")
    val nameSearchQuery: StateFlow<String> = _nameSearchQuery.asStateFlow()

    private val _selectedNameCategory = MutableStateFlow<NameCategory?>(null)
    val selectedNameCategory: StateFlow<NameCategory?> = _selectedNameCategory.asStateFlow()

    val filteredNames: StateFlow<List<AllahName>> = combine(
        _nameSearchQuery,
        _selectedNameCategory
    ) { query, category ->
        repository.searchNames(query, category)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), allNamesList)

    // --- Dua Library State ---
    private val _selectedMoodCategory = MutableStateFlow(MoodCategory.ALL)
    val selectedMoodCategory: StateFlow<MoodCategory> = _selectedMoodCategory.asStateFlow()

    private val _duaSearchQuery = MutableStateFlow("")
    val duaSearchQuery: StateFlow<String> = _duaSearchQuery.asStateFlow()

    val filteredDuas: StateFlow<List<Dua>> = combine(
        _duaSearchQuery,
        _selectedMoodCategory
    ) { query, mood ->
        repository.searchDuas(query, mood)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), repository.getAllDuas())

    // --- AI Dua & Reflection Assistant ---
    private val _aiCounselState = MutableStateFlow<AiCounselUiState>(AiCounselUiState.Idle)
    val aiCounselState: StateFlow<AiCounselUiState> = _aiCounselState.asStateFlow()

    private val _aiPromptInput = MutableStateFlow("")
    val aiPromptInput: StateFlow<String> = _aiPromptInput.asStateFlow()

    // --- Journal & Persistence State ---
    val journalEntries: StateFlow<List<JournalEntryEntity>> = repository.allJournalEntries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val journalCount: StateFlow<Int> = repository.journalEntryCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val favorites: StateFlow<List<FavoriteEntity>> = repository.allFavorites
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Tasbih State ---
    val dhikrPresets = listOf(
        DhikrPreset("SubhanAllah", "سُبْحَانَ اللَّهِ", "SubhanAllah", "Glory be to Allah", 33),
        DhikrPreset("Alhamdulillah", "الْحَمْدُ لِلَّهِ", "Alhamdulillah", "All praise is for Allah", 33),
        DhikrPreset("Allahu Akbar", "اللَّهُ أَكْبَرُ", "Allahu Akbar", "Allah is the Greatest", 33),
        DhikrPreset("Astaghfirullah", "أَسْتَغْفِرُ اللَّهَ", "Astaghfirullah", "I seek forgiveness from Allah", 100),
        DhikrPreset("La ilaha illallah", "لَا إِلَٰهَ إِلَّا اللَّهُ", "La ilaha illallah", "There is no deity except Allah", 100),
        DhikrPreset("Salawat on the Prophet", "اللَّهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ", "Allahumma salli 'ala Muhammad", "Blessings upon Prophet Muhammad", 100),
        DhikrPreset("Hasbunallah", "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ", "Hasbunallahu wa ni'mal wakeel", "Allah is sufficient for us", 33),
        DhikrPreset("La hawla wa la quwwata", "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ", "La hawla wa la quwwata illa billah", "No power or might except with Allah", 33)
    )

    private val _selectedDhikr = MutableStateFlow(dhikrPresets[0])
    val selectedDhikr: StateFlow<DhikrPreset> = _selectedDhikr.asStateFlow()

    private val _tasbihCount = MutableStateFlow(0)
    val tasbihCount: StateFlow<Int> = _tasbihCount.asStateFlow()

    private val _tasbihTarget = MutableStateFlow(33)
    val tasbihTarget: StateFlow<Int> = _tasbihTarget.asStateFlow()

    val totalDhikrCount: StateFlow<Int?> = repository.totalDhikrCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // --- Prayer Times & Location State ---
    private val _selectedCity = MutableStateFlow(PrayerTimeCalculator.popularCities[0]) // Mecca default
    val selectedCity: StateFlow<CityLocation> = _selectedCity.asStateFlow()

    private val _prayerTimings = MutableStateFlow(
        PrayerTimeCalculator.calculatePrayerTimes(PrayerTimeCalculator.popularCities[0])
    )
    val prayerTimings: StateFlow<PrayerTimings> = _prayerTimings.asStateFlow()

    private val _todayPrayerLog = MutableStateFlow<PrayerLogEntity?>(null)
    val todayPrayerLog: StateFlow<PrayerLogEntity?> = _todayPrayerLog.asStateFlow()

    // --- Settings & Accessibility ---
    private val _themeMode = MutableStateFlow("system") // "system", "light", "dark"
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    private val _arabicFontSizeSp = MutableStateFlow(28)
    val arabicFontSizeSp: StateFlow<Int> = _arabicFontSizeSp.asStateFlow()

    private val _isNotificationEnabled = MutableStateFlow(true)
    val isNotificationEnabled: StateFlow<Boolean> = _isNotificationEnabled.asStateFlow()

    private var prayerTickerJob: Job? = null

    init {
        // Initialize with Name of the Day
        val todayName = repository.getNameOfTheDay()
        _currentNameIndex.value = (todayName.id - 1).coerceIn(0, allNamesList.size - 1)

        startPrayerTicker()
        loadTodayPrayerLog()
    }

    private fun startPrayerTicker() {
        prayerTickerJob?.cancel()
        prayerTickerJob = viewModelScope.launch {
            while (isActive) {
                _prayerTimings.value = PrayerTimeCalculator.calculatePrayerTimes(_selectedCity.value)
                delay(1000)
            }
        }
    }

    private fun loadTodayPrayerLog() {
        val todayString = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        viewModelScope.launch {
            repository.getPrayerLogForDate(todayString).collect { log ->
                _todayPrayerLog.value = log ?: PrayerLogEntity(dateString = todayString)
            }
        }
    }

    fun togglePrayerCompleted(prayerName: String) {
        val current = _todayPrayerLog.value ?: PrayerLogEntity(
            dateString = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        )
        val updated = when (prayerName.lowercase(Locale.ROOT)) {
            "fajr" -> current.copy(fajr = !current.fajr)
            "dhuhr" -> current.copy(dhuhr = !current.dhuhr)
            "asr" -> current.copy(asr = !current.asr)
            "maghrib" -> current.copy(maghrib = !current.maghrib)
            "isha" -> current.copy(isha = !current.isha)
            else -> current
        }
        _todayPrayerLog.value = updated
        viewModelScope.launch {
            repository.updatePrayerLog(updated)
            hapticHelper.subtleClick()
        }
    }

    // --- Name Actions ---
    fun nextName() {
        if (_currentNameIndex.value < allNamesList.size - 1) {
            _currentNameIndex.value += 1
        } else {
            _currentNameIndex.value = 0
        }
        hapticHelper.gentleTick()
    }

    fun previousName() {
        if (_currentNameIndex.value > 0) {
            _currentNameIndex.value -= 1
        } else {
            _currentNameIndex.value = allNamesList.size - 1
        }
        hapticHelper.gentleTick()
    }

    fun jumpToName(id: Int) {
        val index = (id - 1).coerceIn(0, allNamesList.size - 1)
        _currentNameIndex.value = index
        hapticHelper.subtleClick()
    }

    fun jumpToTodayName() {
        val today = repository.getNameOfTheDay()
        _currentNameIndex.value = (today.id - 1).coerceIn(0, allNamesList.size - 1)
        hapticHelper.subtleClick()
    }

    fun setNameSearchQuery(query: String) {
        _nameSearchQuery.value = query
    }

    fun setSelectedNameCategory(category: NameCategory?) {
        _selectedNameCategory.value = category
    }

    // --- Dua Actions ---
    fun setSelectedMoodCategory(category: MoodCategory) {
        _selectedMoodCategory.value = category
        hapticHelper.subtleClick()
    }

    fun setDuaSearchQuery(query: String) {
        _duaSearchQuery.value = query
    }

    // --- Favorites ---
    fun toggleFavoriteName(name: AllahName, isCurrentFav: Boolean) {
        viewModelScope.launch {
            repository.toggleFavorite(
                type = "name",
                itemId = name.id.toString(),
                title = "${name.transliteration} (${name.arabic})",
                subtitle = name.englishMeaning,
                currentIsFavorite = isCurrentFav
            )
            hapticHelper.subtleClick()
        }
    }

    fun toggleFavoriteDua(dua: Dua, isCurrentFav: Boolean) {
        viewModelScope.launch {
            repository.toggleFavorite(
                type = "dua",
                itemId = dua.id,
                title = dua.title,
                subtitle = dua.source,
                currentIsFavorite = isCurrentFav
            )
            hapticHelper.subtleClick()
        }
    }

    fun isItemFavorite(type: String, itemId: String): Flow<Boolean> {
        return repository.isFavorite(type, itemId)
    }

    // --- Journal Actions ---
    fun addJournalEntry(
        title: String,
        content: String,
        prompt: String,
        allahNameId: Int?,
        allahName: String?,
        mood: String
    ) {
        viewModelScope.launch {
            repository.saveJournalEntry(
                JournalEntryEntity(
                    title = title.ifBlank { "Daily Noor Reflection" },
                    content = content,
                    prompt = prompt,
                    allahNameId = allahNameId,
                    allahName = allahName,
                    mood = mood
                )
            )
            hapticHelper.milestoneCelebration()
        }
    }

    fun deleteJournalEntry(id: Long) {
        viewModelScope.launch {
            repository.deleteJournalEntry(id)
            hapticHelper.subtleClick()
        }
    }

    // --- Tasbih Actions ---
    fun selectDhikrPreset(preset: DhikrPreset) {
        _selectedDhikr.value = preset
        _tasbihTarget.value = preset.defaultTarget
        _tasbihCount.value = 0
        hapticHelper.subtleClick()
    }

    fun incrementTasbih() {
        val newCount = _tasbihCount.value + 1
        _tasbihCount.value = newCount
        hapticHelper.gentleTick()

        if (newCount == _tasbihTarget.value) {
            hapticHelper.milestoneCelebration()
            // Log session automatically on milestone
            viewModelScope.launch {
                repository.logTasbihSession(
                    title = _selectedDhikr.value.title,
                    arabic = _selectedDhikr.value.arabic,
                    target = _tasbihTarget.value,
                    completed = newCount
                )
            }
        }
    }

    fun resetTasbih() {
        if (_tasbihCount.value > 0) {
            viewModelScope.launch {
                repository.logTasbihSession(
                    title = _selectedDhikr.value.title,
                    arabic = _selectedDhikr.value.arabic,
                    target = _tasbihTarget.value,
                    completed = _tasbihCount.value
                )
            }
        }
        _tasbihCount.value = 0
        hapticHelper.subtleClick()
    }

    fun setTasbihTarget(target: Int) {
        _tasbihTarget.value = target
        hapticHelper.subtleClick()
    }

    // --- City & Prayer Location ---
    fun selectCity(city: CityLocation) {
        _selectedCity.value = city
        _prayerTimings.value = PrayerTimeCalculator.calculatePrayerTimes(city)
        hapticHelper.subtleClick()
    }

    // --- AI Counsel ---
    fun setAiPromptInput(input: String) {
        _aiPromptInput.value = input
    }

    fun askAiSpiritualCounsel(prompt: String) {
        if (prompt.isBlank()) return
        _aiCounselState.value = AiCounselUiState.Loading
        viewModelScope.launch {
            val result = repository.askAiSpiritualCounsel(prompt)
            result.onSuccess { responseText ->
                _aiCounselState.value = AiCounselUiState.Success(responseText)
                hapticHelper.milestoneCelebration()
            }.onFailure { error ->
                _aiCounselState.value = AiCounselUiState.Error(
                    error.localizedMessage ?: "Unable to connect to spiritual counselor. Check your network or API key."
                )
            }
        }
    }

    fun clearAiCounsel() {
        _aiCounselState.value = AiCounselUiState.Idle
        _aiPromptInput.value = ""
    }

    // --- Audio Recitation ---
    fun playRecitation(id: String, arabicText: String, fallbackText: String) {
        audioHelper.speak(id, arabicText, fallbackText)
        hapticHelper.subtleClick()
    }

    fun stopRecitation() {
        audioHelper.stop()
    }

    // --- Settings Adjustments ---
    fun setThemeMode(mode: String) {
        _themeMode.value = mode
        hapticHelper.subtleClick()
    }

    fun setArabicFontSize(sizeSp: Int) {
        _arabicFontSizeSp.value = sizeSp.coerceIn(20, 42)
    }

    fun toggleNotifications() {
        _isNotificationEnabled.value = !_isNotificationEnabled.value
        hapticHelper.subtleClick()
    }

    override fun onCleared() {
        super.onCleared()
        audioHelper.shutdown()
        prayerTickerJob?.cancel()
    }
}
