package com.zoltex.dexlicious

import android.app.Application
import android.content.Context
import com.zoltex.dexlicious.data.AppDatabase
import com.zoltex.dexlicious.data.OffApi
import com.zoltex.dexlicious.data.PhotoStore
import com.zoltex.dexlicious.data.ProductRepository
import com.zoltex.dexlicious.data.SettingsStore
import com.zoltex.dexlicious.widget.DexWidgets
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

class AppContainer(context: Context) {
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    val photoStore by lazy { PhotoStore(context) }
    val settingsStore by lazy { SettingsStore(context) }
    private val database by lazy { AppDatabase.create(context) }
    val repository by lazy { ProductRepository(database.productDao(), OffApi(), photoStore, settingsStore) }
}

class DexApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.appScope.launch { container.repository.prune() }
        container.appScope.launch {
            combine(container.repository.products, container.settingsStore.settings, container.photoStore.version, ::Triple)
                .distinctUntilChanged { old, new ->
                    old.second == new.second &&
                        old.third == new.third &&
                        old.first.size == new.first.size &&
                        old.first.maxByOrNull { it.addedAt } == new.first.maxByOrNull { it.addedAt }
                }
                .collectLatest { (products, settings) -> DexWidgets.render(this@DexApplication, products, settings) }
        }
    }
}

val Context.container: AppContainer
    get() = (applicationContext as DexApplication).container
