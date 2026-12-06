package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ChannelCategory
import com.example.data.model.TvChannel
import com.example.data.repository.ChannelRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface TvUiState {
    data object Loading : TvUiState
    data class Success(
        val allCategories: List<ChannelCategory>,
        val visibleCategories: List<ChannelCategory>,
        val flatChannels: List<TvChannel>,
        val selectedCategoryTitle: String? = null,
        val searchQuery: String = "",
    ) : TvUiState
    data class Error(val message: String) : TvUiState
}

class TvViewModel(
    private val repository: ChannelRepository = ChannelRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow<TvUiState>(TvUiState.Loading)
    val uiState: StateFlow<TvUiState> = _uiState.asStateFlow()

    private val _playingChannelIndex = MutableStateFlow<Int?>(null)
    val playingChannelIndex: StateFlow<Int?> = _playingChannelIndex.asStateFlow()

    private var cachedCategories: List<ChannelCategory> = emptyList()
    private var currentFlatChannels: List<TvChannel> = emptyList()
    private var selectedCategory: String? = null
    private var searchQuery: String = ""

    init {
        loadChannels()
    }

    fun loadChannels() {
        viewModelScope.launch {
            _uiState.value = TvUiState.Loading
            repository.fetchArabicChannels()
                .onSuccess { categories ->
                    cachedCategories = categories
                    currentFlatChannels = categories.flatMap { it.channels }
                    selectedCategory = null
                    searchQuery = ""
                    publishSuccessState()
                }
                .onFailure { error ->
                    _uiState.value = TvUiState.Error(
                        message = error.localizedMessage ?: "تعذر الاتصال بالخادم"
                    )
                }
        }
    }

    fun selectCategory(categoryTitle: String?) {
        selectedCategory = categoryTitle
        publishSuccessState()
    }

    fun updateSearchQuery(query: String) {
        searchQuery = query
        publishSuccessState()
    }

    fun playChannel(channel: TvChannel) {
        val list = activePlaybackList()
        val index = list.indexOfFirst { it.id == channel.id }
        _playingChannelIndex.value = if (index >= 0) index else 0
    }

    fun switchToNextChannel() {
        val list = activePlaybackList()
        if (list.isEmpty()) return
        val current = _playingChannelIndex.value ?: 0
        _playingChannelIndex.value = (current + 1) % list.size
    }

    fun switchToPreviousChannel() {
        val list = activePlaybackList()
        if (list.isEmpty()) return
        val current = _playingChannelIndex.value ?: 0
        _playingChannelIndex.value = if (current - 1 < 0) list.lastIndex else current - 1
    }

    fun closePlayer() {
        _playingChannelIndex.value = null
    }

    fun activePlaybackList(): List<TvChannel> {
        val state = _uiState.value
        return if (state is TvUiState.Success && state.flatChannels.isNotEmpty()) {
            state.flatChannels
        } else {
            currentFlatChannels
        }
    }

    private fun publishSuccessState() {
        val query = searchQuery.trim()
        val filteredCategories = cachedCategories
            .filter { category ->
                selectedCategory == null || category.title == selectedCategory
            }
            .mapNotNull { category ->
                val matchingChannels = if (query.isEmpty()) {
                    category.channels
                } else {
                    category.channels.filter {
                        it.name.contains(query, ignoreCase = true) ||
                            category.displayTitle.contains(query, ignoreCase = true)
                    }
                }
                if (matchingChannels.isEmpty()) null else category.copy(channels = matchingChannels)
            }

        val flat = filteredCategories.flatMap { it.channels }
        currentFlatChannels = cachedCategories.flatMap { it.channels }
        _uiState.value = TvUiState.Success(
            allCategories = cachedCategories,
            visibleCategories = filteredCategories,
            flatChannels = flat,
            selectedCategoryTitle = selectedCategory,
            searchQuery = searchQuery,
        )
    }
}
