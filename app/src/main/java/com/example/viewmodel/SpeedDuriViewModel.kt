package com.example.viewmodel

import com.example.R
import com.example.model.CalcUnit
import com.example.model.CalculationMode
import com.example.model.CalculationResult
import com.example.model.SpeedDuriUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.Locale
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.roundToLong

class SpeedDuriViewModel : androidx.lifecycle.ViewModel() {

    private val idGenerator = AtomicLong(1L)
    private val _uiState = MutableStateFlow(SpeedDuriUiState())
    val uiState: StateFlow<SpeedDuriUiState> = _uiState.asStateFlow()

    fun selectMode(mode: CalculationMode) {
        _uiState.update { current ->
            if (current.mode == mode) {
                current
            } else {
                current.copy(
                    mode = mode,
                    input1 = "",
                    unit1 = mode.defaultUnit1,
                    input2 = "",
                    unit2 = mode.defaultUnit2,
                    errorResId = null,
                    latestResult = null
                )
            }
        }
    }

    fun updateInput1(raw: String) {
        val sanitized = sanitizeDecimalInput(raw)
        _uiState.update { it.copy(input1 = sanitized, errorResId = null) }
    }

    fun updateInput2(raw: String) {
        val sanitized = sanitizeDecimalInput(raw)
        _uiState.update { it.copy(input2 = sanitized, errorResId = null) }
    }

    fun selectUnit1(unit: CalcUnit) {
        _uiState.update { it.copy(unit1 = unit, errorResId = null) }
    }

    fun selectUnit2(unit: CalcUnit) {
        _uiState.update { it.copy(unit2 = unit, errorResId = null) }
    }

    fun resetInputs() {
        _uiState.update {
            it.copy(
                input1 = "",
                input2 = "",
                errorResId = null,
                latestResult = null
            )
        }
    }

    fun calculate() {
        val state = _uiState.value
        val v1 = state.input1.toDoubleOrNull()
        val v2 = state.input2.toDoubleOrNull()

        if (v1 == null || v2 == null || !v1.isFinite() || !v2.isFinite() || v1 <= 0.0 || v2 <= 0.0) {
            _uiState.update { it.copy(errorResId = R.string.error_invalid_inputs) }
            return
        }

        val result = computeResult(
            id = idGenerator.getAndIncrement(),
            mode = state.mode,
            v1 = v1,
            raw1 = formatCompact(v1),
            u1 = state.unit1,
            v2 = v2,
            raw2 = formatCompact(v2),
            u2 = state.unit2
        )

        _uiState.update { current ->
            current.copy(
                errorResId = null,
                latestResult = result,
                history = listOf(result) + current.history
            )
        }
    }

    fun restoreFromHistory(item: CalculationResult) {
        _uiState.update { current ->
            current.copy(
                mode = item.mode,
                input1 = item.rawInput1,
                unit1 = item.unit1,
                input2 = item.rawInput2,
                unit2 = item.unit2,
                errorResId = null,
                latestResult = item
            )
        }
    }

    fun deleteHistoryItem(id: Long) {
        _uiState.update { current ->
            current.copy(history = current.history.filterNot { it.id == id })
        }
    }

    fun clearHistory() {
        _uiState.update { it.copy(history = emptyList()) }
    }

    private fun sanitizeDecimalInput(raw: String): String {
        val normalized = raw.replace(',', '.')
        val builder = StringBuilder()
        var hasDecimal = false
        for (ch in normalized) {
            if (ch.isDigit()) {
                builder.append(ch)
            } else if (ch == '.' && !hasDecimal) {
                if (builder.isEmpty()) {
                    builder.append('0')
                }
                builder.append('.')
                hasDecimal = true
            }
        }
        return builder.toString()
    }

    companion object {
        fun computeResult(
            id: Long,
            mode: CalculationMode,
            v1: Double,
            raw1: String,
            u1: CalcUnit,
            v2: Double,
            raw2: String,
            u2: CalcUnit
        ): CalculationResult {
            return when (mode) {
                CalculationMode.SPEED -> {
                    val meters = if (u1 == CalcUnit.KM) v1 * 1000.0 else v1
                    val seconds = toSeconds(v2, u2)
                    val mps = meters / seconds
                    val kmph = mps * 3.6
                    val kmphStr = String.format(Locale.US, "%.2f km/h", kmph)
                    val mpsStr = String.format(Locale.US, "%.2f m/s", mps)
                    CalculationResult(
                        id = id,
                        mode = mode,
                        rawInput1 = raw1,
                        unit1 = u1,
                        rawInput2 = raw2,
                        unit2 = u2,
                        primaryAnswer = kmphStr,
                        secondaryAnswer = mpsStr,
                        summaryText = "$kmphStr  |  $mpsStr",
                        formula = mode.formulaText,
                        steps = listOf(
                            "Duri = ${formatCompact(meters)} meter",
                            "Samay = ${formatCompact(seconds)} second",
                            "Calculation: ${formatCompact(meters)} ÷ ${formatCompact(seconds)} = $mpsStr"
                        )
                    )
                }

                CalculationMode.DISTANCE -> {
                    val mps = if (u1 == CalcUnit.KMH) v1 / 3.6 else v1
                    val seconds = toSeconds(v2, u2)
                    val totalMeters = mps * seconds
                    val totalKm = totalMeters / 1000.0
                    val kmStr = String.format(Locale.US, "%.2f km", totalKm)
                    val meterStr = String.format(Locale.US, "%.0f meter", totalMeters)
                    val mpsRounded = String.format(Locale.US, "%.2f", mps)
                    CalculationResult(
                        id = id,
                        mode = mode,
                        rawInput1 = raw1,
                        unit1 = u1,
                        rawInput2 = raw2,
                        unit2 = u2,
                        primaryAnswer = kmStr,
                        secondaryAnswer = meterStr,
                        summaryText = "$kmStr  |  $meterStr",
                        formula = mode.formulaText,
                        steps = listOf(
                            "Speed = $mpsRounded m/s",
                            "Samay = ${formatCompact(seconds)} second",
                            "Calculation: $mpsRounded × ${formatCompact(seconds)} = $meterStr"
                        )
                    )
                }

                CalculationMode.TIME -> {
                    val meters = if (u1 == CalcUnit.KM) v1 * 1000.0 else v1
                    val mps = if (u2 == CalcUnit.KMH) v2 / 3.6 else v2
                    val totalSeconds = meters / mps
                    val roundedTotal = totalSeconds.roundToLong()
                    val hrs = roundedTotal / 3600L
                    val mins = (roundedTotal % 3600L) / 60L
                    val secs = roundedTotal % 60L
                    val formattedTime = "$hrs ghante $mins min $secs sec"
                    val totalSecStr = String.format(Locale.US, "%.1f second", totalSeconds)
                    val mpsRounded = String.format(Locale.US, "%.2f", mps)
                    CalculationResult(
                        id = id,
                        mode = mode,
                        rawInput1 = raw1,
                        unit1 = u1,
                        rawInput2 = raw2,
                        unit2 = u2,
                        primaryAnswer = formattedTime,
                        secondaryAnswer = "Kul Samay: $totalSecStr",
                        summaryText = formattedTime,
                        formula = mode.formulaText,
                        steps = listOf(
                            "Duri = ${formatCompact(meters)} meter",
                            "Speed = $mpsRounded m/s",
                            "Kul Samay = $totalSecStr"
                        )
                    )
                }
            }
        }

        private fun toSeconds(value: Double, unit: CalcUnit): Double {
            return when (unit) {
                CalcUnit.HOUR -> value * 3600.0
                CalcUnit.MINUTE -> value * 60.0
                else -> value
            }
        }

        private fun formatCompact(value: Double): String {
            return if (value % 1.0 == 0.0 && value <= Long.MAX_VALUE.toDouble()) {
                value.toLong().toString()
            } else {
                String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
            }
        }
    }
}
