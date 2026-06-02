package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_stats")
data class GameStats(
    @PrimaryKey val id: Int = 1,
    val coins: Long = 100L,
    val maxFloor: Int = 60,
    val currentEggId: String = "egg_common",
    val totalEggsDropped: Int = 0,
    val multiplayerWins: Int = 0,
    val trophies: Int = 100,
    val lastDailyBonusClaimed: Long = 0L,
    val unlockedEggsCsv: String = "egg_common",
    val unlockedAchievementsCsv: String = "",
    val nickname: String = "",
    val email: String = "",
    val isAuthenticated: Boolean = false
) {
    fun isEggUnlocked(eggId: String): Boolean {
        return unlockedEggsCsv.split(",").contains(eggId)
    }

    fun isAchievementUnlocked(achievementId: String): Boolean {
        return unlockedAchievementsCsv.split(",").contains(achievementId)
    }
}
