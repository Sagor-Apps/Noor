package com.example.presentation.quran

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.datastore.SettingsDataStore
import com.example.data.local.db.quran.AyahEntity
import com.example.data.local.db.quran.JuzSummaryRow
import com.example.data.local.db.quran.SurahEntity
import com.example.data.local.db.user.MemorizedAyahEntity
import com.example.data.repository.QuranRepository
import com.example.domain.model.AppLanguage
import com.example.domain.model.AppSettings
import com.example.service.QuranAudioManager
import com.example.service.QuranPlaybackState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class MemorizerTab {
    SURAH,
    JUZ,
    AYAH,
}

enum class MemorizerFilter {
    ALL,
    IN_PROGRESS,
    COMPLETED,
}

data class SurahHifzSummary(
    val surah: SurahEntity,
    val memorizedCount: Int,
    val learningCount: Int,
    val lastOpenedMillis: Long? = null,
) {
    val progress: Float
        get() = (memorizedCount.toFloat() / surah.ayahCount.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    val isCompleted: Boolean
        get() = memorizedCount >= surah.ayahCount && surah.ayahCount > 0
}

data class JuzHifzSummary(
    val juzNumber: Int,
    val startSurah: Int,
    val startSurahNameBn: String,
    val startSurahNameEn: String,
    val totalAyahs: Int,
    val memorizedCount: Int,
    val learningCount: Int,
) {
    val progress: Float
        get() = (memorizedCount.toFloat() / totalAyahs.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    val isCompleted: Boolean
        get() = memorizedCount >= totalAyahs && totalAyahs > 0
}

data class QuranMemorizerUiState(
    val settings: AppSettings = AppSettings(),
    val selectedTab: MemorizerTab = MemorizerTab.SURAH,
    val surahSummaries: List<SurahHifzSummary> = emptyList(),
    val allSurahsByNumber: Map<Int, SurahEntity> = emptyMap(),
    val juzSummaries: List<JuzHifzSummary> = emptyList(),
    val ayahTabItems: List<AyahEntity> = emptyList(),
    val allMemorizedMap: Map<Pair<Int, Int>, MemorizedAyahEntity> = emptyMap(),
    val ayahSearchQuery: String = "",
    val filter: MemorizerFilter = MemorizerFilter.ALL,
    val totalMemorizedAyahs: Int = 0,
    val totalLearningAyahs: Int = 0,
    val totalQuranAyahs: Int = 6236,
    val completedSurahsCount: Int = 0,
    val completedJuzCount: Int = 0,
    val activeSurah: SurahEntity? = null,
    val activeJuzNumber: Int? = null,
    val activeAyahs: List<AyahEntity> = emptyList(),
    val activeAyahIndex: Int = 0,
    val activeSurahStatusMap: Map<Int, MemorizedAyahEntity> = emptyMap(),
    val activeAyahStatusMap: Map<Pair<Int, Int>, MemorizedAyahEntity> = emptyMap(),
    val hideArabicRecall: Boolean = false,
    val showTranslationInStudio: Boolean = true,
    val playback: QuranPlaybackState = QuranPlaybackState(),
)

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class QuranMemorizerViewModel @Inject constructor(
    private val quranRepository: QuranRepository,
    private val settingsDataStore: SettingsDataStore,
    private val audioManager: QuranAudioManager,
) : ViewModel() {

    private val selectedTabFlow = MutableStateFlow(MemorizerTab.SURAH)
    private val selectedSurahNum = MutableStateFlow<Int?>(null)
    private val selectedJuzNum = MutableStateFlow<Int?>(null)
    private val selectedFilter = MutableStateFlow(MemorizerFilter.ALL)
    private val ayahSearchQueryFlow = MutableStateFlow("")
    private val currentAyahIdx = MutableStateFlow(0)
    private val hideArabicFlow = MutableStateFlow(false)
    private val showTranslationFlow = MutableStateFlow(true)
    private val ayahToJuzFlow = MutableStateFlow<Map<Pair<Int, Int>, Int>>(emptyMap())

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val mappings = runCatching { quranRepository.getAyahJuzMappings() }.getOrDefault(emptyList())
            ayahToJuzFlow.value = mappings.associate { (it.surahNumber to it.ayahNumber) to it.juzNumber }
        }
    }

    private val activeAyahsFlow = combine(selectedSurahNum, selectedJuzNum) { sNum, jNum ->
        sNum to jNum
    }.flatMapLatest { (sNum, jNum) ->
        when {
            sNum != null -> quranRepository.observeAyahsBySurah(sNum)
            jNum != null -> quranRepository.observeAyahsByJuz(jNum)
            else -> flowOf(emptyList())
        }
    }

    private val ayahTabResultsFlow = ayahSearchQueryFlow
        .debounce(180L)
        .distinctUntilChanged()
        .mapLatest { q ->
            val trimmed = q.trim()
            if (trimmed.isEmpty()) {
                emptyList()
            } else {
                quranRepository.searchAyahs(trimmed)
            }
        }
        .flowOn(Dispatchers.IO)

    private val defaultSampleAyahsFlow = quranRepository.observeAyahsBySurah(1)

    private data class OverviewBundle(
        val settings: AppSettings,
        val tab: MemorizerTab,
        val surahs: List<SurahEntity>,
        val juzRows: List<JuzSummaryRow>,
        val allMemorized: List<MemorizedAyahEntity>,
        val filter: MemorizerFilter,
        val lastOpened: Map<Int, Long>,
        val ayahToJuz: Map<Pair<Int, Int>, Int>,
    )

    private data class StudioBundle(
        val selectedNum: Int?,
        val selectedJuz: Int?,
        val ayahs: List<AyahEntity>,
        val ayahIndex: Int,
        val hideArabic: Boolean,
        val showTranslation: Boolean,
        val playback: QuranPlaybackState,
    )

    private val coreOverviewFlow = combine(
        settingsDataStore.settingsFlow,
        selectedTabFlow,
        quranRepository.observeSurahs(),
        quranRepository.observeJuzSummaries(),
        quranRepository.observeAllMemorizedAyahs(),
        selectedFilter,
        settingsDataStore.memorizerLastOpenedFlow,
        ayahToJuzFlow,
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        OverviewBundle(
            settings = values[0] as AppSettings,
            tab = values[1] as MemorizerTab,
            surahs = values[2] as List<SurahEntity>,
            juzRows = values[3] as List<JuzSummaryRow>,
            allMemorized = values[4] as List<MemorizedAyahEntity>,
            filter = values[5] as MemorizerFilter,
            lastOpened = values[6] as Map<Int, Long>,
            ayahToJuz = values[7] as Map<Pair<Int, Int>, Int>,
        )
    }

    private val studioFlow = combine(
        selectedSurahNum,
        selectedJuzNum,
        activeAyahsFlow,
        currentAyahIdx,
        hideArabicFlow,
        showTranslationFlow,
        audioManager.state,
    ) { values ->
        val num = values[0] as Int?
        val juz = values[1] as Int?
        @Suppress("UNCHECKED_CAST")
        val ayahs = values[2] as List<AyahEntity>
        val idx = values[3] as Int
        val hide = values[4] as Boolean
        val showTrans = values[5] as Boolean
        val playback = values[6] as QuranPlaybackState
        StudioBundle(num, juz, ayahs, idx, hide, showTrans, playback)
    }

    val uiState: StateFlow<QuranMemorizerUiState> = combine(
        coreOverviewFlow,
        studioFlow,
        ayahSearchQueryFlow,
        ayahTabResultsFlow,
        defaultSampleAyahsFlow,
    ) { overview, studio, query, searchResults, defaultAyahs ->
        val surahsByNumber = overview.surahs.associateBy { it.number }
        val groupedBySurah = overview.allMemorized.groupBy { it.surahNumber }
        val allMemorizedMap = overview.allMemorized.associateBy { it.surahNumber to it.ayahNumber }

        val allSummaries = overview.surahs.map { surah ->
            val items = groupedBySurah[surah.number].orEmpty()
            SurahHifzSummary(
                surah = surah,
                memorizedCount = items.count { it.status == 2 },
                learningCount = items.count { it.status == 1 },
                lastOpenedMillis = overview.lastOpened[surah.number],
            )
        }
        val filteredSurahs = when (overview.filter) {
            MemorizerFilter.ALL -> allSummaries
            MemorizerFilter.IN_PROGRESS -> allSummaries.filter {
                (it.memorizedCount > 0 || it.learningCount > 0) && !it.isCompleted
            }
            MemorizerFilter.COMPLETED -> allSummaries.filter { it.isCompleted }
        }

        val groupedByJuz = overview.allMemorized.groupBy { mem ->
            overview.ayahToJuz[mem.surahNumber to mem.ayahNumber]
                ?: surahsByNumber[mem.surahNumber]?.juzStart
                ?: 1
        }
        val allJuzSummaries = overview.juzRows.map { row ->
            val memItems = groupedByJuz[row.juzNumber].orEmpty()
            val startSurahObj = surahsByNumber[row.startSurah]
            JuzHifzSummary(
                juzNumber = row.juzNumber,
                startSurah = row.startSurah,
                startSurahNameBn = startSurahObj?.nameBangla ?: "",
                startSurahNameEn = startSurahObj?.nameTranslit ?: "",
                totalAyahs = row.ayahCount,
                memorizedCount = memItems.count { it.status == 2 },
                learningCount = memItems.count { it.status == 1 },
            )
        }
        val filteredJuz = when (overview.filter) {
            MemorizerFilter.ALL -> allJuzSummaries
            MemorizerFilter.IN_PROGRESS -> allJuzSummaries.filter {
                (it.memorizedCount > 0 || it.learningCount > 0) && !it.isCompleted
            }
            MemorizerFilter.COMPLETED -> allJuzSummaries.filter { it.isCompleted }
        }

        val baseAyahItems = if (query.isNotBlank()) searchResults else defaultAyahs
        val filteredAyahItems = when (overview.filter) {
            MemorizerFilter.ALL -> baseAyahItems
            MemorizerFilter.IN_PROGRESS -> baseAyahItems.filter {
                allMemorizedMap[it.surahNumber to it.ayahNumber]?.status == 1
            }
            MemorizerFilter.COMPLETED -> baseAyahItems.filter {
                allMemorizedMap[it.surahNumber to it.ayahNumber]?.status == 2
            }
        }

        val activeSurah = studio.selectedNum?.let { surahsByNumber[it] }
        val clampedIdx = if (studio.ayahs.isEmpty()) 0 else studio.ayahIndex.coerceIn(0, studio.ayahs.lastIndex)
        val activeSurahStatus = if (activeSurah != null) {
            groupedBySurah[activeSurah.number].orEmpty().associateBy { it.ayahNumber }
        } else {
            emptyMap()
        }

        QuranMemorizerUiState(
            settings = overview.settings,
            selectedTab = overview.tab,
            surahSummaries = filteredSurahs,
            allSurahsByNumber = surahsByNumber,
            juzSummaries = filteredJuz,
            ayahTabItems = filteredAyahItems,
            allMemorizedMap = allMemorizedMap,
            ayahSearchQuery = query,
            filter = overview.filter,
            totalMemorizedAyahs = overview.allMemorized.count { it.status == 2 },
            totalLearningAyahs = overview.allMemorized.count { it.status == 1 },
            totalQuranAyahs = overview.surahs.sumOf { it.ayahCount }.takeIf { it > 0 } ?: 6236,
            completedSurahsCount = allSummaries.count { it.isCompleted },
            completedJuzCount = allJuzSummaries.count { it.isCompleted },
            activeSurah = activeSurah,
            activeJuzNumber = studio.selectedJuz,
            activeAyahs = studio.ayahs,
            activeAyahIndex = clampedIdx,
            activeSurahStatusMap = activeSurahStatus,
            activeAyahStatusMap = allMemorizedMap,
            hideArabicRecall = studio.hideArabic,
            showTranslationInStudio = studio.showTranslation,
            playback = studio.playback,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = QuranMemorizerUiState(),
    )

    fun selectTab(tab: MemorizerTab) {
        selectedTabFlow.value = tab
    }

    fun setFilter(filter: MemorizerFilter) {
        selectedFilter.value = filter
    }

    fun onAyahSearchChanged(query: String) {
        ayahSearchQueryFlow.value = query
    }

    fun openSurahStudio(surahNumber: Int, initialAyahNumber: Int? = null) {
        selectedJuzNum.value = null
        selectedSurahNum.value = surahNumber
        hideArabicFlow.value = false
        val summary = uiState.value.surahSummaries.firstOrNull { it.surah.number == surahNumber }
        val jumpIndex = if (initialAyahNumber != null) {
            (initialAyahNumber - 1).coerceAtLeast(0)
        } else {
            (summary?.memorizedCount ?: 0).coerceAtLeast(0)
        }
        currentAyahIdx.value = jumpIndex
        viewModelScope.launch {
            settingsDataStore.recordMemorizerSurahOpened(surahNumber)
        }
    }

    fun openJuzStudio(juzNumber: Int) {
        selectedSurahNum.value = null
        selectedJuzNum.value = juzNumber
        hideArabicFlow.value = false
        currentAyahIdx.value = 0
    }

    fun exitStudio() {
        selectedSurahNum.value = null
        selectedJuzNum.value = null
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
        val existing = st.activeAyahStatusMap[ayah.surahNumber to ayah.ayahNumber]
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
        val existing = st.activeAyahStatusMap[ayah.surahNumber to ayah.ayahNumber]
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

    fun toggleQuickAyahMemorized(surahNumber: Int, ayahNumber: Int) {
        val existing = uiState.value.allMemorizedMap[surahNumber to ayahNumber]
        viewModelScope.launch {
            if (existing?.status == 2) {
                quranRepository.clearAyahMemorization(surahNumber, ayahNumber)
            } else {
                quranRepository.setAyahMemorizationStatus(
                    surahNumber = surahNumber,
                    ayahNumber = ayahNumber,
                    status = 2,
                    repetitions = (existing?.repetitions ?: 0).coerceAtLeast(1),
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
        val currentAyah = st.activeAyahs.getOrNull(st.activeAyahIndex)
        val surah = st.activeSurah
            ?: currentAyah?.let { st.allSurahsByNumber[it.surahNumber] }
            ?: return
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
