package com.example.presentation.quran

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.datastore.SettingsDataStore
import com.example.data.local.db.quran.AyahEntity
import com.example.data.local.db.quran.SurahEntity
import com.example.data.repository.QuranRepository
import com.example.domain.model.AppLanguage
import com.example.domain.model.AppSettings
import com.example.domain.model.ReciterOption
import com.example.service.QuranAudioManager
import com.example.service.QuranPlaybackState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SurahReaderUiState(
    val surah: SurahEntity? = null,
    val ayahs: List<AyahEntity> = emptyList(),
    val settings: AppSettings = AppSettings(),
    val bookmarkedAyahs: Set<Int> = emptySet(),
    val playback: QuranPlaybackState = QuranPlaybackState(),
    val reciters: List<ReciterOption> = emptyList(),
    val isCurrentSurahDownloaded: Boolean = false,
    val initialScrollAyah: Int = 1,
    val isLoading: Boolean = true,
)

@HiltViewModel
class SurahReaderViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val quranRepository: QuranRepository,
    private val settingsDataStore: SettingsDataStore,
    private val audioManager: QuranAudioManager,
) : ViewModel() {

    private val surahNumber: Int = savedStateHandle.get<Int>("surahNumber") ?: 1
    private val initialAyah: Int = savedStateHandle.get<Int>("initialAyah") ?: 1

    private val surahFlow = MutableStateFlow<SurahEntity?>(null)
    private val downloadRefreshTick = MutableStateFlow(0)

    init {
        viewModelScope.launch {
            surahFlow.value = quranRepository.getSurah(surahNumber)
        }
    }

    val uiState: StateFlow<SurahReaderUiState> = combine(
        surahFlow,
        quranRepository.observeAyahsBySurah(surahNumber),
        settingsDataStore.settingsFlow,
        quranRepository.observeBookmarks(),
        audioManager.state,
        downloadRefreshTick,
    ) { values ->
        val surah = values[0] as SurahEntity?
        @Suppress("UNCHECKED_CAST")
        val ayahs = values[1] as List<AyahEntity>
        val settings = values[2] as AppSettings
        @Suppress("UNCHECKED_CAST")
        val bookmarks = values[3] as List<com.example.data.local.db.user.BookmarkEntity>
        val playback = values[4] as QuranPlaybackState

        val bookmarkedSet = bookmarks
            .filter { it.surahNumber == surahNumber }
            .map { it.ayahNumber }
            .toSet()

        val downloaded = audioManager.isSurahDownloaded(settings.selectedReciterId, surahNumber)

        SurahReaderUiState(
            surah = surah,
            ayahs = ayahs,
            settings = settings,
            bookmarkedAyahs = bookmarkedSet,
            playback = playback,
            reciters = quranRepository.availableReciters,
            isCurrentSurahDownloaded = downloaded,
            initialScrollAyah = initialAyah,
            isLoading = ayahs.isEmpty(),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = SurahReaderUiState(
            reciters = quranRepository.availableReciters,
            initialScrollAyah = initialAyah,
        ),
    )

    fun saveProgress(ayahNumber: Int) {
        val surah = surahFlow.value ?: return
        viewModelScope.launch {
            quranRepository.saveReadingProgress(
                surahNumber = surah.number,
                ayahNumber = ayahNumber,
                surahNameBangla = surah.nameBangla,
                surahNameEnglish = surah.nameTranslit,
            )
        }
    }

    fun toggleBookmark(ayah: AyahEntity) {
        val surah = surahFlow.value ?: return
        val currentlyBookmarked = uiState.value.bookmarkedAyahs.contains(ayah.ayahNumber)
        val surahName = if (uiState.value.settings.language == AppLanguage.BANGLA) {
            surah.nameBangla
        } else {
            surah.nameTranslit
        }
        viewModelScope.launch {
            quranRepository.toggleBookmark(
                surahNumber = surah.number,
                ayahNumber = ayah.ayahNumber,
                surahName = surahName,
                currentlyBookmarked = currentlyBookmarked,
            )
        }
    }

    fun toggleTranslation() {
        viewModelScope.launch {
            settingsDataStore.setShowTranslation(!uiState.value.settings.showTranslation)
        }
    }

    fun toggleTafsir() {
        viewModelScope.launch {
            settingsDataStore.setShowTafsir(!uiState.value.settings.showTafsir)
        }
    }

    fun toggleNightMode() {
        viewModelScope.launch {
            settingsDataStore.setQuranNightMode(!uiState.value.settings.quranNightMode)
        }
    }

    fun setArabicFontSize(sp: Float) {
        viewModelScope.launch { settingsDataStore.setArabicFontSize(sp) }
    }

    fun setTranslationFontSize(sp: Float) {
        viewModelScope.launch { settingsDataStore.setTranslationFontSize(sp) }
    }

    fun selectReciter(reciterId: String) {
        viewModelScope.launch {
            settingsDataStore.setSelectedReciter(reciterId)
            downloadRefreshTick.value++
        }
    }

    fun playOrPauseSurah() {
        val st = uiState.value
        val surah = st.surah ?: return
        val playback = st.playback
        if (playback.activeSurahNumber == surahNumber) {
            audioManager.togglePlayPause()
        } else {
            val reciter = st.reciters.firstOrNull { it.id == st.settings.selectedReciterId }
                ?: st.reciters.first()
            val title = if (st.settings.language == AppLanguage.BANGLA) {
                surah.nameBangla
            } else {
                surah.nameTranslit
            }
            audioManager.playSurah(surahNumber, title, reciter)
        }
    }

    fun seekTo(ms: Long) = audioManager.seekTo(ms)

    fun downloadSurahAudio() {
        val st = uiState.value
        val reciter = st.reciters.firstOrNull { it.id == st.settings.selectedReciterId }
            ?: st.reciters.first()
        audioManager.downloadSurah(surahNumber, reciter) {
            downloadRefreshTick.value++
        }
    }

    fun deleteSurahAudio() {
        audioManager.deleteDownloadedSurah(uiState.value.settings.selectedReciterId, surahNumber)
        downloadRefreshTick.value++
    }
}
