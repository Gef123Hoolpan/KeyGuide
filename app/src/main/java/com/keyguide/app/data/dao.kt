package com.keyguide.app.data

import androidx.room.*

@Dao
interface UserProgressDao {
    @Query("SELECT * FROM user_progress WHERE lessonId = :lessonId")
    suspend fun getProgress(lessonId: String): UserProgress?

    @Query("SELECT * FROM user_progress")
    suspend fun getAllProgress(): List<UserProgress>

    @Query("SELECT * FROM user_progress WHERE completed = 1")
    suspend fun getCompletedLessons(): List<UserProgress>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: UserProgress)

    @Update
    suspend fun updateProgress(progress: UserProgress)

    @Query("DELETE FROM user_progress WHERE lessonId = :lessonId")
    suspend fun deleteProgress(lessonId: String)

    @Query("SELECT COUNT(*) FROM user_progress WHERE completed = 1")
    suspend fun getCompletedCount(): Int
}

@Dao
interface ExerciseStatsDao {
    @Query("SELECT * FROM exercise_stats WHERE lessonId = :lessonId ORDER BY timestamp DESC LIMIT :limit")
    suspend fun getStatsForLesson(lessonId: String, limit: Int): List<ExerciseStats>

    @Query("SELECT * FROM exercise_stats WHERE lessonId = :lessonId AND exerciseIndex = :exerciseIndex ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestStat(lessonId: String, exerciseIndex: Int): ExerciseStats?

    @Query("SELECT AVG(wpm) FROM exercise_stats WHERE lessonId = :lessonId AND completed = 1")
    suspend fun getAverageWpm(lessonId: String): Float?

    @Query("SELECT AVG(accuracy) FROM exercise_stats WHERE lessonId = :lessonId AND completed = 1")
    suspend fun getAverageAccuracy(lessonId: String): Float?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertStat(stat: ExerciseStats): Long

    @Query("DELETE FROM exercise_stats WHERE lessonId = :lessonId")
    suspend fun deleteStatsForLesson(lessonId: String)
}

@Dao
interface DailyStatsDao {
    @Query("SELECT * FROM daily_stats WHERE date = :date")
    suspend fun getDailyStats(date: String): DailyStats?

    @Query("SELECT * FROM daily_stats ORDER BY date DESC LIMIT :days")
    suspend fun getRecentStats(days: Int): List<DailyStats>

    @Query("SELECT SUM(totalTimeMs) FROM daily_stats")
    suspend fun getTotalTimeMs(): Long?

    @Query("SELECT SUM(lessonsCompleted) FROM daily_stats")
    suspend fun getTotalLessonsCompleted(): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyStats(stats: DailyStats)

    @Query("UPDATE daily_stats SET totalTimeMs = totalTimeMs + :timeMs, exercisesCompleted = exercisesCompleted + 1, totalKeystrokes = totalKeystrokes + :keystrokes, totalErrors = totalErrors + :errors WHERE date = :date")
    suspend fun incrementDailyStats(date: String, timeMs: Long, keystrokes: Int, errors: Int)

    @Query("UPDATE daily_stats SET lessonsCompleted = lessonsCompleted + 1, avgWpm = :wpm, avgAccuracy = :accuracy WHERE date = :date")
    suspend fun updateLessonCompletion(date: String, wpm: Float, accuracy: Float)
}

@Dao
interface AchievementDao {
    @Query("SELECT * FROM achievements ORDER BY unlocked DESC, id ASC")
    suspend fun getAllAchievements(): List<Achievement>

    @Query("SELECT * FROM achievements WHERE id = :id")
    suspend fun getAchievement(id: String): Achievement?

    @Query("SELECT * FROM achievements WHERE unlocked = 1")
    suspend fun getUnlockedAchievements(): List<Achievement>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievement(achievement: Achievement)

    @Update
    suspend fun updateAchievement(achievement: Achievement)

    @Query("UPDATE achievements SET unlocked = 1, unlockedAt = :time, progress = 1 WHERE id = :id")
    suspend fun unlockAchievement(id: String, time: Long)

    @Query("UPDATE achievements SET progress = :progress WHERE id = :id")
    suspend fun updateProgress(id: String, progress: Float)
}