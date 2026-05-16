package com.skinai.app.domain.model

/** Facial regions used by the heatmap overlay and acne mapping. */
enum class FaceRegion(val label: String) {
    FOREHEAD("Forehead"),
    LEFT_CHEEK("Left cheek"),
    RIGHT_CHEEK("Right cheek"),
    NOSE("Nose"),
    CHIN("Chin"),
    JAWLINE("Jawline"),
    UNDER_EYE("Under eye"),
    TEMPLES("Temples")
}
