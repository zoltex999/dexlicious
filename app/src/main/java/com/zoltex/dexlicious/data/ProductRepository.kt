package com.zoltex.dexlicious.data

import android.graphics.Bitmap
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.File

data class ProductDraft(
    val barcode: String?,
    val name: String,
    val brand: String,
    val type: ProductType,
    val taste: Taste,
    val photo: File?,
    val fromOff: Boolean,
)

class ProductRepository(
    private val dao: ProductDao,
    private val api: OffApi,
    private val photos: PhotoStore,
    private val settings: SettingsStore,
) {
    private val lookupLock = Mutex()
    private val inFlight = mutableMapOf<String, CompletableDeferred<OffResult>>()
    private val writeLock = Mutex()

    val products: Flow<List<Product>> = dao.observeAll()

    fun product(id: Long): Flow<Product?> = dao.observe(id)

    suspend fun findByBarcode(barcode: String): Product? = dao.findByBarcode(barcode)

    suspend fun nextDex(): Int = settings.nextDex.first()

    suspend fun lookup(barcode: String): OffResult {
        var owner = false
        val deferred = lookupLock.withLock {
            inFlight[barcode] ?: CompletableDeferred<OffResult>().also {
                inFlight[barcode] = it
                owner = true
            }
        }
        if (!owner) return deferred.await()
        return try {
            api.lookup(barcode).also { deferred.complete(it) }
        } catch (e: Throwable) {
            deferred.completeExceptionally(e)
            throw e
        } finally {
            lookupLock.withLock { inFlight.remove(barcode) }
        }
    }

    suspend fun downloadPhoto(url: String): File? {
        val bytes = api.downloadImage(url) ?: return null
        return photos.pendingFromBytes(bytes)
    }

    suspend fun pendingPhoto(bitmap: Bitmap): File? = photos.pendingFromBitmap(bitmap)

    suspend fun discardPending(file: File?) = photos.discard(file)

    suspend fun add(draft: ProductDraft, rating: Int): Product = writeLock.withLock {
        val barcode = draft.barcode?.takeIf { dao.findByBarcode(it) == null }
        val number = settings.allocateDex()
        val base = Product(
            dexNumber = number,
            barcode = barcode,
            name = draft.name.trim(),
            brand = draft.brand.trim(),
            photoPath = null,
            rating = rating.coerceIn(1, 5),
            type = draft.type,
            taste = draft.taste,
            addedAt = System.currentTimeMillis(),
            fromOff = draft.fromOff,
        )
        val id = dao.insert(base)
        val path = draft.photo?.let { photos.commit(it, id) }
        val saved = base.copy(id = id, photoPath = path)
        if (path != null) dao.update(saved)
        saved
    }

    suspend fun attachPhoto(id: Long, pending: File?) {
        if (pending == null) return
        writeLock.withLock {
            val current = dao.get(id)
            if (current == null) {
                photos.discard(pending)
                return
            }
            val path = photos.commit(pending, id) ?: return
            dao.update(current.copy(photoPath = path))
        }
    }

    suspend fun undoAdd(product: Product) = writeLock.withLock {
        dao.delete(product.id)
        photos.delete(product.id)
        settings.releaseDex(product.dexNumber)
    }

    suspend fun remove(product: Product) = writeLock.withLock { dao.delete(product.id) }

    suspend fun restore(product: Product) = writeLock.withLock {
        if (dao.get(product.id) == null) dao.insert(product)
    }

    suspend fun purgePhoto(product: Product) {
        if (dao.get(product.id) == null) photos.delete(product.id)
    }

    suspend fun update(product: Product) = dao.update(product)

    suspend fun replacePhoto(id: Long, bitmap: Bitmap) {
        val pending = photos.pendingFromBitmap(bitmap) ?: return
        val path = photos.commit(pending, id) ?: return
        val current = dao.get(id) ?: return
        dao.update(current.copy(photoPath = path))
    }

    suspend fun clearAll() = writeLock.withLock {
        dao.clear()
        photos.clearAll()
        settings.resetDex()
    }

    suspend fun prune() {
        photos.prune(dao.allIds().toSet())
    }
}
