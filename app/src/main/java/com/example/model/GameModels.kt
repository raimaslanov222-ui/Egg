package com.example.model

import androidx.compose.ui.graphics.Color

data class EggInfo(
    val id: String,
    val name: String,
    val nameRu: String,
    val cost: Long,
    val multiplier: Double,
    val desc: String,
    val descRu: String,
    val color: Color,
    val emoji: String,
    val particleColor: Color
)

object EggRegistry {
    val eggs = listOf(
        EggInfo(
            id = "egg_common",
            name = "Chicken Egg",
            nameRu = "Обычное яйцо",
            cost = 0L,
            multiplier = 1.0,
            desc = "A standard farm fresh egg. Smashes beautifully.",
            descRu = "Обычное куриное яйцо с фермы. Приятно бьется.",
            color = Color(0xFFFBF4E4),
            emoji = "🥚",
            particleColor = Color(0xFFFFD54F) // Egg yolk yellow
        ),
        EggInfo(
            id = "egg_golden",
            name = "Golden Egg",
            nameRu = "Золотое яйцо",
            cost = 350L,
            multiplier = 2.5,
            desc = "Coated in pure gold. Creates a shiny splash!",
            descRu = "Покрыто чистым золотом. Оставляет сверкающий след!",
            color = Color(0xFFFFD700),
            emoji = "✨🥚",
            particleColor = Color(0xFFFFC107)
        ),
        EggInfo(
            id = "egg_alien",
            name = "Alien Slime Egg",
            nameRu = "Инопланетное яйцо",
            cost = 1200L,
            multiplier = 6.0,
            desc = "Imported from Nebula-9. Drops toxic neon slime.",
            descRu = "Доставлено из туманности Небула-9. Оставляет неоновую слизь.",
            color = Color(0xFF00FFCC),
            emoji = "🛸🥚",
            particleColor = Color(0xFF39FF14) // Neon green
        ),
        EggInfo(
            id = "egg_carbon",
            name = "Carbon fiber Egg",
            nameRu = "Карбоновое яйцо",
            cost = 4500L,
            multiplier = 15.0,
            desc = "Heavy-grade carbon. Impact causes shockwaves!",
            descRu = "Тяжелый углепластик. Удар генерирует сейсмические волны!",
            color = Color(0xFF303030),
            emoji = "🖤",
            particleColor = Color(0xFF757575)
        ),
        EggInfo(
            id = "egg_diamond",
            name = "Diamond Egg",
            nameRu = "Алмазное яйцо",
            cost = 15000L,
            multiplier = 50.0,
            desc = "Cut from solid diamond crystal. Exquisitely precious.",
            descRu = "Вырезано из цельного кристалла алмаза. Невероятно ценно.",
            color = Color(0xFFE2F6FF),
            emoji = "💎",
            particleColor = Color(0xFF00B0FF)
        ),
        EggInfo(
            id = "egg_dragon",
            name = "Magma Dragon Egg",
            nameRu = "Яйцо Магма-Дракона",
            cost = 90000L,
            multiplier = 200.0,
            desc = "Laid in active volcanoes. Explodes on impact!",
            descRu = "Снесено в жерле активного вулкана. Огненный бабах при ударе!",
            color = Color(0xFFFF2A2A),
            emoji = "🐉",
            particleColor = Color(0xFFFF5722)
        )
    )

    fun getEggById(id: String): EggInfo {
        return eggs.find { it.id == id } ?: eggs[0]
    }
}

data class AchievementInfo(
    val id: String,
    val title: String,
    val titleRu: String,
    val desc: String,
    val descRu: String,
    val rewardCoins: Long,
    val badgeEmoji: String,
    val isProgressCheck: (totalDrops: Int, maxFloor: Int, eggsUnlockedCount: Int, mpWins: Int) -> Boolean
)

object AchievementRegistry {
    val achievements = listOf(
        AchievementInfo(
            id = "first_drop",
            title = "First Crack",
            titleRu = "Первая скорлупа",
            desc = "Successfully drop and shatter your first egg.",
            descRu = "Успешно сбросьте и разбейте свое первое яйцо.",
            rewardCoins = 100L,
            badgeEmoji = "🍳",
            isProgressCheck = { totalDrops, _, _, _ -> totalDrops >= 1 }
        ),
        AchievementInfo(
            id = "egg_dropper_10",
            title = "Egg Veteran I",
            titleRu = "Яичный ветеран I",
            desc = "Drop 10 eggs down the skyscraper.",
            descRu = "Сбросьте 10 яиц с небоскреба.",
            rewardCoins = 300L,
            badgeEmoji = "🗑️",
            isProgressCheck = { totalDrops, _, _, _ -> totalDrops >= 10 }
        ),
        AchievementInfo(
            id = "egg_dropper_100",
            title = "Egg Veteran II",
            titleRu = "Яичный ветеран II",
            desc = "Drop 100 eggs down the skyscraper.",
            descRu = "Сбросьте 100 яиц с небоскреба.",
            rewardCoins = 2500L,
            badgeEmoji = "🏆",
            isProgressCheck = { totalDrops, _, _, _ -> totalDrops >= 100 }
        ),
        AchievementInfo(
            id = "sky_high_80",
            title = "Stratosphere I",
            titleRu = "Стратосфера I",
            desc = "Upgrade the skyscraper height to floor 80.",
            descRu = "Увеличьте высоту небоскреба до 80-го этажа.",
            rewardCoins = 1000L,
            badgeEmoji = "🏢",
            isProgressCheck = { _, maxFloor, _, _ -> maxFloor >= 80 }
        ),
        AchievementInfo(
            id = "sky_high_120",
            title = "Stratosphere II",
            titleRu = "Стратосфера II",
            desc = "Upgrade the skyscraper height to floor 120.",
            descRu = "Увеличьте высоту небоскреба до 120-го этажа.",
            rewardCoins = 8000L,
            badgeEmoji = "🚀",
            isProgressCheck = { _, maxFloor, _, _ -> maxFloor >= 120 }
        ),
        AchievementInfo(
            id = "collector_4",
            title = "Egg Collector",
            titleRu = "Коллекционер яиц",
            desc = "Unlock at least 4 unique egg types.",
            descRu = "Откройте как минимум 4 уникальных вида яиц.",
            rewardCoins = 1500L,
            badgeEmoji = "🪺",
            isProgressCheck = { _, _, unlockedCount, _ -> unlockedCount >= 4 }
        ),
        AchievementInfo(
            id = "mp_winner_5",
            title = "Battle Champion",
            titleRu = "Гладиатор Арены",
            desc = "Win 5 online battles against other players.",
            descRu = "Победите в 5 сетевых дуэлях с реальными противниками.",
            rewardCoins = 3000L,
            badgeEmoji = "🥇",
            isProgressCheck = { _, _, _, mpWins -> mpWins >= 5 }
        )
    )
}
