package com.example.panalsuite.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.panalsuite.PanalSuiteApp
import com.example.panalsuite.repository.HolidayRepository
import com.example.panalsuite.model.Holiday
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

data class HolidaysUiState(
    val isLoading: Boolean = true,
    val holidays: List<Holiday> = emptyList(),
    val hasError: Boolean = false
)

class HolidaysViewModel(private val holidayRepository: HolidayRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HolidaysUiState())
    val uiState: StateFlow<HolidaysUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        _uiState.value = HolidaysUiState(isLoading = true)
        viewModelScope.launch {
            _uiState.value = try {
                HolidaysUiState(isLoading = false, holidays = holidayRepository.upcomingHolidays())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                HolidaysUiState(isLoading = false, hasError = true)
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as PanalSuiteApp
                HolidaysViewModel(app.container.holidayRepository)
            }
        }
    }
}
