package com.otopatronu.engine

import com.otopatronu.data.*
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.random.Random

internal class CareerPersistenceDelegate(
    private val storage: GameStorage,
    private val progressStorage: ProgressStorage?,
    private val settingsStorage: SettingsStorage?,
    private val scope: CoroutineScope,
    private val mainDispatcher: CoroutineDispatcher,
    private val mutationLock: AtomicBoolean,
    private val rng: Random,
    private val getUi: () -> GameUiState,
    private val setUi: (GameUiState) -> Unit,
    private val updateUi: ((GameUiState) -> GameUiState) -> Unit,
    private val emitFeedback: (Boolean, SoundEvent) -> Unit,
    private val showError: (String) -> Unit
) {
    fun loadInitialData() {
        scope.launch {
            val loaded = runCatching { storage.loadState() }.getOrNull()
            val snaps = runCatching { storage.listSnapshotDays() }.getOrDefault(emptyList())
            val sales = runCatching { storage.loadSalesHistory() }.getOrDefault(emptyList())
            val dbProgress = runCatching { storage.loadProgress() }.getOrNull()
            val legacyProgress = runCatching { progressStorage?.loadProgress() }.getOrNull()
            val resolvedProgress = when {
                dbProgress != null && !dbProgress.isEmpty() -> dbProgress
                legacyProgress != null && !legacyProgress.isEmpty() -> {
                    try {
                        storage.saveProgress(legacyProgress)
                    } catch (_: Exception) {
                        // Best-effort migration from legacy prefs
                    }
                    legacyProgress
                }
                else -> dbProgress ?: StoredProgress()
            }
            val loadedSettings = runCatching { settingsStorage?.load() }.getOrNull() ?: AppSettings()
            val normalized = loaded?.let { s ->
                s.copy(listings = s.listings.map { if (it.title.isBlank()) ListingFactory.enrich(it) else it })
            }
            updateUi {
                it.copy(
                    isLoading = false,
                    realm = AppRealm.MainMenu(MainMenuRoute.MAIN_MENU),
                    save = normalized ?: GameSaveState(initialized = false),
                    settings = loadedSettings,
                    selectedWorkshopCarId = normalized?.inventory?.firstOrNull()?.uid,
                    snapshotDays = snaps,
                    salesHistory = sales,
                    ownedEquipment = resolvedProgress.ownedEquipment.toSet(),
                    unlockedSkills = resolvedProgress.unlockedSkills.toSet(),
                    favorites = resolvedProgress.favorites.toSet()
                )
            }
        }
    }

    fun startNewCareer(playerName: String, galleryName: String) {
        if (!mutationLock.compareAndSet(false, true)) return
        val prev = getUi()
        val initial = GameDayProcessor.createInitialState(playerName, galleryName, rng)
        val optimistic = NavigationReducer.enterGame(
            prev.copy(
                save = initial,
                salesHistory = emptyList(),
                ownedEquipment = emptySet(),
                unlockedSkills = emptySet(),
                favorites = emptySet(),
                selectedWorkshopCarId = null,
                inspectionSheetListingId = null,
                callingListingId = null,
                sellingCarId = null,
                activeNegotiation = null,
                activeAuction = null,
                dailyRecap = null,
                liveNotification = null,
                statusBanner = "Kariyer başladı. İlk fırsatlar SarıSite'de."
            ),
            GameTab.DUKKAN
        )
        setUi(optimistic)
        scope.launch {
            try {
                storage.resetAll()
                progressStorage?.clearAll()
                storage.saveStateTransaction(initial, saveDaySnapshot = true, progress = StoredProgress())
                val snaps = runCatching { storage.listSnapshotDays() }.getOrDefault(listOf(initial.day))
                updateUi { it.copy(snapshotDays = snaps) }
                emitFeedback(true, SoundEvent.DEAL_SUCCESS)
            } catch (_: Exception) {
                setUi(prev.copy(statusBanner = "Yeni kariyer kaydedilemedi, önceki durum korundu."))
                emitFeedback(false, SoundEvent.ERROR)
            } finally {
                mutationLock.set(false)
            }
        }
    }

    fun exportBackupJson(): String = getUi().let {
        BackupCodec.encode(it.save, it.salesHistory, it.ownedEquipment, it.unlockedSkills, it.favorites)
    }

    fun importBackupJson(raw: String, onDone: (() -> Unit)? = null) {
        val backup = BackupCodec.decode(raw) ?: return showError("Geçersiz veya bozuk yedek dosyası.")
        if (!mutationLock.compareAndSet(false, true)) return
        val prev = getUi()
        val progress = StoredProgress(backup.ownedEquipment, backup.unlockedSkills, backup.favorites)
        scope.launch {
            try {
                storage.saveStateTransaction(backup.save, saveDaySnapshot = true, progress = progress)
                storage.replaceSalesHistory(backup.salesHistory)
                progressStorage?.saveProgress(progress)
                val snaps = runCatching { storage.listSnapshotDays() }.getOrDefault(emptyList())
                updateUi {
                    it.copy(
                        save = backup.save,
                        salesHistory = backup.salesHistory,
                        snapshotDays = snaps,
                        ownedEquipment = backup.ownedEquipment.toSet(),
                        unlockedSkills = backup.unlockedSkills.toSet(),
                        favorites = backup.favorites.toSet(),
                        statusBanner = "Kariyer yedeği geri yüklendi (Gün ${backup.save.day})."
                    )
                }
                if (onDone != null) withContext(mainDispatcher) { onDone() }
            } catch (_: Exception) {
                setUi(prev.copy(statusBanner = "Yedek geri yüklenemedi."))
            } finally {
                mutationLock.set(false)
            }
        }
    }

    fun restoreSnapshot(day: Int) {
        if (!mutationLock.compareAndSet(false, true)) return
        val prev = getUi()
        scope.launch {
            try {
                val restored = storage.restoreSnapshot(day)
                if (restored == null) {
                    showError("Gün $day yedeği bulunamadı veya bozuk.")
                    return@launch
                }
                restored.progress?.let { progressStorage?.saveProgress(it) }
                val snaps = runCatching { storage.listSnapshotDays() }.getOrDefault(emptyList())
                updateUi {
                    it.copy(
                        save = restored.save,
                        salesHistory = restored.salesHistory,
                        snapshotDays = snaps,
                        ownedEquipment = restored.progress?.ownedEquipment?.toSet() ?: it.ownedEquipment,
                        unlockedSkills = restored.progress?.unlockedSkills?.toSet() ?: it.unlockedSkills,
                        favorites = restored.progress?.favorites?.toSet() ?: it.favorites,
                        statusBanner = "Gün $day yedeğine dönüldü."
                    )
                }
            } catch (_: Exception) {
                setUi(prev.copy(statusBanner = "Gün $day yedeğine dönülürken hata oluştu."))
            } finally {
                mutationLock.set(false)
            }
        }
    }

    fun resetCareer() {
        if (!mutationLock.compareAndSet(false, true)) return
        val prev = getUi()
        scope.launch {
            try {
                storage.resetAll()
                progressStorage?.clearAll()
                setUi(
                    GameUiState(
                        isLoading = false,
                        realm = AppRealm.MainMenu(MainMenuRoute.MAIN_MENU),
                        save = GameSaveState(initialized = false),
                        settings = prev.settings,
                        statusBanner = "Kayıt sıfırlandı."
                    )
                )
            } catch (_: Exception) {
                setUi(prev.copy(statusBanner = "Kayıt sıfırlanırken hata oluştu."))
            } finally {
                mutationLock.set(false)
            }
        }
    }
}
