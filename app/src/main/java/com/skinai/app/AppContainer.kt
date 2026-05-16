package com.skinai.app

import android.content.Context
import com.skinai.app.ai.HeuristicSkinAnalyzer
import com.skinai.app.ai.SkinAnalyzer
import com.skinai.app.data.db.ProductRepository
import com.skinai.app.data.db.ProgressRepository
import com.skinai.app.data.db.RoutineRepository
import com.skinai.app.data.db.SkinAiDatabase
import com.skinai.app.data.db.SkinProfileRepository
import com.skinai.app.routine.RoutineBuilder

/**
 * Manual DI container. Single source of truth for app-scoped singletons.
 * Created in [SkinAiApp.onCreate].
 */
class AppContainer(context: Context) {
    private val db = SkinAiDatabase.get(context)

    val skinProfiles = SkinProfileRepository(db.profiles())
    val products = ProductRepository(db.products())
    val routines = RoutineRepository(db.routines(), db.products())
    val progress = ProgressRepository(db.progress())

    val analyzer: SkinAnalyzer = HeuristicSkinAnalyzer()
    val routineBuilder = RoutineBuilder()
}
