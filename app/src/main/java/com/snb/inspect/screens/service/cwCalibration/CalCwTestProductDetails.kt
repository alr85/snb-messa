package com.snb.inspect.screens.service.cwCalibration

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.snb.inspect.calibrationViewModels.CalibrationCheckweigherViewModel
import com.snb.inspect.formModules.CalibrationHeader
import com.snb.inspect.formModules.LabeledTextFieldWithHelp
import com.snb.inspect.ui.theme.AppCard
import com.snb.inspect.ui.theme.ScrollableWithScrollbar

@Composable
fun CalCwTestProductDetails(viewModel: CalibrationCheckweigherViewModel) {
    val description = viewModel.productDescription.value
    val targetQn = viewModel.nominalPackageWeightQn.value
    val gross = viewModel.grossWeight.value

    val isNextStepEnabled = description.isNotBlank() || targetQn.isNotBlank() || gross.isNotBlank()

    LaunchedEffect(isNextStepEnabled) {
        viewModel.setCurrentScreenNextEnabled(isNextStepEnabled)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        CalibrationHeader(label = "Test Product for Dynamic Testing", isValid = isNextStepEnabled)

        ScrollableWithScrollbar(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp),
        ) {
            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Spacer(Modifier.height(4.dp))

                LabeledTextFieldWithHelp(
                    label = "Product / Pack Description",
                    value = viewModel.productDescription.value,
                    onValueChange = viewModel::setProductDescription,
                    helpText = "Enter description of the product or test pack (e.g. 500g Ready Meal)."
                )

                LabeledTextFieldWithHelp(
                    label = "Product Library Reference",
                    value = viewModel.productLibraryReference.value,
                    onValueChange = viewModel::setProductLibraryReference,
                    helpText = "Reference number or product memory index in the checkweigher library."
                )

                LabeledTextFieldWithHelp(
                    label = "Target Nominal Pack Weight Qn (g)",
                    value = viewModel.nominalPackageWeightQn.value,
                    onValueChange = viewModel::setNominalPackageWeightQn,
                    helpText = "Target package weight (Qn) used for Packaged Goods TNE / tolerance evaluations.",
                    keyboardType = KeyboardType.Decimal
                )

                LabeledTextFieldWithHelp(
                    label = "Package Length (mm)",
                    value = viewModel.productLength.value,
                    onValueChange = viewModel::setProductLength,
                    helpText = "Enter the physical length of the package in millimeters.",
                    keyboardType = KeyboardType.Decimal
                )

                LabeledTextFieldWithHelp(
                    label = "Package Width (mm)",
                    value = viewModel.productWidth.value,
                    onValueChange = viewModel::setProductWidth,
                    helpText = "Enter the physical width of the package in millimeters.",
                    keyboardType = KeyboardType.Decimal
                )

                LabeledTextFieldWithHelp(
                    label = "Package Height (mm)",
                    value = viewModel.productHeight.value,
                    onValueChange = viewModel::setProductHeight,
                    helpText = "Enter the physical height of the package in millimeters.",
                    keyboardType = KeyboardType.Decimal
                )



                LabeledTextFieldWithHelp(
                    label = "Gross Weight (g)",
                    value = viewModel.grossWeight.value,
                    onValueChange = viewModel::setGrossWeight,
                    helpText = "Use a calibrated scale to weigh the test package. Enter gross weight in grams.",
                    keyboardType = KeyboardType.Decimal
                )

                //TODO Change the below input to a Engineer Notes type input

                LabeledTextFieldWithHelp(
                    label = "Operating Conditions Notes",
                    value = viewModel.operatingConditionsNotes.value,
                    onValueChange = viewModel::setOperatingConditionsNotes,
                    helpText = "Additional notes on operating conditions during testing."
                )


                Spacer(Modifier.height(60.dp))
            }
        }
    }
}
