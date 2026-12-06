package com.example.presentation.quran

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.datastore.SettingsDataStore
import com.example.data.local.db.quran.AyahEntity
import com.example.data.local.db.quran.JuzSummaryRow
import com.example.data.local.db.quran.SurahEntity
import com.example.data.local.db.user.BookmarkEntity
import com.example.data.local.db.user.ReadingProgressEntity
import com.example.data.repository.QuranRepository
import com.example.domain.model.AppSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class QuranHomeUiState(
    val settings: AppSettings = AppSettings(),
    val surahs: List<SurahEntity> = emptyList(),
    val juzList: List<JuzSummaryRow> = emptyList(),
    val bookmarks: List<BookmarkEntity> = emptyList(),
    val readingProgress: ReadingProgressEntity? = null,
    val searchQuery: String = "",
    val searchResults: List<AyahEntity> = emptyList(),
    val isSearching: Boolean = false,
)

@OptIn(FlowPreview::class)
@HiltViewModel
class QuranViewModel @Inject constructor(
    private val quranRepository: QuranRepository,
    settingsDataStore: SettingsDataStore,
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")

    @Suppress("OPT_IN_USAGE")
    private val searchResultsFlow = searchQuery
        .debounce(250L)
        .flatMapLatest { q ->
            flow {
                val trimmed = q.trim()
                if (trimmed.length < 2) {
                    emit(emptyList())
                } else {
                    emit(quranRepository.searchAyahs(trimmed))
                }
            }
        }

    val uiState: StateFlow<QuranHomeUiState> = combine(
        settingsDataStore.settingsFlow,
        quranRepository.observeSurahs(),
        quranRepository.observeJuzSummaries(),
        quranRepository.observeBookmarks(),
        quranRepository.observeReadingProgress(),
        searchQuery,
        searchResultsFlow,
    ) { values ->
        val settings = values[0] as AppSettings
        @Suppress("UNCHECKED_CAST")
        val surahs = values[1] as List<SurahEntity>
        @Suppress("UNCHECKED_CAST")
        val juzList = values[2] as List<JuzSummaryRow>
        @Suppress("UNCHECKED_CAST")
        val bookmarks = values[3] as List<BookmarkEntity>
        val progress = values[4] as ReadingProgressEntity?
        val query = values[5] as String
        @Suppress("UNCHECKED_CAST")
        val results = values[6] as List<AyahEntity>

        QuranHomeUiState(
            settings = settings,
            surahs = surahs,
            juzList = juzList,
            bookmarks = bookmarks,
            readingProgress = progress,
            searchQuery = query,
            searchResults = results,
            isSearching = query.trim().length >= 2,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = QuranHomeUiState(),
    )

    fun onSearchQueryChanged(query: String) {
        searchQuery.value = query
    }
}
