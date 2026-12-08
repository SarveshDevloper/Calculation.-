package com.example.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.CalculationResult
import com.example.ui.components.CalculatorInputsCard
import com.example.ui.components.HeaderBanner
import com.example.ui.components.HistorySection
import com.example.ui.components.ModeSelectorSection
import com.example.ui.components.ResultBreakdownCard
import com.example.viewmodel.SpeedDuriViewModel
import kotlinx.coroutines.launch

@Composable
fun SpeedDuriScreen(
    viewModel: SpeedDuriViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val copiedMessage = stringResource(R.string.copied_feedback)

    val backgroundColor = MaterialTheme.colorScheme.background
    val topGlowColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
    val accentGlowColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)

    val handleCalculate = {
        focusManager.clearFocus()
        keyboardController?.hide()
        viewModel.calculate()
    }

    val handleCopy: (CalculationResult) -> Unit = { result ->
        clipboardManager.setText(AnnotatedString("${result.summaryText}\n${result.formula}"))
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(copiedMessage)
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .drawBehind {
                drawRect(color = backgroundColor)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(topGlowColor, backgroundColor.copy(alpha = 0f)),
                        center = Offset(size.width * 0.85f, size.height * 0.08f),
                        radius = size.maxDimension * 0.7f
                    )
                )
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(accentGlowColor, backgroundColor.copy(alpha = 0f)),
                        center = Offset(size.width * 0.1f, size.height * 0.75f),
                        radius = size.maxDimension * 0.65f
                    )
                )
            },
        containerColor = backgroundColor.copy(alpha = 0f),
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isExpandedLayout = maxWidth >= 720.dp

            if (isExpandedLayout) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        HeaderBanner()
                        ModeSelectorSection(
                            selectedMode = uiState.mode,
                            onSelectMode = viewModel::selectMode
                        )
                        CalculatorInputsCard(
                            mode = uiState.mode,
                            input1 = uiState.input1,
                            unit1 = uiState.unit1,
                            input2 = uiState.input2,
                            unit2 = uiState.unit2,
                            errorResId = uiState.errorResId,
                            onInput1Change = viewModel::updateInput1,
                            onUnit1Select = viewModel::selectUnit1,
                            onInput2Change = viewModel::updateInput2,
                            onUnit2Select = viewModel::selectUnit2,
                            onReset = viewModel::resetInputs,
                            onCalculate = handleCalculate
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        ResultBreakdownCard(
                            result = uiState.latestResult,
                            onCopyResult = handleCopy
                        )
                        HistorySection(
                            history = uiState.history,
                            onSelectHistoryItem = viewModel::restoreFromHistory,
                            onDeleteHistoryItem = viewModel::deleteHistoryItem,
                            onClearHistory = viewModel::clearHistory
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 560.dp)
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        HeaderBanner()
                        ModeSelectorSection(
                            selectedMode = uiState.mode,
                            onSelectMode = viewModel::selectMode
                        )
                        CalculatorInputsCard(
                            mode = uiState.mode,
                            input1 = uiState.input1,
                            unit1 = uiState.unit1,
                            input2 = uiState.input2,
                            unit2 = uiState.unit2,
                            errorResId = uiState.errorResId,
                            onInput1Change = viewModel::updateInput1,
                            onUnit1Select = viewModel::selectUnit1,
                            onInput2Change = viewModel::updateInput2,
                            onUnit2Select = viewModel::selectUnit2,
                            onReset = viewModel::resetInputs,
                            onCalculate = handleCalculate
                        )
                        ResultBreakdownCard(
                            result = uiState.latestResult,
                            onCopyResult = handleCopy
                        )
                        HistorySection(
                            history = uiState.history,
                            onSelectHistoryItem = viewModel::restoreFromHistory,
                            onDeleteHistoryItem = viewModel::deleteHistoryItem,
                            onClearHistory = viewModel::clearHistory
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }
}
