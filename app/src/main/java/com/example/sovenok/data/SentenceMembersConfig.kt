package com.example.sovenok.data

enum class SentenceTaskType(val title: String) {
    SUBJECT_PREDICATE("Подлежащее и сказуемое"),
    ALL_MEMBERS("Все члены предложения"),
    FIND_BASE("Найди основу по схеме")
}

data class SentenceMembersConfig(
    val taskType: SentenceTaskType = SentenceTaskType.SUBJECT_PREDICATE,
    val tasksCount: Int = 4,
    val variantsCount: Int = 1,
    val sheetLabel: String = "",
    val showAnswers: Boolean = true,
    val randomSeed: Long = System.currentTimeMillis()
)
