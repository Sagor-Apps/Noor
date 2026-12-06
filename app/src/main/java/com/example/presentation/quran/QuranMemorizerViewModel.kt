package com.example.presentation.quran

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.datastore.SettingsDataStore
import com.example.data.local.db.quran.AyahEntity
import com.example.data.local.db.quran.SurahEntity
import com.example.data.local.db.user.MemorizedAyahEntity
import com.example.data.repository.QuranRepository
import com.example.domain.model.AppLanguage
import com.example.domain.model.AppSettings
import com.example.service.QuranAudioManager
import com.example.service.QuranPlaybackState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class MemorizerFilter {
    ALL,
    IN_PROGRESS,
    COMPLETED,
}

data class SurahHifzSummary(
    val surah: SurahEntity,
    val memorizedCount: Int,
    val learningCount: Int,
) {
    val progress: Float
        get() = (memorizedCount.toFloat() / surah.ayahCount.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    val isCompleted: Boolean
        get() = memorizedCount >= surah.ayahCount && surah.ayahCount > 0
}

data class QuranMemorizerUiState(
    val settings: AppSettings = AppSettings(),
    val surahSummaries: List<SurahHifzSummary> = emptyList(),
    val filter: MemorizerFilter = MemorizerFilter.ALL,
    val totalMemorizedAyahs: Int = 0,
    val totalLearningAyahs: Int = 0,
    val totalQuranAyahs: Int = 6236,
    val completedSurahsCount: Int = 0,
    val activeSurah: SurahEntity? = null,
    val activeAyahs: List<AyahEntity> = emptyList(),
    val activeAyahIndex: Int = 0,
    val activeSurahStatusMap: Map<Int, MemorizedAyahEntity> = emptyMap(),
    val hideArabicRecall: Boolean = false,
    val showTranslationInStudio: Boolean = true,
    val playback: QuranPlaybackState = QuranPlaybackState(),
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class QuranMemorizerViewModel @Inject constructor(
    private val quranRepository: QuranRepository,
    private val settingsDataStore: SettingsDataStore,
    private val audioManager: QuranAudioManager,
) : ViewModel() {

    private val selectedSurahNum = MutableStateFlow<Int?>(null)
    private val selectedFilter = MutableStateFlow(MemorizerFilter.ALL)
    private val currentAyahIdx = MutableStateFlow(0)
    private val hideArabicFlow = MutableStateFlow(false)
    private val showTranslationFlow = MutableStateFlow(true)

    private val activeAyahsFlow = selectedSurahNum.flatMapLatest { num ->
        if (num == null) flowOf(emptyList()) else quranRepository.observeAyahsBySurah(num)
    }

    private val activeMemorizedFlow = selectedSurahNum.flatMapLatest { num ->
        if (num == null) flowOf(emptyList()) else quranRepository.observeMemorizedForSurah(num)
    }

    private data class OverviewBundle(
        val settings: AppSettings,
        val surahs: List<SurahEntity>,
        val allMemorized: List<MemorizedAyahEntity>,
        val filter: MemorizerFilter,
    )

    private data class StudioBundle(
        val selectedNum: Int?,
        val ayahs: List<AyahEntity>,
        val surahMemorized: List<MemorizedAyahEntity>,
        val ayahIndex: Int,
        val hideArabic: Boolean,
        val showTranslation: Boolean,
        val playback: QuranPlaybackState,
    )

    private val overviewFlow = combine(
        settingsDataStore.settingsFlow,
        quranRepository.observeSurahs(),
        quranRepository.observeAllMemorizedAyahs(),
        selectedFilter,
    ) { settings, surahs, allMemorized, filter ->
        OverviewBundle(settings, surahs, allMemorized, filter)
    }

    private val studioFlow = combine(
        selectedSurahNum,
        activeAyahsFlow,
        activeMemorizedFlow,
        currentAyahIdx,
        hideArabicFlow,
        showTranslationFlow,
        audioManager.state,
    ) { values ->
        val num = values[0] as Int?
        @Suppress("UNCHECKED_CAST")
        val ayahs = values[1] as List<AyahEntity>
        @Suppress("UNCHECKED_CAST")
        val surahMem = values[2] as List<MemorizedAyahEntity>
        val idx = values[3] as Int
        val hide = values[4] as Boolean
        val showTrans = values[5] as Boolean
        val playback = values[6] as QuranPlaybackState
        StudioBundle(num, ayahs, surahMem, idx, hide, showTrans, playback)
    }

    val uiState: StateFlow<QuranMemorizerUiState> = combine(
        overviewFlow,
        studioFlow,
    ) { overview, studio ->
        val grouped = overview.allMemorized.groupBy { it.surahNumber }
        val allSummaries = overview.surahs.map { surah ->
            val items = grouped[surah.number].orEmpty()
            SurahHifzSummary(
                surah = surah,
                memorizedCount = items.count { it.status == 2 },
                learningCount = items.count { it.status == 1 },
            )
        }
        val filteredSummaries = when (overview.filter) {
            MemorizerFilter.ALL -> allSummaries
            MemorizerFilter.IN_PROGRESS -> allSummaries.filter {
                (it.memorizedCount > 0 || it.learningCount > 0) && !it.isCompleted
            }
            MemorizerFilter.COMPLETED -> allSummaries.filter { it.isCompleted }
        }
        val activeSurah = studio.selectedNum?.let { num ->
            overview.surahs.firstOrNull { it.number == num }
        }
        val clampedIdx = if (studio.ayahs.isEmpty()) 0 else studio.ayahIndex.coerceIn(0, studio.ayahs.lastIndex)

        QuranMemorizerUiState(
            settings = overview.settings,
            surahSummaries = filteredSummaries,
            filter = overview.filter,
            totalMemorizedAyahs = overview.allMemorized.count { it.status == 2 },
            totalLearningAyahs = overview.allMemorized.count { it.status == 1 },
            totalQuranAyahs = overview.surahs.sumOf { it.ayahCount }.takeIf { it > 0 } ?: 6236,
            completedSurahsCount = allSummaries.count { it.isCompleted },
            activeSurah = activeSurah,
            activeAyahs = studio.ayahs,
            activeAyahIndex = clampedIdx,
            activeSurahStatusMap = studio.surahMemorized.associateBy { it.ayahNumber },
            hideArabicRecall = studio.hideArabic,
            showTranslationInStudio = studio.showTranslation,
            playback = studio.playback,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = QuranMemorizerUiState(),
    )

    fun setFilter(filter: MemorizerFilter) {
        selectedFilter.value = filter
    }

    fun openSurahStudio(surahNumber: Int) {
        selectedSurahNum.value = surahNumber
        hideArabicFlow.value = false
        val summary = uiState.value.surahSummaries.firstOrNull { it.surah.number == surahNumber }
        // Start at first unmemorized ayah if any
        val jumpIndex = (summary?.memorizedCount ?: 0).coerceAtLeast(0)
        currentAyahIdx.value = jumpIndex
    }

    fun exitStudio() {
        selectedSurahNum.value = null
        hideArabicFlow.value = false
    }

    fun selectAyahIndex(index: Int) {
        val last = uiState.value.activeAyahs.lastIndex.coerceAtLeast(0)
        currentAyahIdx.value = index.coerceIn(0, last)
    }

    fun previousAyah() {
        selectAyahIndex(currentAyahIdx.value - 1)
    }

    fun nextAyah() {
        selectAyahIndex(currentAyahIdx.value + 1)
    }

    fun toggleRecallMask() {
        hideArabicFlow.value = !hideArabicFlow.value
    }

    fun toggleTranslationInStudio() {
        showTranslationFlow.value = !showTranslationFlow.value
    }

    fun incrementRepeatCurrentAyah() {
        val st = uiState.value
        val ayah = st.activeAyahs.getOrNull(st.activeAyahIndex) ?: return
        val existing = st.activeSurahStatusMap[ayah.ayahNumber]
        val nextReps = (existing?.repetitions ?: 0) + 1
        val nextStatus = existing?.status ?: 1
        viewModelScope.launch {
            quranRepository.setAyahMemorizationStatus(
                surahNumber = ayah.surahNumber,
                ayahNumber = ayah.ayahNumber,
                status = nextStatus,
                repetitions = nextReps,
            )
        }
    }

    fun markCurrentAyahStatus(status: Int) {
        val st = uiState.value
        val ayah = st.activeAyahs.getOrNull(st.activeAyahIndex) ?: return
        val existing = st.activeSurahStatusMap[ayah.ayahNumber]
        val reps = (existing?.repetitions ?: 0).coerceAtLeast(1)
        viewModelScope.launch {
            if (existing?.status == status) {
                quranRepository.clearAyahMemorization(ayah.surahNumber, ayah.ayahNumber)
            } else {
                quranRepository.setAyahMemorizationStatus(
                    surahNumber = ayah.surahNumber,
                    ayahNumber = ayah.ayahNumber,
                    status = status,
                    repetitions = reps,
                )
            }
        }
    }

    fun resetActiveSurahProgress() {
        val surahNum = uiState.value.activeSurah?.number ?: return
        viewModelScope.launch {
            quranRepository.resetSurahMemorization(surahNum)
            currentAyahIdx.value = 0
        }
    }

    fun playOrPauseActiveSurah() {
        val st = uiState.value
        val surah = st.activeSurah ?: return
        if (st.playback.activeSurahNumber == surah.number) {
            audioManager.togglePlayPause()
        } else {
            val reciter = quranRepository.availableReciters.firstOrNull {
                it.id == st.settings.selectedReciterId
            } ?: quranRepository.availableReciters.first()
            val title = if (st.settings.language == AppLanguage.BANGLA) surah.nameBangla else surah.nameTranslit
            audioManager.playSurah(surah.number, title, reciter)
        }
    }
}
