package com.klaudjoshkurta.qlabs.feature.calculator

import com.klaudjoshkurta.qlabs.core.security.SecurityPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CalculatorViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    private class FakeSecurityPreferences : SecurityPreferences() {
        override val agentPin = flowOf("007")
        override val duressPin = flowOf("999")
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun testNormalMathEvaluation() = runTest {
        val viewModel = CalculatorViewModel(FakeSecurityPreferences())
        viewModel.onEvent(CalculatorEvent.OnNumber("5"))
        viewModel.onEvent(CalculatorEvent.OnOperator("+"))
        viewModel.onEvent(CalculatorEvent.OnNumber("3"))
        viewModel.onEvent(CalculatorEvent.OnEquals)

        assertEquals("8", viewModel.displayValue.value)
        assertEquals(CalculatorNavigation.None, viewModel.navigation.value)
    }

    @Test
    fun testSecretPinTriggersBiometric() = runTest {
        val viewModel = CalculatorViewModel(FakeSecurityPreferences())
        viewModel.onEvent(CalculatorEvent.OnNumber("0"))
        viewModel.onEvent(CalculatorEvent.OnNumber("0"))
        viewModel.onEvent(CalculatorEvent.OnNumber("7"))
        viewModel.onEvent(CalculatorEvent.OnLongEquals)

        assertEquals(CalculatorNavigation.TriggerBiometric, viewModel.navigation.value)
        assertEquals("0", viewModel.displayValue.value)
    }

    @Test
    fun testDuressPinTriggersDuress() = runTest {
        val viewModel = CalculatorViewModel(FakeSecurityPreferences())
        viewModel.onEvent(CalculatorEvent.OnNumber("9"))
        viewModel.onEvent(CalculatorEvent.OnNumber("9"))
        viewModel.onEvent(CalculatorEvent.OnNumber("9"))
        viewModel.onEvent(CalculatorEvent.OnLongEquals)

        assertEquals(CalculatorNavigation.TriggerDuress, viewModel.navigation.value)
    }
}
