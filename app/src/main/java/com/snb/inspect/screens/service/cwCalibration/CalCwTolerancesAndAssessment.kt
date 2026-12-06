package com.snb.inspect.screens.service.cwCalibration

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.snb.inspect.calibrationViewModels.CalibrationCheckweigherViewModel
import com.snb.inspect.formModules.CalibrationHeader
import com.snb.inspect.formModules.inputs.SimpleDropdown
import com.snb.inspect.ui.theme.AppCard
import com.snb.inspect.ui.theme.ScrollableWithScrollbar
import com.snb.inspect.ui.theme.SnbDarkGrey
import com.snb.inspect.util.OimlInspectionType
import com.snb.inspect.util.ToleranceMode

@Composable
fun CalCwTolerancesAndAssessment(viewModel: CalibrationCheckweigherViewModel) {
    val currentMode = viewModel.toleranceMode.value

    val isNextStepEnabled = when (currentMode) {
        ToleranceMode.MANUAL_SPEC -> {
            val meanVal = viewModel.manualMeanErrorValue.value
            val stdVal = viewModel.manualStdDevValue.value
            val zoiVal = viewModel.manualZoiValue.value

            val isMeanValid = meanVal == "N/A" || meanVal.toDoubleOrNull() != null
            val isStdValid = stdVal == "N/A" || stdVal.toDoubleOrNull() != null
            val isZoiValid = zoiVal == "N/A" || zoiVal.toDoubleOrNull() != null

            val isAllNa = meanVal == "N/A" && stdVal == "N/A" && zoiVal == "N/A"

            isMeanValid && isStdValid && isZoiValid && !isAllNa
        }
        ToleranceMode.DIVISION_BASED -> {
            val staticMult = viewModel.staticDivisionMultiplier.value.toDoubleOrNull()
            val dynamicMult = viewModel.dynamicDivisionMultiplier.value.toDoubleOrNull()
            staticMult != null && staticMult > 0.0 && dynamicMult != null && dynamicMult > 0.0
        }
        else -> true
    }

    LaunchedEffect(isNextStepEnabled) {
        viewModel.setCurrentScreenNextEnabled(isNextStepEnabled)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        CalibrationHeader(label = "Acceptance Tolerances Selection", isValid = isNextStepEnabled)

        ScrollableWithScrollbar(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Spacer(Modifier.height(4.dp))

                // Single Card: Tolerance Mode Selection & Configuration
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Tolerance Mode",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            var showHelpDialog by remember { mutableStateOf(false) }
                            IconButton(
                                onClick = { showHelpDialog = true },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                                    contentDescription = "Help for Tolerance Mode",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            if (showHelpDialog) {
                                AlertDialog(
                                    onDismissRequest = { showHelpDialog = false },
                                    title = { Text(currentMode.label) },
                                    text = { Text(currentMode.description) },
                                    confirmButton = {
                                        TextButton(onClick = { showHelpDialog = false }) { Text("OK") }
                                    }
                                )
                            }
                        }

                        val modeOptions = ToleranceMode.values().map { it.label }
                        val selectedModeLabel = currentMode.label

                        SimpleDropdown(
                            options = modeOptions,
                            selectedOption = selectedModeLabel,
                            onSelectionChange = { selected ->
                                val mode = ToleranceMode.values().find { it.label == selected } ?: ToleranceMode.PACKAGED_GOODS_TNE
                                viewModel.setToleranceMode(mode)
                            },
                            isDisabled = false,
                            label = "Select Tolerance Mode"
                        )

                        // 1. MANUAL_SPEC Inputs
                        if (currentMode == ToleranceMode.MANUAL_SPEC) {
                            val unitOptions = listOf("Grams (g)", "% of Target Weight", "% of TNE")
                            fun mapUnitToLabel(raw: String): String = when (raw) {
                                "PERCENT_TARGET", "PERCENT" -> "% of Target Weight"
                                "PERCENT_TNE" -> "% of TNE"
                                else -> "Grams (g)"
                            }
                            fun mapLabelToUnit(label: String): String = when (label) {
                                "% of Target Weight" -> "PERCENT_TARGET"
                                "% of TNE" -> "PERCENT_TNE"
                                else -> "GRAMS"
                            }

                            Surface(
                                color = Color(0xFFE8F5E9),
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "ℹ️ Manual Spec Mode",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1B5E20)
                                    )
                                    Text(
                                        text = "Custom customer or site quality specifications entered below will be enforced during dynamic weighing checks.",
                                        color = Color(0xFF2E7D32),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                // Row 1: Max Mean Error
                                val isMeanNa = viewModel.manualMeanErrorValue.value == "N/A"
                                val isMeanErr = !isMeanNa && viewModel.manualMeanErrorValue.value.toDoubleOrNull() == null
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = viewModel.manualMeanErrorValue.value,
                                        onValueChange = viewModel::setManualMeanErrorValue,
                                        label = { Text("Max Mean Error") },
                                        placeholder = { Text(if (isMeanNa) "N/A" else "e.g. 1.0") },
                                        enabled = !isMeanNa,
                                        isError = isMeanErr,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        modifier = Modifier.weight(1.2f),
                                        singleLine = true
                                    )
                                    Box(modifier = Modifier.weight(1.1f)) {
                                        SimpleDropdown(
                                            options = unitOptions,
                                            selectedOption = mapUnitToLabel(viewModel.manualMeanErrorUnit.value),
                                            onSelectionChange = { selected ->
                                                viewModel.setManualMeanErrorUnit(mapLabelToUnit(selected))
                                            },
                                            isDisabled = isMeanNa,
                                            label = "Unit"
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        //Text("N/A", style = MaterialTheme.typography.labelSmall)
                                        Switch(
                                            checked = isMeanNa,
                                            onCheckedChange = { checked ->
                                                if (checked) viewModel.setManualMeanErrorValue("N/A")
                                                else viewModel.setManualMeanErrorValue("")
                                            },
                                            modifier = Modifier.scale(0.7f),
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = Color.White,
                                                checkedTrackColor = SnbDarkGrey,
                                                uncheckedThumbColor = Color.White,
                                                uncheckedTrackColor = Color.LightGray
                                            )
                                        )
                                    }
                                }

                                // Row 2: Max Std Dev (1σ)
                                val isStdNa = viewModel.manualStdDevValue.value == "N/A"
                                val isStdErr = !isStdNa && viewModel.manualStdDevValue.value.toDoubleOrNull() == null
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = viewModel.manualStdDevValue.value,
                                        onValueChange = viewModel::setManualStdDevValue,
                                        label = { Text("Max Std Dev (1σ)") },
                                        placeholder = { Text(if (isStdNa) "N/A" else "e.g. 0.5") },
                                        enabled = !isStdNa,
                                        isError = isStdErr,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        modifier = Modifier.weight(1.2f),
                                        singleLine = true
                                    )
                                    Box(modifier = Modifier.weight(1.1f)) {
                                        SimpleDropdown(
                                            options = unitOptions,
                                            selectedOption = mapUnitToLabel(viewModel.manualStdDevUnit.value),
                                            onSelectionChange = { selected ->
                                                viewModel.setManualStdDevUnit(mapLabelToUnit(selected))
                                            },
                                            isDisabled = isStdNa,
                                            label = "Unit"
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        //Text("N/A", style = MaterialTheme.typography.labelSmall)
                                        Switch(
                                            checked = isStdNa,
                                            onCheckedChange = { checked ->
                                                if (checked) viewModel.setManualStdDevValue("N/A")
                                                else viewModel.setManualStdDevValue("")
                                            },
                                            modifier = Modifier.scale(0.7f),
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = Color.White,
                                                checkedTrackColor = SnbDarkGrey,
                                                uncheckedThumbColor = Color.White,
                                                uncheckedTrackColor = Color.LightGray
                                            )
                                        )
                                    }
                                }

                                // Row 3: Max ZOI (6σ)
                                val isZoiNa = viewModel.manualZoiValue.value == "N/A"
                                val isZoiErr = !isZoiNa && viewModel.manualZoiValue.value.toDoubleOrNull() == null
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = viewModel.manualZoiValue.value,
                                        onValueChange = viewModel::setManualZoiValue,
                                        label = { Text("Max ZOI (6σ)") },
                                        placeholder = { Text(if (isZoiNa) "N/A" else "Optional / Advisory") },
                                        enabled = !isZoiNa,
                                        isError = isZoiErr,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        modifier = Modifier.weight(1.2f),
                                        singleLine = true
                                    )
                                    Box(modifier = Modifier.weight(1.1f)) {
                                        SimpleDropdown(
                                            options = unitOptions,
                                            selectedOption = mapUnitToLabel(viewModel.manualZoiUnit.value),
                                            onSelectionChange = { selected ->
                                                viewModel.setManualZoiUnit(mapLabelToUnit(selected))
                                            },
                                            isDisabled = isZoiNa,
                                            label = "Unit"
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        //Text("N/A", style = MaterialTheme.typography.labelSmall)
                                        Switch(
                                            checked = isZoiNa,
                                            onCheckedChange = { checked ->
                                                if (checked) viewModel.setManualZoiValue("N/A")
                                                else viewModel.setManualZoiValue("")
                                            },
                                            modifier = Modifier.scale(0.7f),
                                            colors = SwitchDefaults.colors(
                                                checkedThumbColor = Color.White,
                                                checkedTrackColor = SnbDarkGrey,
                                                uncheckedThumbColor = Color.White,
                                                uncheckedTrackColor = Color.LightGray
                                            )
                                        )
                                    }
                                }

                                val isAllNa = isMeanNa && isStdNa && isZoiNa
                                if (isAllNa) {
                                    Surface(
                                        color = Color(0xFFFFF3E0),
                                        shape = MaterialTheme.shapes.medium,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = "⚠️ All Limits Marked N/A",
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFE65100)
                                            )
                                            Text(
                                                text = "At least one manual tolerance limit must be specified. If no limits are enforced on this checkweigher, please select 'None (Advisory Only)' mode above.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFFE65100)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 2. DIVISION_BASED Inputs
                        if (currentMode == ToleranceMode.DIVISION_BASED) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = viewModel.staticDivisionMultiplier.value,
                                    onValueChange = viewModel::setStaticDivisionMultiplier,
                                    label = { Text("Static Multiplier (e.g. 1d)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = viewModel.dynamicDivisionMultiplier.value,
                                    onValueChange = viewModel::setDynamicDivisionMultiplier,
                                    label = { Text("Dynamic Multiplier (e.g. 2d)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier.weight(1f),
                                    singleLine = true
                                )
                            }
                        }

                        // 3. PACKAGED_GOODS_TNE Information Card
                        if (currentMode == ToleranceMode.PACKAGED_GOODS_TNE) {
                            val evalLimits by viewModel.evaluatedToleranceLimits.collectAsState()
                            val qnVal = viewModel.nominalPackageWeightQn.value.toDoubleOrNull()
                                ?: viewModel.nominalQuantityAsFound.value.toDoubleOrNull()

                            Surface(
                                color = Color(0xFFE8F5E9),
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "ℹ️ Packaged Goods TNE Mode",
                                        color = Color(0xFF2E7D32),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )

                                    if (qnVal != null && qnVal > 0.0 && evalLimits.tne != null) {
                                        Text(
                                            text = "The tolerance limits below are derived from UK Weights and Measures (Packaged Goods) Regulations 2006 and WELMEC 6.4-2015",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF1B5E20)
                                        )

                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier.padding(start = 4.dp)
                                        ) {
                                            Text(
                                                text = "• Mean Error Adjustment Threshold: ±1 Display Division",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFF1B5E20)
                                            )
                                            Text(
                                                text = "• Mean Error Limit: 1/10th (10%) of TNE",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFF1B5E20)
                                            )

                                            Text(
                                                text = "• Max Standard Deviation Limit: 1/15th (6.67%) of TNE",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFF1B5E20)
                                            )
                                            Text(
                                                text = "• Max Zone of Indecision Limit (6σ): 2/5th (40%) of TNE",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFF1B5E20)
                                            )
                                        }
                                    } else {
                                        Text(
                                            text = "Tolerances will be evaluated based on the Target Weight (Qn) entered on the Test Product Details screen:",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color(0xFF1B5E20)
                                        )
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier.padding(start = 4.dp)
                                        ) {
                                            Text(
                                                text = "• Service Acceptance Mean Error: ±10% of TNE",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFF1B5E20)
                                            )
                                            Text(
                                                text = "• Mean Error Adjustment Threshold: ±1 Display Division (1d)",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFF1B5E20)
                                            )
                                            Text(
                                                text = "• Max Standard Deviation (1σ): TNE / 15 (6.67% of TNE)",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFF1B5E20)
                                            )
                                            Text(
                                                text = "• Max Zone of Indecision (6σ): 2/5th TNE (40% of TNE)",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color(0xFF1B5E20)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 4. OIML_R51_BENCHMARK Inputs
                        if (currentMode == ToleranceMode.OIML_R51_BENCHMARK) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(modifier = Modifier.weight(1f)) {
                                        SimpleDropdown(
                                            options = listOf("XI", "XII", "XIII", "XIIII"),
                                            selectedOption = viewModel.accuracyClass.value,
                                            onSelectionChange = viewModel::setAccuracyClass,
                                            isDisabled = false,
                                            label = "Accuracy Class"
                                        )
                                    }
                                    Box(modifier = Modifier.weight(1f)) {
                                        SimpleDropdown(
                                            options = listOf("0.5", "1.0", "2.0"),
                                            selectedOption = viewModel.designationFactorX.value,
                                            onSelectionChange = viewModel::setDesignationFactorX,
                                            isDisabled = false,
                                            label = "Designation (x)"
                                        )
                                    }
                                }
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    SimpleDropdown(
                                        options = OimlInspectionType.values().map { it.label },
                                        selectedOption = viewModel.inspectionType.value.label,
                                        onSelectionChange = { selected ->
                                            val type = OimlInspectionType.values().find { it.label == selected } ?: OimlInspectionType.INITIAL_VERIFICATION
                                            viewModel.setInspectionType(type)
                                        },
                                        isDisabled = false,
                                        label = "Inspection Type"
                                    )
                                }
                            }
                        }

                        // 0. NONE Advisory Banner
                        if (currentMode == ToleranceMode.NONE) {
                            Surface(
                                color = Color(0xFFE8F5E9),
                                shape = MaterialTheme.shapes.medium,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "ℹ️ Advisory Mode",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF1B5E20)
                                    )
                                    Text(
                                        text = "No tolerance limits will be enforced. All static and dynamic weighing errors will be recorded for advisory purposes without generating failures.",
                                        color = Color(0xFF2E7D32),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(60.dp))
            }
        }
    }
}
