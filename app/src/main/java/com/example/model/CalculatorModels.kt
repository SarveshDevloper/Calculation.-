package com.example.model

import androidx.annotation.StringRes
import com.example.R

enum class CalculationMode(
    @StringRes val shortTitleRes: Int,
    @StringRes val subtitleRes: Int,
    val formulaText: String,
    val input1LabelRes: Int,
    val input2LabelRes: Int,
    val input1Units: List<CalcUnit>,
    val input2Units: List<CalcUnit>,
    val defaultUnit1: CalcUnit,
    val defaultUnit2: CalcUnit
) {
    SPEED(
        shortTitleRes = R.string.mode_speed,
        subtitleRes = R.string.mode_speed_sub,
        formulaText = "Speed = Duri ÷ Samay",
        input1LabelRes = R.string.label_distance,
        input2LabelRes = R.string.label_time,
        input1Units = listOf(CalcUnit.KM, CalcUnit.METER),
        input2Units = listOf(CalcUnit.MINUTE, CalcUnit.HOUR, CalcUnit.SECOND),
        defaultUnit1 = CalcUnit.KM,
        defaultUnit2 = CalcUnit.MINUTE
    ),
    DISTANCE(
        shortTitleRes = R.string.mode_distance,
        subtitleRes = R.string.mode_distance_sub,
        formulaText = "Duri = Speed × Samay",
        input1LabelRes = R.string.label_speed,
        input2LabelRes = R.string.label_time,
        input1Units = listOf(CalcUnit.KMH, CalcUnit.MS),
        input2Units = listOf(CalcUnit.MINUTE, CalcUnit.HOUR, CalcUnit.SECOND),
        defaultUnit1 = CalcUnit.KMH,
        defaultUnit2 = CalcUnit.MINUTE
    ),
    TIME(
        shortTitleRes = R.string.mode_time,
        subtitleRes = R.string.mode_time_sub,
        formulaText = "Samay = Duri ÷ Speed",
        input1LabelRes = R.string.label_distance,
        input2LabelRes = R.string.label_speed,
        input1Units = listOf(CalcUnit.KM, CalcUnit.METER),
        input2Units = listOf(CalcUnit.KMH, CalcUnit.MS),
        defaultUnit1 = CalcUnit.KM,
        defaultUnit2 = CalcUnit.KMH
    )
}

enum class CalcUnit(
    @StringRes val labelRes: Int,
    val shortSymbol: String
) {
    KM(R.string.unit_km, "km"),
    METER(R.string.unit_m, "m"),
    MINUTE(R.string.unit_min, "min"),
    HOUR(R.string.unit_hr, "hr"),
    SECOND(R.string.unit_sec, "sec"),
    KMH(R.string.unit_kmh, "km/h"),
    MS(R.string.unit_ms, "m/s")
}

data class CalculationResult(
    val id: Long,
    val mode: CalculationMode,
    val rawInput1: String,
    val unit1: CalcUnit,
    val rawInput2: String,
    val unit2: CalcUnit,
    val primaryAnswer: String,
    val secondaryAnswer: String,
    val summaryText: String,
    val formula: String,
    val steps: List<String>
)

data class SpeedDuriUiState(
    val mode: CalculationMode = CalculationMode.SPEED,
    val input1: String = "",
    val unit1: CalcUnit = CalculationMode.SPEED.defaultUnit1,
    val input2: String = "",
    val unit2: CalcUnit = CalculationMode.SPEED.defaultUnit2,
    val errorResId: Int? = null,
    val latestResult: CalculationResult? = null,
    val history: List<CalculationResult> = emptyList()
)
