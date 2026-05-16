package com.skinai.app.domain.model

/** Primary skin type classification. */
enum class SkinType {
    OILY,
    DRY,
    DEHYDRATED,
    COMBINATION,
    SENSITIVE,
    NORMAL;

    val displayName: String get() = name.lowercase().replaceFirstChar { it.titlecase() }
}
