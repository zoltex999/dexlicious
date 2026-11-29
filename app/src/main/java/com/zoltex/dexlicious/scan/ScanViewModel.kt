package com.zoltex.dexlicious.scan

import android.app.Application
import android.graphics.Bitmap
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.zoltex.dexlicious.DexApplication
import com.zoltex.dexlicious.data.Dex
import com.zoltex.dexlicious.data.OffFound
import com.zoltex.dexlicious.data.OffResult
import com.zoltex.dexlicious.data.Product
import com.zoltex.dexlicious.data.ProductDraft
import com.zoltex.dexlicious.data.ProductRepository
import com.zoltex.dexlicious.data.ProductType
import com.zoltex.dexlicious.data.Settings
import com.zoltex.dexlicious.data.SettingsStore
import com.zoltex.dexlicious.data.Taste
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class FoundDraft(
    val barcode: String,
    val name: String,
    val brand: String,
    val type: ProductType,
    val taste: Taste,
    val dexNumber: Int,
    val photo: File?,
    val photoLoading: Boolean,
)

data class ManualDraft(
    val barcode: String? = null,
    val name: String = "",
    val brand: String = "",
    val type: ProductType = ProductType.SNACK,
    val taste: Taste = Taste.AUCUN,
    val photo: File? = null,
    val fromOff: Boolean = false,
)

sealed interface ScanSheet {
    data class Found(val draft: FoundDraft) : ScanSheet
    data class NotFound(val barcode: String) : ScanSheet
    data class NoConnection(val barcode: String) : ScanSheet
}

data class Milestone(val value: Int, val next: Int, val photos: List<String?>)

data class ScanUiState(
    val sheet: ScanSheet? = null,
    val unreadable: Boolean = false,
    val torch: Boolean = false,
    val banner: Product? = null,
    val milestone: Milestone? = null,
)

sealed interface ScanEvent {
    data class OpenProduct(val id: Long) : ScanEvent
    data object OpenManual : ScanEvent
    data object ManualSaved : ScanEvent
}

class ScanViewModel(
    private val repository: ProductRepository,
    settingsStore: SettingsStore,
    private val app: Application,
) : ViewModel() {
    private val _state = MutableStateFlow(ScanUiState())
    val state: StateFlow<ScanUiState> = _state.asStateFlow()

    private val _manual = MutableStateFlow<ManualDraft?>(null)
    val manual: StateFlow<ManualDraft?> = _manual.asStateFlow()

    private val _events = MutableSharedFlow<ScanEvent>(extraBufferCapacity = 8)
    val events: SharedFlow<ScanEvent> = _events.asSharedFlow()

    private val settings = settingsStore.settings.stateIn(viewModelScope, SharingStarted.Eagerly, Settings())

    @Volatile
    var analyzing = false
        private set

    private var active = false
    private var busy = false
    private var saving = false
    private var lastCode: String? = null
    private var cooldownUntil = 0L
    private var lastUnresolved: String? = null
    private var timerJob: Job? = null
    private var photoJob: Job? = null
    private var photoDownload: Deferred<File?>? = null
    private var manualPhotoJob: Job? = null
    private var bannerJob: Job? = null

    fun setActive(value: Boolean) {
        if (active == value) return
        active = value
        if (value) startCooldown()
        if (!value) _state.update { it.copy(torch = false) }
        updateAnalyzing()
    }

    fun toggleTorch() = _state.update { it.copy(torch = !it.torch) }

    fun onBarcode(code: String) {
        if (!analyzing) return
        val now = SystemClock.elapsedRealtime()
        if (code == lastCode && now < cooldownUntil) return
        lastCode = code
        busy = true
        _state.update { it.copy(unreadable = false) }
        updateAnalyzing()
        feedback()
        viewModelScope.launch { resolve(code) }
    }

    private suspend fun resolve(code: String) {
        finishBanner()
        val existing = repository.findByBarcode(code)
        if (existing != null) {
            busy = false
            updateAnalyzing()
            _events.emit(ScanEvent.OpenProduct(existing.id))
            return
        }
        when (val result = repository.lookup(code)) {
            is OffResult.Found -> onFound(result.product)
            OffResult.NotFound -> {
                lastUnresolved = code
                _state.update { it.copy(sheet = ScanSheet.NotFound(code)) }
            }
            OffResult.NoConnection -> {
                lastUnresolved = code
                _state.update { it.copy(sheet = ScanSheet.NoConnection(code)) }
            }
        }
        busy = false
        updateAnalyzing()
    }

    private suspend fun onFound(found: OffFound) {
        if (found.name.isBlank()) {
            lastUnresolved = found.barcode
            openManual(
                ManualDraft(
                    barcode = found.barcode,
                    brand = found.brand,
                    type = found.type,
                    taste = found.taste,
                    fromOff = true,
                ),
                found.imageUrl,
            )
            return
        }
        val draft = FoundDraft(
            barcode = found.barcode,
            name = found.name,
            brand = found.brand,
            type = found.type,
            taste = found.taste,
            dexNumber = repository.nextDex(),
            photo = null,
            photoLoading = found.imageUrl != null,
        )
        _state.update { it.copy(sheet = ScanSheet.Found(draft)) }
        val url = found.imageUrl ?: return
        val download = viewModelScope.async { repository.downloadPhoto(url) }
        photoDownload = download
        photoJob = viewModelScope.launch {
            val file = download.await()
            val sheet = _state.value.sheet
            if (sheet is ScanSheet.Found && sheet.draft.barcode == found.barcode && sheet.draft.photoLoading) {
                _state.update { it.copy(sheet = ScanSheet.Found(sheet.draft.copy(photo = file, photoLoading = false))) }
            }
        }
    }

    fun rateFound(rating: Int) {
        val sheet = _state.value.sheet as? ScanSheet.Found ?: return
        if (saving) return
        saving = true
        photoJob?.cancel()
        val draft = sheet.draft
        val download = photoDownload.takeIf { draft.photoLoading }
        photoDownload = null
        _state.update { it.copy(sheet = null) }
        viewModelScope.launch {
            val product = repository.add(
                ProductDraft(draft.barcode, draft.name, draft.brand, draft.type, draft.taste, draft.photo, fromOff = true),
                rating,
            )
            if (download != null) launch { repository.attachPhoto(product.id, download.await()) }
            saving = false
            showBanner(product)
            startCooldown()
            updateAnalyzing()
        }
    }

    fun dismissSheet() {
        val sheet = _state.value.sheet ?: return
        cancelDownload()
        if (sheet is ScanSheet.Found) viewModelScope.launch { repository.discardPending(sheet.draft.photo) }
        _state.update { it.copy(sheet = null) }
        startCooldown()
        updateAnalyzing()
    }

    fun manualFromSheet() {
        val sheet = _state.value.sheet ?: return
        val barcode = when (sheet) {
            is ScanSheet.NotFound -> sheet.barcode
            is ScanSheet.NoConnection -> sheet.barcode
            is ScanSheet.Found -> sheet.draft.barcode
        }
        _state.update { it.copy(sheet = null) }
        startCooldown()
        updateAnalyzing()
        viewModelScope.launch { openManual(ManualDraft(barcode = barcode), null) }
    }

    fun manualFromKeyboard() {
        viewModelScope.launch {
            val barcode = lastUnresolved?.takeIf { repository.findByBarcode(it) == null }
            openManual(ManualDraft(barcode = barcode), null)
        }
    }

    private suspend fun openManual(draft: ManualDraft, imageUrl: String?) {
        manualPhotoJob?.cancel()
        _manual.value?.photo?.let { repository.discardPending(it) }
        _manual.value = draft
        _events.emit(ScanEvent.OpenManual)
        if (imageUrl != null) {
            manualPhotoJob = viewModelScope.launch {
                val file = repository.downloadPhoto(imageUrl)
                val current = _manual.value
                if (current != null && current.barcode == draft.barcode && current.photo == null) {
                    _manual.value = current.copy(photo = file)
                } else {
                    repository.discardPending(file)
                }
            }
        }
    }

    fun updateManual(transform: (ManualDraft) -> ManualDraft) {
        _manual.update { it?.let(transform) }
    }

    fun saveManual(rating: Int) {
        val draft = _manual.value ?: return
        if (draft.name.isBlank() || saving) return
        saving = true
        manualPhotoJob?.cancel()
        viewModelScope.launch {
            val product = repository.add(
                ProductDraft(draft.barcode, draft.name, draft.brand, draft.type, draft.taste, draft.photo, draft.fromOff),
                rating,
            )
            if (draft.barcode == lastUnresolved) lastUnresolved = null
            _manual.value = null
            saving = false
            _events.emit(ScanEvent.ManualSaved)
            showBanner(product)
        }
    }

    fun closeManual() {
        manualPhotoJob?.cancel()
        val photo = _manual.value?.photo
        _manual.value = null
        viewModelScope.launch { repository.discardPending(photo) }
    }

    fun onPhotoForSheet(bitmap: Bitmap) {
        cancelDownload()
        viewModelScope.launch {
            val file = repository.pendingPhoto(bitmap)
            val sheet = _state.value.sheet as? ScanSheet.Found
            if (sheet == null) {
                repository.discardPending(file)
                return@launch
            }
            repository.discardPending(sheet.draft.photo)
            _state.update { it.copy(sheet = ScanSheet.Found(sheet.draft.copy(photo = file, photoLoading = false))) }
        }
    }

    fun onPhotoForManual(bitmap: Bitmap) {
        manualPhotoJob?.cancel()
        viewModelScope.launch {
            val file = repository.pendingPhoto(bitmap)
            val current = _manual.value
            if (current == null) {
                repository.discardPending(file)
                return@launch
            }
            repository.discardPending(current.photo)
            _manual.value = current.copy(photo = file)
        }
    }

    private fun showBanner(product: Product) {
        bannerJob?.cancel()
        _state.update { it.copy(banner = product) }
        bannerJob = viewModelScope.launch {
            delay(BANNER_MS)
            finishBanner()
        }
    }

    private suspend fun finishBanner() {
        val product = _state.value.banner ?: return
        bannerJob?.cancel()
        _state.update { it.copy(banner = null) }
        val all = repository.products.first()
        if (all.none { it.id == product.id }) return
        val count = all.size
        if (Dex.isMilestone(count)) {
            _state.update {
                it.copy(milestone = Milestone(count, Dex.nextMilestone(count), all.take(3).map { p -> p.photoPath }))
            }
        }
    }

    fun undoAdd() {
        val product = _state.value.banner ?: return
        bannerJob?.cancel()
        _state.update { it.copy(banner = null) }
        viewModelScope.launch { repository.undoAdd(product) }
    }

    fun dismissMilestone() = _state.update { it.copy(milestone = null) }

    fun onCollectionCleared() {
        bannerJob?.cancel()
        lastUnresolved = null
        _state.update { it.copy(banner = null, milestone = null) }
    }

    private fun cancelDownload() {
        photoJob?.cancel()
        val download = photoDownload ?: return
        photoDownload = null
        download.cancel()
        viewModelScope.launch { runCatching { repository.discardPending(download.await()) } }
    }

    private fun startCooldown() {
        cooldownUntil = SystemClock.elapsedRealtime() + COOLDOWN_MS
    }

    private fun updateAnalyzing() {
        val enabled = active && !busy && _state.value.sheet == null
        if (enabled == analyzing) return
        analyzing = enabled
        timerJob?.cancel()
        if (enabled) {
            _state.update { it.copy(unreadable = false) }
            timerJob = viewModelScope.launch {
                delay(UNREADABLE_MS)
                _state.update { it.copy(unreadable = true) }
            }
        }
    }

    private fun feedback() {
        val current = settings.value
        if (current.vibration) vibrate()
        if (current.sound) beep()
    }

    private fun vibrate() {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            app.getSystemService(VibratorManager::class.java)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            app.getSystemService(Vibrator::class.java)
        }
        vibrator?.vibrate(VibrationEffect.createOneShot(40, VibrationEffect.DEFAULT_AMPLITUDE))
    }

    private fun beep() {
        viewModelScope.launch {
            val tone = runCatching { ToneGenerator(AudioManager.STREAM_NOTIFICATION, 70) }.getOrNull() ?: return@launch
            tone.startTone(ToneGenerator.TONE_PROP_BEEP, 120)
            delay(250)
            tone.release()
        }
    }

    override fun onCleared() {
        _manual.value?.photo?.delete()
        (_state.value.sheet as? ScanSheet.Found)?.draft?.photo?.delete()
    }

    companion object {
        private const val BANNER_MS = 3_000L
        private const val COOLDOWN_MS = 3_000L
        private const val UNREADABLE_MS = 8_000L

        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as DexApplication
                ScanViewModel(app.container.repository, app.container.settingsStore, app)
            }
        }
    }
}
