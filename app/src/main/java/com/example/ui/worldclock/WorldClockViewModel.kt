package com.example.ui.worldclock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.CityEntity
import com.example.data.preferences.SettingsDataStore
import com.example.data.repository.CityRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

data class WorldCityItem(
    val id: Long,
    val cityName: String,
    val timeZoneId: String,
    val gmtOffset: String,
    val timeFormatted: String,
    val isDayTime: Boolean
)

data class WorldClockUiState(
    val currentDateFormatted: String = "",
    val hour: Int = 0,
    val minute: Int = 0,
    val second: Int = 0,
    val secondStyle: String = "Sweep",
    val is24HourFormat: Boolean = true,
    val cities: List<WorldCityItem> = emptyList(),
    val isAddCityDialogOpen: Boolean = false
)

data class AvailableCity(
    val name: String,
    val timeZoneId: String
)

class WorldClockViewModel(
    private val cityRepository: CityRepository,
    private val settingsDataStore: SettingsDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(WorldClockUiState())
    val uiState: StateFlow<WorldClockUiState> = _uiState.asStateFlow()

    val availableCitiesList = listOf(
        AvailableCity("Amsterdam", "Europe/Amsterdam"),
        AvailableCity("Athens", "Europe/Athens"),
        AvailableCity("Auckland", "Pacific/Auckland"),
        AvailableCity("Bangkok", "Asia/Bangkok"),
        AvailableCity("Beijing", "Asia/Shanghai"),
        AvailableCity("Berlin", "Europe/Berlin"),
        AvailableCity("Cairo", "Africa/Cairo"),
        AvailableCity("Chicago", "America/Chicago"),
        AvailableCity("Dubai", "Asia/Dubai"),
        AvailableCity("Hanoi", "Asia/Ho_Chi_Minh"),
        AvailableCity("Hong Kong", "Asia/Hong_Kong"),
        AvailableCity("Honolulu", "Pacific/Honolulu"),
        AvailableCity("London", "Europe/London"),
        AvailableCity("Los Angeles", "America/Los_Angeles"),
        AvailableCity("Madrid", "Europe/Madrid"),
        AvailableCity("Melbourne", "Australia/Melbourne"),
        AvailableCity("Mexico City", "America/Mexico_City"),
        AvailableCity("Mumbai", "Asia/Kolkata"),
        AvailableCity("New Delhi", "Asia/Kolkata"),
        AvailableCity("New York", "America/New_York"),
        AvailableCity("Paris", "Europe/Paris"),
        AvailableCity("Rome", "Europe/Rome"),
        AvailableCity("San Francisco", "America/Los_Angeles"),
        AvailableCity("Sao Paulo", "America/Sao_Paulo"),
        AvailableCity("Seoul", "Asia/Seoul"),
        AvailableCity("Singapore", "Asia/Singapore"),
        AvailableCity("Sydney", "Australia/Sydney"),
        AvailableCity("Tokyo", "Asia/Tokyo"),
        AvailableCity("Toronto", "America/Toronto"),
        AvailableCity("Vancouver", "America/Vancouver")
    )

    init {
        // Collect DB cities and Settings
        viewModelScope.launch {
            combine(
                cityRepository.allCities,
                settingsDataStore.is24HourFormat,
                settingsDataStore.secondStyle
            ) { cities, is24h, secStyle ->
                Triple(cities, is24h, secStyle)
            }.collect { (cities, is24h, secStyle) ->
                updateState(cities, is24h, secStyle)
            }
        }

        // Live Clock Tick Flow (updates every 1000ms)
        viewModelScope.launch {
            while (true) {
                val currentCities = _uiState.value.cities
                val is24h = _uiState.value.is24HourFormat
                val secStyle = _uiState.value.secondStyle
                updateCurrentTime(is24h, secStyle)
                delay(1000)
            }
        }
    }

    private fun updateState(cities: List<CityEntity>, is24Hour: Boolean, secondStyle: String) {
        val now = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault())
        val dateString = dateFormat.format(now.time)

        val cityItems = cities.map { entity ->
            calculateCityItem(entity, is24Hour)
        }

        _uiState.update {
            it.copy(
                currentDateFormatted = dateString,
                hour = now.get(Calendar.HOUR_OF_DAY),
                minute = now.get(Calendar.MINUTE),
                second = now.get(Calendar.SECOND),
                secondStyle = secondStyle,
                is24HourFormat = is24Hour,
                cities = cityItems
            )
        }
    }

    private fun updateCurrentTime(is24Hour: Boolean, secondStyle: String) {
        val now = Calendar.getInstance()
        val dateFormat = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault())
        val dateString = dateFormat.format(now.time)

        val updatedCities = _uiState.value.cities.map { item ->
            val entity = CityEntity(id = item.id, cityName = item.cityName, timeZoneId = item.timeZoneId)
            calculateCityItem(entity, is24Hour)
        }

        _uiState.update {
            it.copy(
                currentDateFormatted = dateString,
                hour = now.get(Calendar.HOUR_OF_DAY),
                minute = now.get(Calendar.MINUTE),
                second = now.get(Calendar.SECOND),
                secondStyle = secondStyle,
                cities = updatedCities
            )
        }
    }

    private fun calculateCityItem(entity: CityEntity, is24Hour: Boolean): WorldCityItem {
        val tz = TimeZone.getTimeZone(entity.timeZoneId)
        val cal = Calendar.getInstance(tz)

        // Format GMT offset
        val offsetHours = TimeUnit.MILLISECONDS.toHours(tz.getOffset(System.currentTimeMillis()).toLong()).toInt()
        val gmtString = if (offsetHours >= 0) "GMT+$offsetHours" else "GMT$offsetHours"

        // Format Time
        val hourOfDay = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)

        val timeString = if (is24Hour) {
            String.format("%02d:%02d", hourOfDay, minute)
        } else {
            val hour12 = cal.get(Calendar.HOUR).let { if (it == 0) 12 else it }
            val amPm = if (cal.get(Calendar.AM_PM) == Calendar.AM) "AM" else "PM"
            String.format("%02d:%02d %s", hour12, minute, amPm)
        }

        // Day vs Night (6:00 to 18:00 is daytime)
        val isDay = hourOfDay in 6..18

        return WorldCityItem(
            id = entity.id,
            cityName = entity.cityName,
            timeZoneId = entity.timeZoneId,
            gmtOffset = gmtString,
            timeFormatted = timeString,
            isDayTime = isDay
        )
    }

    fun openAddCityDialog() {
        _uiState.update { it.copy(isAddCityDialogOpen = true) }
    }

    fun closeAddCityDialog() {
        _uiState.update { it.copy(isAddCityDialogOpen = false) }
    }

    fun addCity(city: AvailableCity) {
        viewModelScope.launch {
            cityRepository.insertCity(
                CityEntity(
                    cityName = city.name,
                    timeZoneId = city.timeZoneId,
                    orderIndex = _uiState.value.cities.size
                )
            )
            closeAddCityDialog()
        }
    }

    fun removeCity(cityId: Long) {
        viewModelScope.launch {
            cityRepository.deleteCityById(cityId)
        }
    }
}
