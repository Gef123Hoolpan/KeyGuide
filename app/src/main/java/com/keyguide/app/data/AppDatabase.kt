package com.keyguide.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        UserProgress::class,
        ExerciseStats::class,
        DailyStats::class,
        Achievement::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userProgressDao(): UserProgressDao
    abstract fun exerciseStatsDao(): ExerciseStatsDao
    abstract fun dailyStatsDao(): DailyStatsDao
    abstract fun achievementDao(): AchievementDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "keyguide_db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

class Converters {
    @TypeConverter
    fun fromFinger(finger: Finger?): String? = finger?.name

    @TypeConverter
    fun toFinger(name: String?): Finger? = name?.let { Finger.valueOf(it) }

    @TypeConverter
    fun fromHand(hand: Hand?): String? = hand?.name

    @TypeConverter
    fun toHand(name: String?): Hand? = name?.let { Hand.valueOf(it) }

    @TypeConverter
    fun fromDifficulty(difficulty: Difficulty?): String? = difficulty?.name

    @TypeConverter
    fun toDifficulty(name: String?): Difficulty? = name?.let { Difficulty.valueOf(it) }

    @TypeConverter
    fun fromExerciseType(type: ExerciseType?): String? = type?.name

    @TypeConverter
    fun toExerciseType(name: String?): ExerciseType? = name?.let { ExerciseType.valueOf(it) }

    @TypeConverter
    fun fromGraphicsQuality(quality: GraphicsQuality?): String? = quality?.name

    @TypeConverter
    fun toGraphicsQuality(name: String?): GraphicsQuality? = name?.let { GraphicsQuality.valueOf(it) }

    @TypeConverter
    fun fromThemeMode(mode: ThemeMode?): String? = mode?.name

    @TypeConverter
    fun toThemeMode(name: String?): ThemeMode? = name?.let { ThemeMode.valueOf(it) }

    @TypeConverter
    fun fromKeyboardLayout(layout: KeyboardLayout?): String? = layout?.name

    @TypeConverter
    fun toKeyboardLayout(name: String?): KeyboardLayout? = name?.let { KeyboardLayout.valueOf(it) }
}