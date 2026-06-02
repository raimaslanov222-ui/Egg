package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GameStatsRepository(private val dao: GameStatsDao) {

    // Helper to get stats, mapping null to default GameStats so the UI always has state
    val gameStatsFlow: Flow<GameStats> = dao.getGameStatsFlow().map { it ?: GameStats() }

    suspend fun getStatsDirect(): GameStats {
        return dao.getGameStatsDirect() ?: GameStats()
    }

    suspend fun updateStats(stats: GameStats) {
        dao.insertOrUpdate(stats)
    }

    suspend fun addCoins(amount: Long) {
        val current = getStatsDirect()
        updateStats(current.copy(coins = current.coins + amount))
    }

    suspend fun spendCoins(amount: Long): Boolean {
        val current = getStatsDirect()
        return if (current.coins >= amount) {
            updateStats(current.copy(coins = current.coins - amount))
            true
        } else {
            false
        }
    }

    suspend fun upgradeFloor(): Boolean {
        val current = getStatsDirect()
        // Cost formulation: each extra floor above 60 increases cost
        val cost = getFloorUpgradeCost(current.maxFloor)
        if (current.coins >= cost) {
            updateStats(current.copy(
                coins = current.coins - cost,
                maxFloor = current.maxFloor + 5 // Upgrade in waves of 5 floors
            ))
            return true
        }
        return false
    }

    suspend fun unlockEgg(eggId: String, cost: Long): Boolean {
        val current = getStatsDirect()
        if (current.isEggUnlocked(eggId)) {
            return true
        }
        if (current.coins >= cost) {
            val list = current.unlockedEggsCsv.split(",").toMutableList()
            list.add(eggId)
            updateStats(current.copy(
                coins = current.coins - cost,
                unlockedEggsCsv = list.distinct().joinToString(",")
            ))
            return true
        }
        return false
    }

    suspend fun selectEgg(eggId: String) {
        val current = getStatsDirect()
        if (current.isEggUnlocked(eggId)) {
            updateStats(current.copy(currentEggId = eggId))
        }
    }

    suspend fun incrementEggsDropped() {
        val current = getStatsDirect()
        updateStats(current.copy(totalEggsDropped = current.totalEggsDropped + 1))
    }

    suspend fun addMultiplayerWin(trophyBonus: Int) {
        val current = getStatsDirect()
        updateStats(current.copy(
            multiplayerWins = current.multiplayerWins + 1,
            trophies = current.trophies + trophyBonus
        ))
    }

    suspend fun addMultiplayerLoss(trophyDeduction: Int) {
        val current = getStatsDirect()
        val newTrophies = (current.trophies - trophyDeduction).coerceAtLeast(0)
        updateStats(current.copy(trophies = newTrophies))
    }

    suspend fun claimDailyBonus(rewardCoins: Long) {
        val current = getStatsDirect()
        updateStats(current.copy(
            coins = current.coins + rewardCoins,
            lastDailyBonusClaimed = System.currentTimeMillis()
        ))
    }

    suspend fun unlockAchievement(achievementId: String) {
        val current = getStatsDirect()
        if (!current.isAchievementUnlocked(achievementId)) {
            val list = current.unlockedAchievementsCsv.split(",").toMutableList()
            list.add(achievementId)
            updateStats(current.copy(
                unlockedAchievementsCsv = list.distinct().filter { it.isNotEmpty() }.joinToString(",")
            ))
        }
    }

    suspend fun authenticateUser(nickname: String, email: String) {
        val current = getStatsDirect()
        updateStats(current.copy(nickname = nickname, email = email, isAuthenticated = true))
    }

    suspend fun logOut() {
        val current = getStatsDirect()
        updateStats(current.copy(nickname = "", email = "", isAuthenticated = false))
    }

    fun getFloorUpgradeCost(currentFloor: Int): Long {
        val diff = (currentFloor - 60) / 5
        return 200L + (diff * 150L) // cost escalates with current floors
    }
}
