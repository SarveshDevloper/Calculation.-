package com.example

import com.example.model.CalcUnit
import com.example.model.CalculationMode
import com.example.viewmodel.SpeedDuriViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeedDuriViewModelTest {

    @Test
    fun `speed calculation converts km and minutes accurately`() {
        val vm = SpeedDuriViewModel()
        vm.selectMode(CalculationMode.SPEED)
        vm.updateInput1("60")
        vm.selectUnit1(CalcUnit.KM)
        vm.updateInput2("60")
        vm.selectUnit2(CalcUnit.MINUTE)

        vm.calculate()

        val result = vm.uiState.value.latestResult
        assertNotNull(result)
        assertEquals("60.00 km/h", result?.primaryAnswer)
        assertEquals("16.67 m/s", result?.secondaryAnswer)
        assertEquals(1, vm.uiState.value.history.size)
    }

    @Test
    fun `distance calculation computes km and meters from speed and time`() {
        val vm = SpeedDuriViewModel()
        vm.selectMode(CalculationMode.DISTANCE)
        vm.updateInput1("72")
        vm.selectUnit1(CalcUnit.KMH)
        vm.updateInput2("2")
        vm.selectUnit2(CalcUnit.HOUR)

        vm.calculate()

        val result = vm.uiState.value.latestResult
        assertNotNull(result)
        assertEquals("144.00 km", result?.primaryAnswer)
        assertEquals("144000 meter", result?.secondaryAnswer)
    }

    @Test
    fun `time calculation formats hours minutes and seconds`() {
        val vm = SpeedDuriViewModel()
        vm.selectMode(CalculationMode.TIME)
        vm.updateInput1("90")
        vm.selectUnit1(CalcUnit.KM)
        vm.updateInput2("60")
        vm.selectUnit2(CalcUnit.KMH)

        vm.calculate()

        val result = vm.uiState.value.latestResult
        assertNotNull(result)
        assertEquals("1 ghante 30 min 0 sec", result?.primaryAnswer)
    }

    @Test
    fun `invalid or non-positive input sets validation error`() {
        val vm = SpeedDuriViewModel()
        vm.updateInput1("0")
        vm.updateInput2("10")

        vm.calculate()

        assertNotNull(vm.uiState.value.errorResId)
        assertNull(vm.uiState.value.latestResult)
        assertTrue(vm.uiState.value.history.isEmpty())
    }
}
