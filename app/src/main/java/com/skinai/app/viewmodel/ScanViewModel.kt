package com.skinai.app.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.skinai.app.AppContainer
import com.skinai.app.ai.LightingDetector
import com.skinai.app.ai.Questionnaire
import com.skinai.app.domain.model.SkinProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Drives the scan flow:
 *  1. Continuously analyzes preview frames for lighting quality.
 *  2. On capture, runs the [SkinAnalyzer] + persists profile, routine, progress.
 */
class ScanViewModel(private val app: AppContainer) : ViewModel() {

    private val _lighting = MutableStateFlow<LightingDetector.Report?>(null)
    val lighting: StateFlow<LightingDetector.Report?> = _lighting.asStateFlow()

    private val _state = MutableStateFlow<State>(State.Idle)
    val state: StateFlow<State> = _state.asStateFlow()

    sealed class State {
        data object Idle : State()
        data object Analyzing : State()
        data class Done(val profileId: Long) : State()
        data class Error(val message: String) : State()
    }

    fun onPreviewFrame(bitmap: Bitmap) {
        _lighting.value = LightingDetector.analyze(bitmap)
    }

    fun analyze(faceBitmap: Bitmap?, questionnaire: Questionnaire? = null) {
        viewModelScope.launch {
            try {
                _state.value = State.Analyzing
                val profile = app.analyzer.analyze(
                    faceBitmap = faceBitmap,
                    questionnaire = questionnaire,
                    lighting = _lighting.value
                )
                val savedId = app.skinProfiles.save(profile)
                val saved = profile.copy(id = savedId)
                val owned = app.products.owned()
                val catalog = app.products.all()
                val routine = app.routineBuilder.build(saved, owned, catalog)
                app.routines.save(routine)
                app.progress.record(saved)
                _state.value = State.Done(savedId)
            } catch (t: Throwable) {
                _state.value = State.Error(t.message ?: "Analysis failed")
            }
        }
    }

    fun reset() { _state.value = State.Idle }

    companion object {
        fun factory(app: AppContainer) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = ScanViewModel(app) as T
        }
    }

    /** Convenience for previews. */
    @Suppress("unused")
    fun debugSetProfile(p: SkinProfile) { /* no-op preview hook */ }
}
