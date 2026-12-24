package com.example.game

import kotlin.random.Random

object CampingDeck {
    const val INITIAL_HAND_SIZE = 4
    const val MAX_HAND_SIZE = 4
    const val IMMUNE_PROTECTION_COUNT = 2
    const val DESTROY_ATTACK_COUNT = 2

    fun createShuffledDeck(random: Random = Random.Default): List<CampingCard> {
        var nextId = 1
        val cards = mutableListOf<CampingCard>()
        val counts = listOf(
            // 12 Essential Gear (3 each)
            CardKind.CARPA to 3,
            CardKind.MOCHILA to 3,
            CardKind.BOCADILLOS to 3,
            CardKind.FOGATA to 3,
            // 16 Harmful Attack cards (4 each — enough to pair 2 attacks!)
            CardKind.LLUVIA to 4,
            CardKind.ROTURA to 4,
            CardKind.ANIMAL_SALVAJE to 4,
            CardKind.VIENTO to 4,
            // 18 Protection cards (4 each specific + 2 wild Repeler)
            CardKind.LONA to 4,
            CardKind.COSTURA to 4,
            CardKind.MAS_MADERA to 4,
            CardKind.SELLADO to 4,
            CardKind.REPELER to 2,
            // 2 Mapache (Pequeño ladrón) cards — steals/removes any complete rival gear!
            CardKind.MAPACHE to 2,
        )
        for ((kind, count) in counts) {
            repeat(count) {
                cards.add(CampingCard(id = nextId++, kind = kind))
            }
        }
        return cards.shuffled(random)
    }
}
