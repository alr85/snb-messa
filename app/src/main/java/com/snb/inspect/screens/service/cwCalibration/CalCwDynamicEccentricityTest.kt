package com.snb.inspect.screens.service.cwCalibration

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.filled.CompassCalibration
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Tune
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
import com.snb.inspect.ui.theme.AppCard
import com.snb.inspect.ui.theme.ScrollableWithScrollbar
import com.snb.inspect.util.DynamicEccentricityTestResult
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalCwDynamicEccentricityTest(viewModel: CalibrationCheckweigherViewModel) {
    val frontReading = viewModel.dynamicEccentricityFrontReadingAsFound.value
    val backReading = viewModel.dynamicEccentricityBackReadingAsFound.value
    val testLoadInput = viewModel.dynamicEccentricityTestWeightAsFound.value
    val staticRefWeight = viewModel.staticScaleWeightAsFound.value
    val grossWeight = viewModel.grossWeight.value

    val limits by viewModel.evaluatedToleranceLimits.collectAsState()
    val calcResult by viewModel.evaluatedDynamicEccentricityResultAsFound.collectAsState()

    val isNextStepEnabled = frontReading.isNotBlank() && backReading.isNotBlank()

    LaunchedEffect(isNextStepEnabled) {
        viewModel.setCurrentScreenNextEnabled(isNextStepEnabled)
    }

    val maxCapVal = viewModel.maxCapacity.value.toDoubleOrNull()
    val tareVal = viewModel.tareWeight.value.toDoubleOrNull() ?: 0.0
    val suggestedLoad = maxCapVal?.let { "%.1f".format((it / 3.0) + tareVal) }

    Column(modifier = Modifier.fillMaxSize()) {
        CalibrationHeader(
            label = "Dynamic Eccentricity (Off-Centre Weighing)",
            isValid = isNextStepEnabled
        )

        ScrollableWithScrollbar(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Spacer(Modifier.height(4.dp))

                // Sticky Test Pack Details Banner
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
                                    ?: viewModel.grossWeight.value.toDoubleOrNull()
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

                // Procedure Guidance Card
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Dynamic Eccentricity Procedure",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            "1. Test load: Representative pack (~1/3 Max capacity + additive tare).\n" +
                            "2. Front position pass: Pass load dynamically towards the front edge of the conveyor (halfway between centre and front edge).\n" +
                            "3. Back position pass: Repeat test towards the back edge (halfway between centre and back edge).\n" +
                            "4. Assessment: Evaluated against active tolerance class.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Global Calibration Tolerance Class Card
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                "Global Calibration Tolerance Class",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Text(
                            limits.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        val eccLimitDisplay = if (limits.allowedStaticMpe >= Double.MAX_VALUE) "Advisory (None)" else "±%.2fg".format(limits.allowedStaticMpe)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ValueBox(title = "Tolerance Mode", value = limits.mode.label, modifier = Modifier.weight(1f))
                            ValueBox(title = "Eccentricity Limit", value = eccLimitDisplay, modifier = Modifier.weight(1f))
                        }
                    }
                }

                // Test Parameters Card
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Test Load & Baseline Setup",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(Icons.Default.CompassCalibration, contentDescription = null)
                        }

                        if (suggestedLoad != null) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "💡 Recommended Test Load (1/3 Max + Tare): ${suggestedLoad}g",
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(8.dp),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = testLoadInput,
                                onValueChange = viewModel::setDynamicEccentricityTestWeightAsFound,
                                label = { Text("Representative Pack Load (g)") },
                                placeholder = { Text(staticRefWeight.ifBlank { grossWeight.ifBlank { "e.g. 500" } }) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )

                            OutlinedTextField(
                                value = viewModel.dynamicEccentricityCentreReadingAsFound.value,
                                onValueChange = viewModel::setDynamicEccentricityCentreReadingAsFound,
                                label = { Text("Centre Reading (g, Optional)") },
                                placeholder = { Text("Defaults to Test Load") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Off-Centre Dynamic Pass Inputs Card
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            "Off-Centre Dynamic Passes",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = frontReading,
                                onValueChange = viewModel::setDynamicEccentricityFrontReadingAsFound,
                                label = { Text("Front Edge Reading (g)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )

                            OutlinedTextField(
                                value = backReading,
                                onValueChange = viewModel::setDynamicEccentricityBackReadingAsFound,
                                label = { Text("Back Edge Reading (g)") },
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

            // Row 1: Position Errors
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
                    helpText = "Deviation of the dynamic weighing reading when the test pack is passed along the front edge of the conveyor belt.\n\nCalculation: Front Reading - Baseline Load",
                    modifier = Modifier.weight(1f)
                )

                val isBackPass = if (isAdvisory) null else abs(res.backError) <= res.mpe
                ValueBox(
                    title = "Back Position Error",
                    value = "%+.2fg".format(res.backError),
                    subtitle = if (isAdvisory) "" else "Limit: ±%.2fg".format(res.mpe),
                    isPass = isBackPass,
                    helpText = "Deviation of the dynamic weighing reading when the test pack is passed along the back edge of the conveyor belt.\n\nCalculation: Back Reading - Baseline Load",
                    modifier = Modifier.weight(1f)
                )
            }

            // Row 2: Max Deviation & Allowed Limit
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ValueBox(
                    title = "Max Eccentricity Deviation",
                    value = "%.2fg".format(res.maxError),
                    subtitle = if (isAdvisory) "" else "Limit: ±%.2fg".format(res.mpe),
                    isPass = if (isAdvisory) null else res.isPass,
                    helpText = "The worst-case absolute position error observed across front and back off-centre dynamic passes.\n\nCalculation: Max(|Front Error|, |Back Error|)",
                    modifier = Modifier.weight(1f)
                )

                val mpeDisplay = if (isAdvisory) "Advisory" else "±%.2fg".format(res.mpe)
                ValueBox(
                    title = "Allowed Static MPE Limit",
                    value = mpeDisplay,
                    subtitle = res.toleranceDescription.ifBlank { "Active Class" },
                    helpText = "The maximum permissible error allowed for off-centre positioning under the active tolerance mode.",
                    modifier = Modifier.weight(1f)
                )
            }

            // Row 3: Baseline & Tolerance Rule
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ValueBox(
                    title = "Baseline Test Load",
                    value = "%.2fg".format(res.referenceWeight),
                    subtitle = "Reference Weight",
                    helpText = "The reference weight or centre reading against which off-centre position passes are evaluated.",
                    modifier = Modifier.weight(1f)
                )

                ValueBox(
                    title = "Tolerance Rule",
                    value = res.toleranceDescription.ifBlank { "Global Class" },
                    subtitle = "",
                    helpText = "The active tolerance class or rule governing the allowable off-centre error threshold.",
                    modifier = Modifier.weight(1f)
                )
            }

            Surface(
                color = if (isAdvisory) Color(0xFFE3F2FD) else if (res.isPass) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                val summaryText = when {
                    isAdvisory -> "ℹ️ Advisory Mode: Max position error (${"%.2f".format(res.maxError)}g) reported for advisory purposes only (no limits enforced)."
                    res.isPass -> "✅ Compliant: Max position error (${"%.2f".format(res.maxError)}g) is within allowable limit (±${"%.2f".format(res.mpe)}g) per ${res.toleranceDescription}."
                    else -> "❌ Exceeds limit: Max position error (${"%.2f".format(res.maxError)}g) exceeds allowable limit (±${"%.2f".format(res.mpe)}g) per ${res.toleranceDescription}."
                }
                Text(
                    text = summaryText,
                    color = if (isAdvisory) Color(0xFF1565C0) else if (res.isPass) Color(0xFF2E7D32) else Color(0xFFC62828),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

@Composable
private fun ValueBox(
    title: String,
    value: String,
    subtitle: String? = null,
    isPass: Boolean? = null,
    helpText: String? = null,
    modifier: Modifier = Modifier
) {
    var showHelpDialog by remember { mutableStateOf(false) }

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
