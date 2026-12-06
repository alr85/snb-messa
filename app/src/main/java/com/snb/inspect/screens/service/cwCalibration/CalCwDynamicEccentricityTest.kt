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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.snb.inspect.calibrationViewModels.CalibrationCheckweigherViewModel
import com.snb.inspect.formModules.CalibrationHeader
import com.snb.inspect.formModules.LabeledNetGrossSegmentedSwitchWithHelp
import com.snb.inspect.ui.theme.AppCard
import com.snb.inspect.ui.theme.ScrollableWithScrollbar
import com.snb.inspect.util.DynamicEccentricityTestResult
import kotlin.math.abs

@Composable
fun CalCwDynamicEccentricityTest(viewModel: CalibrationCheckweigherViewModel) {
    val centreReading = viewModel.dynamicEccentricityCentreReadingAsFound.value
    val frontReading = viewModel.dynamicEccentricityFrontReadingAsFound.value
    val backReading = viewModel.dynamicEccentricityBackReadingAsFound.value

    val limits by viewModel.evaluatedToleranceLimits.collectAsState()
    val calcResult by viewModel.evaluatedDynamicEccentricityResultAsFound.collectAsState()

    val isNextStepEnabled = centreReading.isNotBlank() && backReading.isNotBlank() && frontReading.isNotBlank()

    LaunchedEffect(isNextStepEnabled) {
        viewModel.setCurrentScreenNextEnabled(isNextStepEnabled)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        CalibrationHeader(
            label = "Dynamic Eccentricity (Off-Centre Weighing)",
            isValid = isNextStepEnabled,
        )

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
                                    text = "Nominal Quantity (Qn)",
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
                                val tneVal = if (qnVal != null && qnVal > 0.0) com.snb.inspect.util.CheckweigherCalculator.calculateTne(qnVal) else limits.tne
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
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Spacer(Modifier.height(4.dp))

                // Off-Centre Dynamic Pass Inputs Card
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            "Off-Centre Dynamic Passes",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        LabeledNetGrossSegmentedSwitchWithHelp(
                            label = "Readout Mode",
                            isNet = viewModel.isTarePreSubtracted.value ?: true,
                            onValueChange = viewModel::setIsTarePreSubtracted,
                            helpText = "Select 'Net' if tare is pre-subtracted on the checkweigher's readout display (Net Weight), or 'Gross' if tare is not pre-subtracted (Gross Weight)."
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = centreReading,
                                onValueChange = viewModel::setDynamicEccentricityCentreReadingAsFound,
                                label = { Text("Centre Reading (g)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )

                            OutlinedTextField(
                                value = backReading,
                                onValueChange = viewModel::setDynamicEccentricityBackReadingAsFound,
                                label = { Text("Rear Edge Reading (g)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )

                            OutlinedTextField(
                                value = frontReading,
                                onValueChange = viewModel::setDynamicEccentricityFrontReadingAsFound,
                                label = { Text("Front Edge Reading (g)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Evaluation Summary Card
                if (calcResult != null) {
                    EvaluationSummaryCard(calcResult!!)
                }

                Spacer(Modifier.height(60.dp))
            }
        }
    }
}

@Composable
private fun EvaluationSummaryCard(res: DynamicEccentricityTestResult) {
    val isAdvisory = res.mpe == Double.MAX_VALUE || res.mpe >= 1e9

    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Dynamic Eccentricity Assessment",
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
                        color = if (res.isPass) Color(0xFF2E7D32) else Color(0xFFC62828),
                        shape = MaterialTheme.shapes.extraSmall
                    ) {
                        Text(
                            text = if (res.isPass) "PASS" else "FAIL",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Position Errors
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val isFrontPass = if (isAdvisory) null else abs(res.frontError) <= res.mpe
                ValueBox(
                    title = "Front Position Error",
                    value = "%+.2fg".format(res.frontError),
                    subtitle = if (isAdvisory) "" else "Limit: ±%.2fg".format(res.mpe),
                    isPass = isFrontPass,
                    helpText = "Deviation of the dynamic weighing reading when the test pack is passed along the front edge of the conveyor belt.",
                    modifier = Modifier.weight(1f)
                )

                val isBackPass = if (isAdvisory) null else abs(res.backError) <= res.mpe
                ValueBox(
                    title = "Rear Position Error",
                    value = "%+.2fg".format(res.backError),
                    subtitle = if (isAdvisory) "" else "Limit: ±%.2fg".format(res.mpe),
                    isPass = isBackPass,
                    helpText = "Deviation of the dynamic weighing reading when the test pack is passed along the rear edge of the conveyor belt.",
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
    helpText: String? = null
) {
    var showHelpDialog by remember { mutableStateOf(value = false) }

    val valueTextColor = when (isPass) {
        true -> Color(0xFF2E7D32)
        false -> Color(0xFFC62828)
        null -> MaterialTheme.colorScheme.onSurface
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
                .fillMaxHeight()
                .padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (helpText != null) {
                    IconButton(
                        onClick = { showHelpDialog = true },
                        modifier = Modifier.size(20.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.HelpOutline,
                            contentDescription = "Help for $title",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = valueTextColor
            )

            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isPass == false) Color(0xFFC62828) else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (isPass == false) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }

    if (showHelpDialog && helpText != null) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text(text = title) },
            text = { Text(text = helpText) },
            confirmButton = {
                TextButton(onClick = { showHelpDialog = false }) { Text("OK") }
            }
        )
    }
}
