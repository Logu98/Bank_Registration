package com.example.bankregistration

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted.Companion.WhileSubscribed
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar

/**
 * ViewModel responsible for handling the registration logic and input validation.
 */
class RegistrationViewModel : ViewModel() {

    private val _panNumber = MutableStateFlow("")
    val panNumber: StateFlow<String> = _panNumber

    private val _day = MutableStateFlow("")
    private val _month = MutableStateFlow("")
    private val _year = MutableStateFlow("")

    // Tracking if the user has interacted with the fields to show errors appropriately
    private val _panTouched = MutableStateFlow(false)
    private val _dateTouched = MutableStateFlow(false)

    /**
     * The overall form validity, used for the Next button.
     */
    val isFormValid = combine(_panNumber, _day, _month, _year) { pan, d, m, y ->
        isValidPan(pan) && isValidDate(d, m, y)
    }.stateIn(viewModelScope, WhileSubscribed(5000), false)

    /**
     * PAN Error state. We only care if it's invalid.
     */
    val hasPanError = combine(_panNumber, _panTouched) { pan, touched ->
        when {
            pan.isEmpty() -> false
            isValidPan(pan) -> false
            touched || pan.length == 10 -> true
            else -> false
        }
    }.stateIn(viewModelScope, WhileSubscribed(5000), false)

    /**
     * Individual error states for each date field.
     * A box turns red only if it contains the specific value causing the error.
     */
    val isDayError = combine(_day, _month, _year, _dateTouched) { d, m, y, touched ->
        val dVal = d.toIntOrNull() ?: return@combine false
        if (dVal < 1 || dVal > 31) return@combine true

        val isComplete = d.isNotEmpty() && m.isNotEmpty() && y.length == 4
        if (!isComplete && !touched) return@combine false

        val mVal = m.toIntOrNull() ?: return@combine false
        val yVal = y.toIntOrNull() ?: return@combine false

        // Combination error: check if day is valid for the given month/year
        if (mVal in 1..12 && yVal in 1900..Calendar.getInstance().get(Calendar.YEAR)) {
            val calendar = Calendar.getInstance()
            calendar.set(Calendar.YEAR, yVal)
            calendar.set(Calendar.MONTH, mVal - 1)
            calendar.set(Calendar.DAY_OF_MONTH, 1)
            if (dVal > calendar.getActualMaximum(Calendar.DAY_OF_MONTH)) return@combine true

            // Future day check
            val now = Calendar.getInstance()
            if (yVal == now.get(Calendar.YEAR) && mVal == (now.get(Calendar.MONTH) + 1)) {
                if (dVal > now.get(Calendar.DAY_OF_MONTH)) return@combine true
            }
        }
        false
    }.stateIn(viewModelScope, WhileSubscribed(5000), false)

    val isMonthError = combine(_day, _month, _year, _dateTouched) { d, m, y, touched ->
        val mVal = m.toIntOrNull() ?: return@combine false
        if (mVal < 1 || mVal > 12) return@combine true

        val isComplete = d.isNotEmpty() && m.isNotEmpty() && y.length == 4
        if (!isComplete && !touched) return@combine false

        val yVal = y.toIntOrNull() ?: return@combine false
        if (yVal in 1900..Calendar.getInstance().get(Calendar.YEAR)) {
            val now = Calendar.getInstance()
            if (yVal == now.get(Calendar.YEAR)) {
                if (mVal > (now.get(Calendar.MONTH) + 1)) return@combine true
            }
        }
        false
    }.stateIn(viewModelScope, WhileSubscribed(5000), false)

    val isYearError = combine(_year, _dateTouched) { y, touched ->
        val yVal = y.toIntOrNull() ?: return@combine false
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        if (y.length < 4) {
            return@combine touched && yVal > currentYear
        }
        yVal < 1900 || yVal > currentYear
    }.stateIn(viewModelScope, WhileSubscribed(5000), false)

    // UI event handlers
    
    fun onPanChanged(pan: String) {
        _panNumber.value = pan.uppercase()
    }

    fun onPanTouched() {
        _panTouched.value = true
    }

    fun onDayChanged(day: String) {
        _day.value = day
    }

    fun onMonthChanged(month: String) {
        _month.value = month
    }

    fun onYearChanged(year: String) {
        _year.value = year
    }

    fun onDateTouched() {
        _dateTouched.value = true
    }

    private fun isValidPan(pan: String): Boolean {
        return Regex("[A-Z0-9]{10}").matches(pan)
    }

    private fun isValidDate(day: String, month: String, year: String): Boolean {
        if (day.isEmpty() || month.isEmpty() || year.length != 4) return false
        val d = day.toIntOrNull() ?: return false
        val m = month.toIntOrNull() ?: return false
        val y = year.toIntOrNull() ?: return false
        if (d !in 1..31 || m !in 1..12) return false
        val now = Calendar.getInstance()
        if (y < 1900 || y > now.get(Calendar.YEAR)) return false
        if (y == now.get(Calendar.YEAR)) {
            val currentMonth = now.get(Calendar.MONTH) + 1
            if (m > currentMonth) return false
            if (m == currentMonth && d > now.get(Calendar.DAY_OF_MONTH)) return false
        }
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.YEAR, y)
        calendar.set(Calendar.MONTH, m - 1)
        return d <= calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    }
}
