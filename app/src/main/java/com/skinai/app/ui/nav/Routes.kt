package com.skinai.app.ui.nav

object Routes {
    const val HOME = "home"
    const val SCAN = "scan"
    const val QUESTIONNAIRE = "questionnaire"
    const val RESULTS = "results?profileId={profileId}"
    fun results(profileId: Long?) = "results?profileId=${profileId ?: -1}"
    const val ROUTINE = "routine"
    const val PRODUCTS = "products"
    const val PROGRESS = "progress"
}
