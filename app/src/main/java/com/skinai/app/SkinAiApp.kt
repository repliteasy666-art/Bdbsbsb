package com.skinai.app

import android.app.Application
import com.skinai.app.product.ProductCatalog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * App entry point.
 *
 * Builds the [AppContainer] (manual DI) and seeds the product catalog the first time
 * the DB is created.
 */
class SkinAiApp : Application() {

    lateinit var container: AppContainer
        private set

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        instance = this
        container = AppContainer(this)
        scope.launch {
            container.products.seedIfEmpty(ProductCatalog.all)
        }
    }

    companion object {
        @Volatile private var instance: SkinAiApp? = null
        fun container(): AppContainer = checkNotNull(instance) { "SkinAiApp not initialized" }.container
    }
}
