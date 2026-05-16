package com.skinai.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.skinai.app.AppContainer
import com.skinai.app.domain.model.Routine
import com.skinai.app.domain.model.SkinProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ResultsViewModel(private val app: AppContainer) : ViewModel() {

    private val _profile = MutableStateFlow<SkinProfile?>(null)
    val profile: StateFlow<SkinProfile?> = _profile.asStateFlow()

    private val _routine = MutableStateFlow<Routine?>(null)
    val routine: StateFlow<Routine?> = _routine.asStateFlow()

    fun load(profileId: Long?) {
        viewModelScope.launch {
            val p = if (profileId == null) app.skinProfiles.latest()
            else app.skinProfiles.byId(profileId)
            _profile.value = p
            _routine.value = p?.let { app.routines.latestForProfile(it.id) }
        }
    }

    companion object {
        fun factory(app: AppContainer) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = ResultsViewModel(app) as T
        }
    }
}
