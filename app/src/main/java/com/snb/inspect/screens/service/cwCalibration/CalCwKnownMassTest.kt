package com.snb.inspect.screens.service.cwCalibration

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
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
import com.snb.inspect.formModules.LabeledTextFieldWithHelp
import com.snb.inspect.ui.theme.AppCard
import com.snb.inspect.ui.theme.ScrollableWithScrollbar
import com.snb.inspect.util.CheckweigherAccuracyCalculator
import com.snb.inspect.util.CheckweigherAccuracyResult
import com.snb.inspect.util.PassFail
import kotlin.math.abs

@Composable
fun CalCwKnownMassTest(viewModel: CalibrationCheckweigherViewModel) {
    val grossWeight = viewModel.grossWeight.value
    val staticScale = viewModel.staticScaleWeightAsFound.value
    val checkweigher = viewModel.checkweigherWeightAsFound.value

    val limits by viewModel.evaluatedToleranceLimits.collectAsState()
    val accuracyResult by viewModel.dynamicAccuracyResultAsFound.collectAsState(initial = null)

    val isNextStepEnabled = grossWeight.isNotBlank() && staticScale.isNotBlank() && checkweigher.isNotBlank()

    LaunchedEffect(isNextStepEnabled) {
        viewModel.setCurrentScreenNextEnabled(isNextStepEnabled)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        CalibrationHeader(
            label = "Known Mass Test",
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
                                val tneVal = if (qnVal != null && qnVal > 0.0) CheckweigherAccuracyCalculator.tneFromGovTable(qnVal) else limits.tne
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

                // Nominal Package Limits Card
                NominalLimitsCard(accuracyResult)

                // Test Pack Gross Weight Card
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            "Test Pack Gross Weight",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        LabeledTextFieldWithHelp(
                            label = "Gross Weight (g)",
                            value = viewModel.grossWeight.value,
                            onValueChange = viewModel::setGrossWeight,
                            helpText = "Use a calibrated static scale to weigh the representative test pack. Enter gross weight in grams.",
                            keyboardType = KeyboardType.Decimal
                        )
                    }
                }

                // Static Reference Scale Details Card
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            "Static Reference Scale Details",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = viewModel.staticScaleManufacturer.value,
                                onValueChange = viewModel::setStaticScaleManufacturer,
                                label = { Text("Manufacturer") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = viewModel.staticScaleModel.value,
                                onValueChange = {
                                    viewModel.setStaticScaleModel(it)
                                    viewModel.setStaticScaleMakeModel("${viewModel.staticScaleManufacturer.value} $it".trim())
                                },
                                label = { Text("Model") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = viewModel.staticScaleSerial.value,
                                onValueChange = viewModel::setStaticScaleSerial,
                                label = { Text("Serial Number") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = viewModel.staticScaleCertRef.value,
                                onValueChange = viewModel::setStaticScaleCertRef,
                                label = { Text("Cert / Verification Ref") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        OutlinedTextField(
                            value = viewModel.staticScaleResolution.value,
                            onValueChange = viewModel::setStaticScaleResolution,
                            label = { Text("Verification Scale Interval e (g)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Known Mass Check Inputs Card
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            "Known Mass Check",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            "Compare the dynamic checkweigher reading against the reference static scale reading.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = staticScale,
                                onValueChange = viewModel::setStaticScaleWeightAsFound,
                                label = { Text("Static Scale Reading (g)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )

                            OutlinedTextField(
                                value = checkweigher,
                                onValueChange = viewModel::setCheckweigherWeightAsFound,
                                label = { Text("Checkweigher Reading (g)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Known Mass Assessment Summary Card
                if (accuracyResult != null && (staticScale.isNotBlank() || checkweigher.isNotBlank())) {
                    KnownMassAssessmentCard(
                        result = accuracyResult!!,
                        staticScaleStr = staticScale,
                        checkweigherStr = checkweigher
                    )
                }

                Spacer(Modifier.height(60.dp))
            }
        }
    }
}

@Composable
private fun NominalLimitsCard(result: CheckweigherAccuracyResult?) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Nominal Package Limits",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Icon(Icons.Default.Calculate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }

            if (result != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ValuePill(title = "TNE", value = "%.1fg".format(result.tne), modifier = Modifier.weight(1f))
                    ValuePill(title = "T1 (TNE×1)", value = "%.1fg".format(result.t1), modifier = Modifier.weight(1f))
                    ValuePill(title = "T2 (TNE×2)", value = "%.1fg".format(result.t2), modifier = Modifier.weight(1f))
                }
                Text(
                    text = CheckweigherAccuracyCalculator.tneRuleText(result.tNom),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = "Awaiting valid product nominal quantity.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ValuePill(title: String, value: String, modifier: Modifier = Modifier) {
    AppCard(
        shape = MaterialTheme.shapes.medium,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun KnownMassAssessmentCard(
    result: CheckweigherAccuracyResult,
    staticScaleStr: String,
    checkweigherStr: String
) {
    val staticVal = staticScaleStr.toDoubleOrNull()
    val cwVal = checkweigherStr.toDoubleOrNull()
    val passFail = result.knownMassPassFail
    val threshold = result.tne / 5.0
    val diff = if (staticVal != null && cwVal != null) cwVal - staticVal else null

    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Known Mass Assessment",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                when (passFail) {
                    PassFail.Pass -> Surface(
                        color = Color(0xFF2E7D32),
                        shape = MaterialTheme.shapes.extraSmall
                    ) {
                        Text(
                            text = "PASS",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    PassFail.Fail -> Surface(
                        color = Color(0xFFC62828),
                        shape = MaterialTheme.shapes.extraSmall
                    ) {
                        Text(
                            text = "FAIL",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    null -> Surface(
                        color = Color(0xFFE3F2FD),
                        shape = MaterialTheme.shapes.extraSmall
                    ) {
                        Text(
                            text = "AWAITING DATA",
                            color = Color(0xFF1565C0),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ValuePill(
                    title = "Observed Difference",
                    value = if (diff != null) "%+.2fg".format(diff) else "—",
                    modifier = Modifier.weight(1f)
                )
                ValuePill(
                    title = "Allowable Limit (TNE ÷ 5)",
                    value = "±%.2fg".format(threshold),
                    modifier = Modifier.weight(1f)
                )
            }

            val bgColor = when (passFail) {
                PassFail.Pass -> Color(0xFFE8F5E9)
                PassFail.Fail -> Color(0xFFFFEBEE)
                null -> Color(0xFFE3F2FD)
            }

            val contentColor = when (passFail) {
                PassFail.Pass -> Color(0xFF2E7D32)
                PassFail.Fail -> Color(0xFFC62828)
                null -> Color(0xFF1565C0)
            }

            val description = when (passFail) {
                PassFail.Pass -> "✅ Scale difference (${"%.2f".format(abs(diff ?: 0.0))}g) is within allowable limit (±${"%.2f".format(threshold)}g per TNE ÷ 5 rule)."
                PassFail.Fail -> "❌ Scale difference (${"%.2f".format(abs(diff ?: 0.0))}g) exceeds allowable limit (±${"%.2f".format(threshold)}g per TNE ÷ 5 rule)."
                null -> "ℹ️ Enter both Static Scale and Checkweigher readings to calculate Known Mass accuracy."
            }

            Surface(
                color = bgColor,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = description,
                    color = contentColor,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}
