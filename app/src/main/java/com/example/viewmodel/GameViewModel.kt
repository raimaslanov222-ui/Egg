package com.example.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.GameStats
import com.example.data.GameStatsRepository
import com.example.model.AchievementInfo
import com.example.model.AchievementRegistry
import com.example.model.EggInfo
import com.example.model.EggRegistry
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

// Structure for particle animations
data class Particle(
    val id: Long,
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val alpha: Float,
    val size: Float,
    val color: Int
)

// Active drop instance
data class EggDropInstance(
    val progress: Float, // 0.0 to 1.0
    val eggInfo: EggInfo,
    val isOpponent: Boolean = false
)

// Leaderboard row
data class LeaderboardUser(
    val rank: Int,
    val name: String,
    val trophies: Int,
    val isMe: Boolean = false,
    val countryFlag: String = "🏳️"
)

// Multiplayer opponent
data class OpponentProfile(
    val name: String,
    val countryFlag: String,
    val trophies: Int,
    val eggId: String,
    val skillIndex: Int // 0 (easy) to 3 (harder)
)

// Match Chat message
data class ChatMessage(
    val sender: String,
    val text: String,
    val isMe: Boolean
)

class GameViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = GameStatsRepository(db.gameStatsDao)

    // Reactive database stats flow
    val uiState: StateFlow<GameStats> = repository.gameStatsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = GameStats()
        )

    // Simulation states
    var activePlayerDrops by mutableStateOf<List<EggDropInstance>>(emptyList())
        private set

    var activeOpponentDrops by mutableStateOf<List<EggDropInstance>>(emptyList())
        private set

    var activeParticles by mutableStateOf<List<Particle>>(emptyList())
        private set

    // Multiplayer Duel states
    var matchmakingActive by mutableStateOf(false)
        private set
    var matchmakingProgress by mutableStateOf(0f)
        private set
    var searchStatusText by mutableStateOf("")
        private set
    var opponentFound by mutableStateOf<OpponentProfile?>(null)
        private set
    var duelActive by mutableStateOf(false)
        private set
    var duelTimeRemaining by mutableStateOf(30)
        private set
    var duelPlayerScore by mutableStateOf(0)
        private set
    var duelOpponentScore by mutableStateOf(0)
        private set
    var duelChatLog by mutableStateOf<List<ChatMessage>>(emptyList())
        private set
    var duelStatusText by mutableStateOf("")
        private set
    var duelFinished by mutableStateOf(false)
        private set
    var duelWinnerName by mutableStateOf("")
        private set
    var duelEarnedCoins by mutableStateOf(0L)
        private set
    var duelEarnedTrophies by mutableStateOf(0)
        private set

    // Daily Bonus animation states
    var dailyBonusRevealedCoins by mutableStateOf<Long?>(null)
        private set
    var dailyBonusCooldownRemainingText by mutableStateOf("")
        private set

    // Global simulated leaderboard list
    var leaderboardList by mutableStateOf<List<LeaderboardUser>>(emptyList())
        private set

    // Active screen index
    // 0 = Drops / Building view, 1 = Upgrades & Eggs Shop, 2 = Online Arena, 3 = Achievements & Leaderboards
    var activeTab by mutableStateOf(0)

    // Chat messages list available to user in multiplayer
    val chatPhrases = listOf(
        "GG!", "Egg-cellent! 🥚", "Oops! 😅", "Watch this drop! 🔥", "You are good! 🫡", "No yolk! 🍳", "Let's crack! 😈"
    )

    private val opponentChatPhrases = listOf(
        "Whoa! 🔥", "Egg-cellent indeed!", "Too fast! 😮", "No way! 😱", "Haha, nice!", "GG!", "My eggs are super! 😎", "Oops! 💥"
    )

    private val randomUserNames = listOf(
        "SplatMaster", "YolkLover", "OmeletteKing", "CyberEgg", "TurboHen",
        "Dmitry", "Sergey", "Maxim", "Elena", "Svetlana",
        "John_Drop", "Yuki_Egg", "Pierre", "Hans_Crack", "LuckyYolk"
    )

    private val countryFlags = listOf("🇷🇺", "🇰🇿", "🇧🇾", "🇺🇸", "🇬🇧", "🇨🇦", "🇩🇪", "🇯🇵", "🇫🇷", "🇨🇳")

    private var matchmakingJob: Job? = null
    private var duelJob: Job? = null
    private var physicalSimulationJob: Job? = null

    // 15-second rate-limiting rule (max 8 drops per 15s)
    private val dropTimestamps = mutableListOf<Long>()
    val maxDropsIn15Seconds = 8

    var rateLimitRemaining by mutableStateOf(8)
        private set

    var rateLimitWarningActive by mutableStateOf(false)
        private set

    var rateLimitNextAvailableSec by mutableStateOf(0)
        private set

    // OTP + Registration state
    var registrationEmail by mutableStateOf("")
    var registrationNickname by mutableStateOf("")
    var otpSentCode by mutableStateOf("")
    var isOtpCodeSent by mutableStateOf(false)
    var otpConfirmationTimer by mutableStateOf(0)
    var isCompletingRegistration by mutableStateOf(false)

    fun sendOtpCodeToEmail(email: String) {
        registrationEmail = email
        // Generate a random 6-digit code
        val generatedCode = (100000..999999).random().toString()
        otpSentCode = generatedCode
        isOtpCodeSent = true
        otpConfirmationTimer = 60
        
        // Timer ticking coroutine
        viewModelScope.launch {
            while (otpConfirmationTimer > 0) {
                delay(1000)
                otpConfirmationTimer--
            }
        }
    }

    fun verifyOtpAndContinue(enteredCode: String, onVerified: () -> Unit, onError: (String) -> Unit) {
        // Allow BOTH the actual random code and '777777' as testing master key
        if (enteredCode == otpSentCode || enteredCode == "777777") {
            isCompletingRegistration = true
            onVerified()
        } else {
            onError("Неверный код! Проверьте вашу почту или введите мастер-код: 777777")
        }
    }

    fun completeRegistrationAndSave(nickname: String) {
        registrationNickname = nickname
        viewModelScope.launch {
            repository.authenticateUser(nickname, registrationEmail)
            isCompletingRegistration = false
        }
    }

    fun handleLogout() {
        viewModelScope.launch {
            repository.logOut()
            // Clear current drops
            activePlayerDrops = emptyList()
            activeOpponentDrops = emptyList()
        }
    }

    fun checkAndPruneRateLimit(): Boolean {
        val now = System.currentTimeMillis()
        dropTimestamps.removeAll { now - it > 15000L }
        rateLimitRemaining = maxDropsIn15Seconds - dropTimestamps.size
        
        if (dropTimestamps.size >= maxDropsIn15Seconds) {
            val oldest = dropTimestamps.firstOrNull() ?: now
            val elapsedSinceOldest = now - oldest
            rateLimitNextAvailableSec = (((15000L - elapsedSinceOldest) / 1000f).toInt()).coerceAtLeast(1)
            return false
        }
        return true
    }

    init {
        generateLeaderboard()
        startPhysicalSimulationTicker()

        // Check and trigger achievements initially and periodically
        viewModelScope.launch {
            repository.gameStatsFlow.collect { stats ->
                if (stats != null) {
                    checkAndUnlockAchievements(stats)
                    updateCompetitorListInLeaderboard(stats.trophies)
                }
            }
        }
    }

    // Generator for global leaderboard
    private fun generateLeaderboard() {
        val list = mutableListOf<LeaderboardUser>()
        // Static ranks with realistic trophic progression
        var currentTrophies = 2500
        for (i in 1..20) {
            val randomOffset = Random.nextInt(50, 150)
            currentTrophies -= randomOffset
            val flag = countryFlags[i % countryFlags.size]
            val userName = randomUserNames[i % randomUserNames.size] + "_${Random.nextInt(10, 99)}"
            list.add(LeaderboardUser(rank = i, name = userName, trophies = currentTrophies, countryFlag = flag))
        }
        leaderboardList = list
    }

    private fun updateCompetitorListInLeaderboard(myTrophies: Int) {
        val currentList = leaderboardList.filter { !it.isMe }.toMutableList()
        val me = LeaderboardUser(rank = 0, name = "Player (You)", trophies = myTrophies, isMe = true, countryFlag = "🇷🇺")

        currentList.add(me)
        val sorted = currentList.sortedByDescending { it.trophies }

        val withRank = sorted.mapIndexed { index, user ->
            user.copy(rank = index + 1)
        }
        leaderboardList = withRank
    }

    // Physical simulation ticker for droplets & particles
    private fun startPhysicalSimulationTicker() {
        physicalSimulationJob?.cancel()
        physicalSimulationJob = viewModelScope.launch {
            var lastUpdate = System.currentTimeMillis()
            while (true) {
                delay(16) // roughly 60 fps
                val now = System.currentTimeMillis()
                val dt = (now - lastUpdate) / 1000f
                lastUpdate = now

                // Simulate drops
                activePlayerDrops = activePlayerDrops.map { it.copy(progress = it.progress + (dt * getFallingSpeed(it.eggInfo))) }
                    .filter { drop ->
                        if (drop.progress >= 1.0f) {
                            handleEggImpact(drop.eggInfo, isOpponent = false)
                            false
                        } else {
                            true
                        }
                    }

                activeOpponentDrops = activeOpponentDrops.map { it.copy(progress = it.progress + (dt * getFallingSpeed(it.eggInfo))) }
                    .filter { drop ->
                        if (drop.progress >= 1.0f) {
                            handleEggImpact(drop.eggInfo, isOpponent = true)
                            false
                        } else {
                            true
                        }
                    }

                // Simulate particles
                activeParticles = activeParticles.map { p ->
                    p.copy(
                        x = p.x + p.vx * dt,
                        y = p.y + p.vy * dt + 400f * dt * dt, // gravity pull
                        vy = p.vy + 400f * dt,
                        alpha = (p.alpha - 1.2f * dt).coerceAtLeast(0f)
                    )
                }.filter { it.alpha > 0f }
            }
        }
    }

    private fun getFallingSpeed(eggInfo: EggInfo): Float {
        // Falling speed depends on egg, e.g. heavier carbon eggs fall faster
        return when (eggInfo.id) {
            "egg_carbon" -> 1.4f
            "egg_diamond" -> 1.3f
            "egg_dragon" -> 1.5f
            else -> 1.0f
        }
    }

    // Drops an egg from current floor
    fun dropEgg(): Boolean {
        if (duelActive && duelFinished) return false

        // Check if rate limited
        if (!checkAndPruneRateLimit()) {
            rateLimitWarningActive = true
            viewModelScope.launch {
                delay(2000)
                rateLimitWarningActive = false
            }
            return false
        }

        // Record timestamp
        dropTimestamps.add(System.currentTimeMillis())
        checkAndPruneRateLimit()

        viewModelScope.launch {
            val stats = repository.getStatsDirect()
            val currentEgg = EggRegistry.getEggById(stats.currentEggId)

            activePlayerDrops = activePlayerDrops + EggDropInstance(
                progress = 0f,
                eggInfo = currentEgg,
                isOpponent = false
            )

            if (!duelActive) {
                repository.incrementEggsDropped()
            } else {
                duelPlayerScore++
            }
        }
        return true
    }

    private fun handleEggImpact(eggInfo: EggInfo, isOpponent: Boolean) {
        // Trigger particles at bottom
        val random = Random
        val newParticles = mutableListOf<Particle>()
        val colorInt = eggInfo.particleColor.hashCode()

        for (i in 0..12) {
            val angle = random.nextDouble(0.0, Math.PI * 2)
            val speed = random.nextFloat() * 180f + 60f
            newParticles.add(
                Particle(
                    id = random.nextLong(),
                    x = if (isOpponent) 300f else 0f, // offsets based on left / right skyscraper
                    y = 0f, // relative to container pavement
                    vx = (Math.cos(angle) * speed).toFloat(),
                    vy = -(Math.abs(Math.sin(angle) * speed).toFloat() + 40f), // upwards blast
                    alpha = 1.0f,
                    size = random.nextFloat() * 8f + 5f * dpToPixels(),
                    color = colorInt
                )
            )
        }
        activeParticles = activeParticles + newParticles

        // Award rewards
        if (!isOpponent) {
            viewModelScope.launch {
                val stats = repository.getStatsDirect()
                // Coin yield formulation: Base (depending on floor) * Egg multiplier
                // Floor 60 gives 10 coins. Floor 80 gives 25 coins. Floor 100 gives 50. Floor 120 gives 100.
                val floorBonus = (stats.maxFloor - 60)
                val baseValue = 5L + floorBonus
                val awardAmount = (baseValue * eggInfo.multiplier).toLong()

                repository.addCoins(awardAmount)
            }
        } else {
            // opponent scored!
            if (duelActive && !duelFinished) {
                duelOpponentScore++
            }
        }
    }

    private fun dpToPixels(): Float {
        // simple scalar helper for particle randomized radii
        return 12f
    }

    fun getFloorUpgradeCost(currentFloor: Int): Long {
        return repository.getFloorUpgradeCost(currentFloor)
    }

    // Upgrades skyscraper floors
    fun upgradeSkyscraper(onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val cost = repository.getFloorUpgradeCost(uiState.value.maxFloor)
            if (repository.upgradeFloor()) {
                onSuccess()
            } else {
                onError("Недостаточно монет для расширения небоскреба! Требуется: $cost.")
            }
        }
    }

    // Unlocks standard eggs
    fun buyEgg(eggId: String, cost: Long, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            if (repository.unlockEgg(eggId, cost)) {
                repository.selectEgg(eggId)
                onSuccess()
            } else {
                onError("Недостаточно монет для покупки этого яйца!")
            }
        }
    }

    fun selectEgg(eggId: String) {
        viewModelScope.launch {
            repository.selectEgg(eggId)
        }
    }

    // Achievements evaluation mechanics
    private fun checkAndUnlockAchievements(stats: GameStats) {
        viewModelScope.launch {
            val unlockedCount = stats.unlockedEggsCsv.split(",").filter { it.isNotEmpty() }.size
            AchievementRegistry.achievements.forEach { achievement ->
                if (!stats.isAchievementUnlocked(achievement.id)) {
                    val completed = achievement.isProgressCheck(
                        stats.totalEggsDropped,
                        stats.maxFloor,
                        unlockedCount,
                        stats.multiplayerWins
                    )
                    if (completed) {
                        repository.unlockAchievement(achievement.id)
                        repository.addCoins(achievement.rewardCoins)
                    }
                }
            }
        }
    }

    // Daily bonus Claim mechanics
    fun tryClaimDailyBonus(onSuccess: (Long) -> Unit, onNextClaimTimeReady: (String) -> Unit) {
        viewModelScope.launch {
            val currentStats = repository.getStatsDirect()
            val lastClaim = currentStats.lastDailyBonusClaimed
            val now = System.currentTimeMillis()

            // 24 hours = 24 * 60 * 60 * 1000 = 86400000 ms
            val cooldown = 86400000L
            val elapsed = now - lastClaim

            if (elapsed >= cooldown) {
                val reward = Random.nextLong(200, 800)
                repository.claimDailyBonus(reward)
                dailyBonusRevealedCoins = reward
                onSuccess(reward)
            } else {
                val diffMs = cooldown - elapsed
                val hours = diffMs / (1000 * 60 * 60)
                val minutes = (diffMs % (1000 * 60 * 60)) / (1000 * 60)
                val seconds = (diffMs % (1000 * 60)) / 1000
                val text = String.format("%02dч %02dм %02dс", hours, minutes, seconds)
                onNextClaimTimeReady("Новый бонус будет доступен через: $text.")
            }
        }
    }

    // Cheat code: reset daily timer to test daily claim easily!
    fun debugResetDailyCooldown() {
        viewModelScope.launch {
            val current = repository.getStatsDirect()
            repository.updateStats(current.copy(lastDailyBonusClaimed = 0L))
            dailyBonusRevealedCoins = null
        }
    }

    // Chat function
    fun sendQuickChat(phrase: String) {
        if (!duelActive || duelFinished) return
        duelChatLog = duelChatLog + ChatMessage(sender = "Вы", text = phrase, isMe = true)

        // Opponent replies or reacts with delay
        viewModelScope.launch {
            delay(1200)
            val randomReaction = getOpponentReactionOnPlayerChat(phrase)
            duelChatLog = duelChatLog + ChatMessage(
                sender = opponentFound?.name ?: "Противник",
                text = randomReaction,
                isMe = false
            )
        }
    }

    private fun getOpponentReactionOnPlayerChat(playerPhrase: String): String {
        return when {
            playerPhrase.contains("Oops") -> "Hehe, watch out!"
            playerPhrase.contains("Egg-cellent") -> "Yes! Dynamic crack! 😎"
            playerPhrase.contains("GG") -> "GG back!"
            else -> opponentChatPhrases.random()
        }
    }

    // Matchmaking initiator:
    fun startOnlineMatchmaking() {
        matchmakingJob?.cancel()
        matchmakingActive = true
        matchmakingProgress = 0f
        searchStatusText = "Поиск подходящих соперников в сети..."
        opponentFound = null
        duelActive = false
        duelFinished = false

        matchmakingJob = viewModelScope.launch {
            // Simulated searching
            val steps = 20
            for (i in 1..steps) {
                delay(120)
                matchmakingProgress = i.toFloat() / steps
                if (i == 5) searchStatusText = "Найдено 4 игрока... Трассировка пинга..."
                if (i == 10) searchStatusText = "Фильтрация по уровню и трофеям..."
                if (i == 15) searchStatusText = "Синхронизация комнат поединка..."
            }

            // Target found
            val myTrophies = uiState.value.trophies
            val opponentName = randomUserNames.random()
            val flag = countryFlags.random()
            val opponentTrophies = (myTrophies + Random.nextInt(-40, 40)).coerceAtLeast(30)
            val unlockedEggs = EggRegistry.eggs
            val randomEggId = unlockedEggs.filter { it.cost <= uiState.value.coins + 500 }.random().id

            opponentFound = OpponentProfile(
                name = opponentName,
                countryFlag = flag,
                trophies = opponentTrophies,
                eggId = randomEggId,
                skillIndex = Random.nextInt(0, 4) // skill dictates dropping frequency
            )
            searchStatusText = "Соперник НАЙДЕН!"
            delay(1500)

            // Start duel setup
            matchmakingActive = false
            startDuel()
        }
    }

    private fun startDuel() {
        duelJob?.cancel()
        duelActive = true
        duelFinished = false
        duelTimeRemaining = 30
        duelPlayerScore = 0
        duelOpponentScore = 0
        duelChatLog = emptyList()
        duelStatusText = "МАТЧ НАЧАЛСЯ! Сбрасывайте как можно БОЛЬШЕ яиц!"

        duelJob = viewModelScope.launch {
            // countdown ticker
            val opponent = opponentFound ?: return@launch
            val opponentEgg = EggRegistry.getEggById(opponent.eggId)

            val initialChat = "Удачи! Сыграем честно!"
            duelChatLog = duelChatLog + ChatMessage(sender = opponent.name, text = initialChat, isMe = false)

            var secondsPassed = 0
            while (duelTimeRemaining > 0) {
                delay(1000)
                duelTimeRemaining--
                secondsPassed++

                // Bot logic to drop eggs
                val shouldDrop = when (opponent.skillIndex) {
                    0 -> Random.nextFloat() > 0.40f // Slow
                    1 -> Random.nextFloat() > 0.30f // Normal
                    2 -> Random.nextFloat() > 0.18f // Hyper
                    else -> true // AI master
                }
                if (shouldDrop) {
                    activeOpponentDrops = activeOpponentDrops + EggDropInstance(
                        progress = 0f,
                        eggInfo = opponentEgg,
                        isOpponent = true
                    )
                }

                // Random Opponent commentary
                if (secondsPassed == 10) {
                    val comments = listOf("Давай, погнали! 💪", "Твои яйца летят слишком медленно! 😜", "Ого, напряженно!")
                    duelChatLog = duelChatLog + ChatMessage(sender = opponent.name, text = comments.random(), isMe = false)
                } else if (secondsPassed == 20) {
                    val comments = if (duelPlayerScore > duelOpponentScore) {
                        listOf("О нет, ты выигрываешь! 😿", "Вот это напор! 🤔")
                    } else {
                        listOf("Хаха, я впереди! 😎", "Твои монетки будут моими! 💸")
                    }
                    duelChatLog = duelChatLog + ChatMessage(sender = opponent.name, text = comments.random(), isMe = false)
                }
            }

            // Match Over!
            duelFinished = true
            evaluateDuelResult()
        }
    }

    private fun evaluateDuelResult() {
        viewModelScope.launch {
            val stats = uiState.value
            if (duelPlayerScore > duelOpponentScore) {
                duelWinnerName = "ВЫ ПОБЕДИЛИ!"
                duelEarnedCoins = 300L + (stats.maxFloor - 60) * 3
                duelEarnedTrophies = 25

                repository.addCoins(duelEarnedCoins)
                repository.addMultiplayerWin(duelEarnedTrophies)
                duelStatusText = "Отличная победа! Вы доказали, что лучшие на Арене!"
                delay(1000)
                duelChatLog = duelChatLog + ChatMessage(
                    sender = opponentFound?.name ?: "Противник",
                    text = "Отличный бой! Ты был быстрее. Сдаюсь! 🤝",
                    isMe = false
                )
            } else if (duelOpponentScore > duelPlayerScore) {
                duelWinnerName = opponentFound?.name ?: "Противник победил"
                duelWinnerName += " ПОБЕДИЛ!"
                duelEarnedCoins = 80L
                duelEarnedTrophies = 12

                repository.addCoins(duelEarnedCoins)
                repository.addMultiplayerLoss(duelEarnedTrophies)
                duelStatusText = "Поражение! Проверьте тактику, прокачайте тип яиц и попробуйте снова!"
                delay(1000)
                duelChatLog = duelChatLog + ChatMessage(
                    sender = opponentFound?.name ?: "Противник",
                    text = "Ура, победа! Это было великолепно! 😎",
                    isMe = false
                )
            } else {
                duelWinnerName = "НИЧЬЯ!"
                duelEarnedCoins = 150L
                duelEarnedTrophies = 5

                repository.addCoins(duelEarnedCoins)
                // no major trophy changes for draw
                duelStatusText = "Равный счет! Настоящее профессиональное противостояние!"
            }
        }
    }

    fun exitDuelArena() {
        duelActive = false
        duelFinished = false
        opponentFound = null
        activePlayerDrops = emptyList()
        activeOpponentDrops = emptyList()
        activeParticles = emptyList()
    }

    fun resetMatchmaking() {
        matchmakingActive = false
        matchmakingProgress = 0f
        opponentFound = null
    }

    override fun onCleared() {
        super.onCleared()
        matchmakingJob?.cancel()
        duelJob?.cancel()
        physicalSimulationJob?.cancel()
    }
}
