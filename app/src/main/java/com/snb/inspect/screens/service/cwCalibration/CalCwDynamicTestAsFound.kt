package com.snb.inspect.screens.service.cwCalibration

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import com.snb.inspect.calibrationViewModels.CalibrationCheckweigherViewModel
import com.snb.inspect.formModules.CalibrationHeader
import com.snb.inspect.formModules.LabeledNetGrossSegmentedSwitchWithHelp
import com.snb.inspect.formModules.LabeledTextFieldWithHelp
import com.snb.inspect.ui.theme.AppCard
import com.snb.inspect.ui.theme.ScrollableWithScrollbar
import com.snb.inspect.util.DynamicRepeatabilityResult

@Composable
fun CalCwDynamicTestAsFound(viewModel: CalibrationCheckweigherViewModel) {
    val passes = viewModel.dynamicPassesAsFound.value
    val targetPasses = viewModel.requiredPassesCount.value

    val isOimlCompliance = viewModel.oimlComplianceModeEnabled.value
    val evalLimits by viewModel.evaluatedToleranceLimits.collectAsState()
    val dynamicEval by viewModel.evaluatedDynamicRepeatabilityResult.collectAsState()

    val minRequiredRuns = dynamicEval?.minRequiredRuns ?: if (isOimlCompliance) 30 else 10
    val validCount = passes.take(targetPasses).count { it.isNotBlank() }

    val hasRefWeight = viewModel.dynamicRefWeight.value.isNotBlank() ||
            viewModel.nominalQuantityAsFound.value.isNotBlank() ||
            viewModel.grossWeight.value.isNotBlank() ||
            viewModel.nominalPackageWeightQn.value.isNotBlank()

    val isNextStepEnabled = (hasRefWeight &&
            validCount >= targetPasses &&
            (!isOimlCompliance || validCount >= minRequiredRuns))

    LaunchedEffect(isNextStepEnabled) {
        viewModel.setCurrentScreenNextEnabled(isNextStepEnabled)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        CalibrationHeader(label = "Dynamic Repeatability (In-Motion Test)", isValid = isNextStepEnabled)

        // Sticky Test Pack Details Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 2.dp,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Test Pack Details",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1.2f)) {
                                Text(
                                    text = "Description",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = viewModel.productDescription.value.ifBlank { "—" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Column(modifier = Modifier.weight(0.9f)) {
                                Text(
                                    text = "Target Weight",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = if (viewModel.nominalPackageWeightQn.value.isNotBlank()) "${viewModel.nominalPackageWeightQn.value} g" else "—",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Column(modifier = Modifier.weight(0.9f)) {
                                Text(
                                    text = "TNE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                val qnVal = viewModel.nominalPackageWeightQn.value.toDoubleOrNull()
                                    ?: viewModel.nominalQuantityAsFound.value.toDoubleOrNull()
                                val tneVal = if (qnVal != null && qnVal > 0.0) com.snb.inspect.util.CheckweigherCalculator.calculateTne(qnVal) else evalLimits.tne
                                Text(
                                    text = if (tneVal != null && tneVal > 0.0) "%.2f g".format(tneVal) else "—",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Column(modifier = Modifier.weight(0.9f)) {
                                Text(
                                    text = "Gross Weight",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = if (viewModel.grossWeight.value.isNotBlank()) "${viewModel.grossWeight.value} g" else "—",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        ScrollableWithScrollbar(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Spacer(Modifier.height(4.dp))

                // OIML Compliance Banner if active
                if (isOimlCompliance) {
                    Surface(
                        color = Color(0xFFE3F2FD),
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                "🛡️ OIML R 51 Compliance Mode Active",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1565C0),
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                "Enforced Minimum Runs for current test load: $minRequiredRuns runs",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF1565C0)
                            )
                        }
                    }
                }

                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Dynamic Test Configuration",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Required Test Passes",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "$targetPasses passes",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            val currentSliderVal = targetPasses.coerceIn(10, 60).toFloat()
                            Slider(
                                value = currentSliderVal,
                                onValueChange = { raw ->
                                    val rounded = ((raw / 5f).roundToInt() * 5).coerceIn(10, 60)
                                    if (rounded != targetPasses) {
                                        viewModel.setRequiredPassesCountInt(rounded)
                                    }
                                },
                                valueRange = 10f..60f,
                                steps = 9,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Min: 10",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "Max: 60",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            "Checkweigher Setup",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        LabeledTextFieldWithHelp(
                            label = "Tare setting (g)",
                            value = viewModel.tareWeight.value,
                            onValueChange = viewModel::setTareWeight,
                            helpText = "Enter the value of the Tare setting within the checkweigher.",
                            keyboardType = KeyboardType.Decimal
                        )

                        LabeledTextFieldWithHelp(
                            label = "Belt Speed (m/min)",
                            value = viewModel.beltSpeed.value,
                            onValueChange = viewModel::setBeltSpeed,
                            helpText = "Use a calibrated tachometer to measure the belt speed, and enter the result here, in metres per minute",
                            keyboardType = KeyboardType.Decimal
                        )

                        LabeledNetGrossSegmentedSwitchWithHelp(
                            label = "Readout Mode",
                            isNet = viewModel.isTarePreSubtracted.value ?: true,
                            onValueChange = viewModel::setIsTarePreSubtracted,
                            helpText = "Select 'Net' if tare is pre-subtracted on the checkweigher's readout display (Net Weight), or 'Gross' if tare is not pre-subtracted (Gross Weight)."
                        )
                    }
                }

                // Dynamic Runs Inputs Grid
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Dynamic Readings (g)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                color = if (validCount >= minRequiredRuns) Color(0xFFE8F5E9) else Color(0xFFFFF3E0),
                                shape = MaterialTheme.shapes.small
                            ) {
                                Text(
                                    text = "$validCount / $targetPasses (Min $minRequiredRuns)",
                                    color = if (validCount >= minRequiredRuns) Color(0xFF2E7D32) else Color(0xFFE65100),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }

                        val rowCount = (targetPasses + 2) / 3
                        for (row in 0 until rowCount) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                for (col in 0 until 3) {
                                    val index = row * 3 + col
                                    if (index < targetPasses) {
                                        OutlinedTextField(
                                            value = passes.getOrElse(index) { "" },
                                            onValueChange = { viewModel.setDynamicPassAsFound(index, it) },
                                            label = { Text("Pass ${index + 1}") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }

                // Dynamic Statistics Summary
                if (dynamicEval != null) {
                    DynamicStatisticsCard(dynamicEval!!)
                }

                Spacer(Modifier.height(60.dp))
            }
        }
    }
}

@Composable
private fun DynamicStatisticsCard(res: DynamicRepeatabilityResult) {
    val isAdvisory = res.allowedMaxMeanError == Double.MAX_VALUE && res.allowedMaxStdDev == Double.MAX_VALUE && res.allowedMaxZoi == Double.MAX_VALUE

    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Dynamic Accuracy Calculations",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                if (isAdvisory) {
                    Surface(
                        color = Color(0xFFE3F2FD),
                        shape = MaterialTheme.shapes.extraSmall
                    ) {
                        Text(
                            text = "ADVISORY",
                            color = Color(0xFF1565C0),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    Surface(
                        color = if (res.isOverallPass) Color(0xFF2E7D32) else Color(0xFFC62828),
                        shape = MaterialTheme.shapes.extraSmall
                    ) {
                        Text(
                            text = if (res.isOverallPass) "PASS" else "FAIL",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Row 1: Primary Acceptance Criteria (Mean Error & Std Dev)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ValueBox(
                    title = "Mean Error",
                    value = "%.2fg".format(res.dynamicMeanError),
                    subtitle = when {
                        isAdvisory || res.allowedMaxMeanError == Double.MAX_VALUE -> ""
                        res.isMeanErrorAdjustmentAdvised -> "PASS (Adjustment Advised: >1d)"
                        else -> "Limit: ±%.2fg".format(res.allowedMaxMeanError)
                    },
                    isPass = if (isAdvisory || res.allowedMaxMeanError == Double.MAX_VALUE) null else res.isMeanErrorPass,
                    isAdjustmentAdvised = !isAdvisory && res.allowedMaxMeanError != Double.MAX_VALUE && res.isMeanErrorAdjustmentAdvised,
                    helpText = "The systematic calibration error or offset between the average dynamic reading and the true reference weight of the test pack.\n\nCalculation: Mean - Reference Weight\n\nThresholds:\n• Within 1d: Optimal alignment\n• Within 10% TNE: Service Acceptance Pass (Adjustment Advised if >1d)\n• Exceeding 10% TNE: Fail",
                    modifier = Modifier.weight(1f)
                )
                ValueBox(
                    title = "Std Dev (1σ)",
                    value = "%.2fg".format(res.sampleStdDev),
                    subtitle = if (isAdvisory || res.allowedMaxStdDev == Double.MAX_VALUE) "" else "Limit: %.2fg".format(res.allowedMaxStdDev),
                    isPass = if (isAdvisory || res.allowedMaxStdDev == Double.MAX_VALUE) null else res.isStdDevPass,
                    helpText = "Sample Standard Deviation (1σ) measures the random scatter or repeatability variation of test pack weighings in motion.\n\nCalculation: s = √[ Σ(x - Mean)² ÷ (n - 1) ]\n\nResult: A lower value indicates high consistency and tight repeatability across runs.",
                    modifier = Modifier.weight(1f)
                )
            }

            // Row 2: ZOI Acceptance Limit & Total Dynamic Error Envelope
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ValueBox(
                    title = "Zone of Indecision",
                    value = "%.2fg".format(res.sixSigmaZoi),
                    subtitle = if (isAdvisory || res.allowedMaxZoi == Double.MAX_VALUE) ""
                               else if (res.maxZoiLabel.isNotBlank()) "Limit: ${res.maxZoiLabel}"
                               else "Limit: %.2fg".format(res.allowedMaxZoi),
                    isPass = if (isAdvisory || res.allowedMaxZoi == Double.MAX_VALUE) null else res.isZoiPass,
                    helpText = "The Zone of Indecision represents the total 6-Sigma uncertainty span (6s) of the checkweigher.\n\nCalculation: 6 × Standard Deviation (1σ)\n\nWELMEC 6.4 Annex 5 Limit: Shall not exceed 2/5th TNE (40% TNE), unless compensated for by set-point enhancement.",
                    modifier = Modifier.weight(1f)
                )
                ValueBox(
                    title = "Dynamic Accuracy Band",
                    value = "%.2fg".format(res.dynamicAccuracyBand),
                    subtitle = "",
                    helpText = "Combines systematic calibration bias (|E_mean|) with random dynamic variation (3σ) to determine the estimated dynamic error envelope.\n\nCalculation: |Mean Error| + (3 × Standard Deviation)\n\nResult: Represents the estimated error window for 99.73% of individual packages weighed in production.",
                    modifier = Modifier.weight(1f)
                )
            }

            // Row 3: Informational Process Statistics
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ValueBox(
                    title = "Mean",
                    value = "%.2fg".format(res.dynamicMean),
                    subtitle = "",
                    helpText = "The mathematical average of all entered test pass readings.\n\nCalculation: Sum of Pass Readings ÷ Total Number of Passes\n\nResult: Represents the central value around which dynamic weighings are distributed.",
                    modifier = Modifier.weight(1f)
                )
                ValueBox(
                    title = "3-Sigma (3σ)",
                    value = "%.2fg".format(res.threeSigma),
                    subtitle = "",
                    helpText = "Three times the sample standard deviation, representing the estimated spread around the mean.\n\nCalculation: 3 × Standard Deviation (1σ)\n\nResult: For a normally distributed process, approximately 99.73% of readings fall within ±3s of the mean.",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ValueBox(
    title: String,
    value: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    isPass: Boolean? = null,
    isAdjustmentAdvised: Boolean = false,
    helpText: String? = null
) {
    var showHelpDialog by remember { mutableStateOf(value = false) }

    val valueTextColor = when {
        isAdjustmentAdvised -> Color(0xFFE65100)
        isPass == true -> Color(0xFF2E7D32)
        isPass == false -> Color(0xFFC62828)
        else -> MaterialTheme.colorScheme.onSurface
    }

    AppCard(
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.fillMaxHeight(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.weight(1f)
                    )

                    if (helpText != null) {
                        IconButton(
                            onClick = { showHelpDialog = true },
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                                contentDescription = "Help for $title",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(2.dp))

                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = valueTextColor
                )
            }

            Text(
                text = if (subtitle.isNullOrBlank()) " " else subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = if (subtitle.isNullOrBlank()) Color.Transparent else Color.Gray,
                maxLines = 1
            )
        }
    }

    if (showHelpDialog && helpText != null) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text(text = title) },
            text = { Text(text = helpText) },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) {
                    Text("OK")
                }
            }
        )
    }
}
