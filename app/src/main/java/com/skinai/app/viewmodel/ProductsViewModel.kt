package com.skinai.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.skinai.app.AppContainer
import com.skinai.app.domain.model.Product
import com.skinai.app.product.ProductIntelligence
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProductsViewModel(private val app: AppContainer) : ViewModel() {

    val all: StateFlow<List<Product>> = app.products.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _tagged = MutableStateFlow<List<ProductIntelligence.Tagged>>(emptyList())
    val tagged: StateFlow<List<ProductIntelligence.Tagged>> = _tagged.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                app.products.observeAll(),
                flow { emit(app.skinProfiles.latest()) }
            ) { products, profile ->
                if (profile == null) emptyList()
                else ProductIntelligence.tagOwned(profile, products.filter { it.owned })
            }.collect { _tagged.value = it }
        }
    }

    fun toggleOwned(product: Product) = viewModelScope.launch {
        app.products.setOwned(product.id, !product.owned)
    }

    companion object {
        fun factory(app: AppContainer) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = ProductsViewModel(app) as T
        }
    }
}
