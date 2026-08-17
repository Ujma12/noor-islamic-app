package com.example.data.repository

import com.example.data.db.*
import com.example.data.model.*
import com.example.data.network.GeminiApiClient
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class NoorRepository(private val database: AppDatabase) {

    // 99 Names Data Access
    fun getAllNames(): List<AllahName> = AllahNamesData.names

    fun getNameById(id: Int): AllahName? = AllahNamesData.names.find { it.id == id }

    fun getNameOfTheDay(): AllahName {
        val calendar = Calendar.getInstance()
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        return AllahNamesData.getNameForDayOfYear(dayOfYear)
    }

    fun searchNames(query: String, category: NameCategory? = null): List<AllahName> {
        return AllahNamesData.names.filter { name ->
            val matchesQuery = query.isBlank() ||
                    name.transliteration.contains(query, ignoreCase = true) ||
                    name.englishMeaning.contains(query, ignoreCase = true) ||
                    name.arabic.contains(query, ignoreCase = true) ||
                    name.reflection.contains(query, ignoreCase = true)
            val matchesCategory = category == null || name.category == category
            matchesQuery && matchesCategory
        }
    }

    // Duas Data Access
    fun getAllDuas(): List<Dua> = DuasData.duas

    fun getDuaById(id: String): Dua? = DuasData.duas.find { it.id == id }

    fun getDuasByMood(mood: MoodCategory): List<Dua> {
        return if (mood == MoodCategory.ALL) {
            DuasData.duas
        } else {
            DuasData.duas.filter { it.category == mood }
        }
    }

    fun searchDuas(query: String, mood: MoodCategory = MoodCategory.ALL): List<Dua> {
        return DuasData.duas.filter { dua ->
            val matchesMood = (mood == MoodCategory.ALL) || (dua.category == mood)
            val matchesQuery = query.isBlank() ||
                    dua.title.contains(query, ignoreCase = true) ||
                    dua.translation.contains(query, ignoreCase = true) ||
                    dua.transliteration.contains(query, ignoreCase = true) ||
                    dua.benefit.contains(query, ignoreCase = true) ||
                    dua.source.contains(query, ignoreCase = true)
            matchesMood && matchesQuery
        }
    }

    // Room Database Operations - Journal
    val allJournalEntries: Flow<List<JournalEntryEntity>> = database.journalDao().getAllEntries()
    val journalEntryCount: Flow<Int> = database.journalDao().getEntryCount()

    suspend fun saveJournalEntry(entry: JournalEntryEntity): Long {
        return database.journalDao().insertEntry(entry)
    }

    suspend fun deleteJournalEntry(id: Long) {
        database.journalDao().deleteById(id)
    }

    // Room Database Operations - Favorites
    val allFavorites: Flow<List<FavoriteEntity>> = database.favoriteDao().getAllFavorites()

    fun isFavorite(type: String, itemId: String): Flow<Boolean> {
        return database.favoriteDao().isFavorite(type, itemId)
    }

    suspend fun toggleFavorite(type: String, itemId: String, title: String, subtitle: String, currentIsFavorite: Boolean) {
        if (currentIsFavorite) {
            database.favoriteDao().removeFavorite(type, itemId)
        } else {
            database.favoriteDao().addFavorite(
                FavoriteEntity(
                    itemType = type,
                    itemId = itemId,
                    title = title,
                    subtitle = subtitle
                )
            )
        }
    }

    // Room Database Operations - Tasbih
    val recentTasbihSessions: Flow<List<TasbihSessionEntity>> = database.tasbihDao().getRecentSessions()
    val totalDhikrCount: Flow<Int?> = database.tasbihDao().getTotalDhikrCount()

    suspend fun logTasbihSession(title: String, arabic: String, target: Int, completed: Int) {
        database.tasbihDao().insertSession(
            TasbihSessionEntity(
                dhikrTitle = title,
                arabicText = arabic,
                targetCount = target,
                completedCount = completed
            )
        )
    }

    // Room Database Operations - Prayer Logs
    fun getPrayerLogForDate(dateString: String): Flow<PrayerLogEntity?> {
        return database.prayerLogDao().getLogForDate(dateString)
    }

    suspend fun updatePrayerLog(log: PrayerLogEntity) {
        database.prayerLogDao().insertOrUpdateLog(log)
    }

    // Gemini AI Spiritual Assistant
    suspend fun askAiSpiritualCounsel(prompt: String): Result<String> {
        return GeminiApiClient.askDuaAndReflection(prompt)
    }
}
