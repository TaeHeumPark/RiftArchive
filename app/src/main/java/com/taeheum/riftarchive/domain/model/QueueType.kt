package com.taeheum.riftarchive.domain.model

enum class QueueType(val label: String) {
    RANKED_SOLO("솔로 랭크"),
    RANKED_FLEX("자유 랭크"),
    NORMAL("일반"),
    ARAM("칼바람 나락"),
    ARENA("아레나"),
    OTHER("기타"),
}

fun queueTypeOf(queueId: Int): QueueType = when (queueId) {
    420 -> QueueType.RANKED_SOLO
    440 -> QueueType.RANKED_FLEX
    400, 430, 490 -> QueueType.NORMAL
    450 -> QueueType.ARAM
    1700, 1710 -> QueueType.ARENA
    else -> QueueType.OTHER
}
