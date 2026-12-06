package com.example.presentation.tools

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.core.designsystem.GlassCard
import com.example.core.designsystem.GoldBadge
import com.example.core.designsystem.NoorThemeTokens
import com.example.domain.model.DeceasedGender
import com.example.domain.model.FitrahStaple
import com.example.domain.model.NisabStandard
import com.example.util.DigitFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZakatScreen(
    onBack: () -> Unit,
    viewModel: CalculatorsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val ext = NoorThemeTokens.colors
    val useBnDigits = state.settings.useBanglaDigits
    val context = LocalContext.current
    val input = state.zakatInput
    val res = state.zakatResult

    var cashText by remember { mutableStateOf("") }
    var goldGramsText by remember { mutableStateOf("") }
    var silverGramsText by remember { mutableStateOf("") }
    var investText by remember { mutableStateOf("") }
    var businessText by remember { mutableStateOf("") }
    var recvText by remember { mutableStateOf("") }
    var debtText by remember { mutableStateOf("") }
    var goldPriceText by remember(state.settings.zakatGoldPricePerGram) {
        mutableStateOf(state.settings.zakatGoldPricePerGram.toInt().toString())
    }
    var silverPriceText by remember(state.settings.zakatSilverPricePerGram) {
        mutableStateOf(state.settings.zakatSilverPricePerGram.toInt().toString())
    }

    val title = stringResource(R.string.zakat_title)
    val labelAssets = stringResource(R.string.zakat_total_assets)
    val labelNet = stringResource(R.string.zakat_net_wealth)
    val labelNisab = stringResource(R.string.zakat_nisab_threshold)
    val labelPayable = stringResource(R.string.zakat_payable)

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(title, color = ext.textPrimary) },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("zakat_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.close_action), tint = ext.textPrimary)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Result Summary Card
                item {
                    GlassCard(cornerRadius = 24.dp, highlighted = true, modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(stringResource(R.string.zakat_result_title), style = MaterialTheme.typography.titleMedium, color = ext.textPrimary)
                                GoldBadge(
                                    text = stringResource(
                                        if (res.isEligible) R.string.zakat_eligible_yes else R.string.zakat_eligible_no
                                    ),
                                )
                            }
                            SummaryRow(labelAssets, DigitFormatter.formatDecimal(res.totalAssets, 0, useBnDigits))
                            SummaryRow(labelNet, DigitFormatter.formatDecimal(res.netZakatableWealth, 0, useBnDigits))
                            SummaryRow(labelNisab, DigitFormatter.formatDecimal(res.nisabThreshold, 0, useBnDigits))
                            HorizontalDivider(color = ext.glassBorder)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(labelPayable, style = MaterialTheme.typography.titleMedium, color = ext.goldAccent, fontWeight = FontWeight.Bold)
                                Text(
                                    text = DigitFormatter.formatDecimal(res.zakatPayable, 2, useBnDigits),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = ext.goldAccent,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Button(
                                onClick = {
                                    val summary = buildString {
                                        appendLine(title)
                                        appendLine("$labelAssets: ${DigitFormatter.formatDecimal(res.totalAssets, 2, useBnDigits)}")
                                        appendLine("$labelNet: ${DigitFormatter.formatDecimal(res.netZakatableWealth, 2, useBnDigits)}")
                                        appendLine("$labelNisab: ${DigitFormatter.formatDecimal(res.nisabThreshold, 2, useBnDigits)}")
                                        appendLine("$labelPayable: ${DigitFormatter.formatDecimal(res.zakatPayable, 2, useBnDigits)}")
                                    }
                                    context.startActivity(
                                        Intent.createChooser(
                                            Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, summary)
                                            },
                                            null,
                                        )
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.share_summary))
                            }
                        }
                    }
                }

                // Nisab Standard & Metal Prices
                item {
                    GlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(stringResource(R.string.zakat_nisab_basis), style = MaterialTheme.typography.titleSmall, color = ext.textPrimary)
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                listOf(
                                    NisabStandard.SILVER to stringResource(R.string.nisab_silver),
                                    NisabStandard.GOLD to stringResource(R.string.nisab_gold),
                                ).forEachIndexed { idx, (std, lbl) ->
                                    SegmentedButton(
                                        selected = input.nisabStandard == std,
                                        onClick = { viewModel.updateZakat { it.copy(nisabStandard = std) } },
                                        shape = SegmentedButtonDefaults.itemShape(idx, 2),
                                    ) {
                                        Text(lbl, maxLines = 1)
                                    }
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                NumericField(
                                    label = stringResource(R.string.zakat_gold_price),
                                    value = goldPriceText,
                                    onValueChange = { v ->
                                        goldPriceText = v
                                        val gp = v.toDoubleOrNull() ?: 0.0
                                        viewModel.updateZakat { it.copy(goldPricePerGram = gp) }
                                        viewModel.persistMetalPrices(gp, input.silverPricePerGram)
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                                NumericField(
                                    label = stringResource(R.string.zakat_silver_price),
                                    value = silverPriceText,
                                    onValueChange = { v ->
                                        silverPriceText = v
                                        val sp = v.toDoubleOrNull() ?: 0.0
                                        viewModel.updateZakat { it.copy(silverPricePerGram = sp) }
                                        viewModel.persistMetalPrices(input.goldPricePerGram, sp)
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }

                // Assets & Liabilities
                item {
                    GlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            NumericField(stringResource(R.string.zakat_cash), cashText, { v ->
                                cashText = v
                                viewModel.updateZakat { it.copy(cashAndBank = v.toDoubleOrNull() ?: 0.0) }
                            }, Modifier.fillMaxWidth().testTag("zakat_cash_input"))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                NumericField(stringResource(R.string.zakat_gold_grams), goldGramsText, { v ->
                                    goldGramsText = v
                                    viewModel.updateZakat { it.copy(goldGrams = v.toDoubleOrNull() ?: 0.0) }
                                }, Modifier.weight(1f))
                                NumericField(stringResource(R.string.zakat_silver_grams), silverGramsText, { v ->
                                    silverGramsText = v
                                    viewModel.updateZakat { it.copy(silverGrams = v.toDoubleOrNull() ?: 0.0) }
                                }, Modifier.weight(1f))
                            }
                            NumericField(stringResource(R.string.zakat_investments), investText, { v ->
                                investText = v
                                viewModel.updateZakat { it.copy(investments = v.toDoubleOrNull() ?: 0.0) }
                            }, Modifier.fillMaxWidth())
                            NumericField(stringResource(R.string.zakat_business), businessText, { v ->
                                businessText = v
                                viewModel.updateZakat { it.copy(businessInventory = v.toDoubleOrNull() ?: 0.0) }
                            }, Modifier.fillMaxWidth())
                            NumericField(stringResource(R.string.zakat_receivables), recvText, { v ->
                                recvText = v
                                viewModel.updateZakat { it.copy(receivables = v.toDoubleOrNull() ?: 0.0) }
                            }, Modifier.fillMaxWidth())
                            NumericField(stringResource(R.string.zakat_liabilities), debtText, { v ->
                                debtText = v
                                viewModel.updateZakat { it.copy(liabilities = v.toDoubleOrNull() ?: 0.0) }
                            }, Modifier.fillMaxWidth())
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MirathScreen(
    onBack: () -> Unit,
    viewModel: CalculatorsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val ext = NoorThemeTokens.colors
    val useBnDigits = state.settings.useBanglaDigits
    val context = LocalContext.current
    val input = state.mirathInput
    val res = state.mirathResult

    var estateText by remember { mutableStateOf("100000") }
    var funeralText by remember { mutableStateOf("0") }
    var debtText by remember { mutableStateOf("0") }
    var wasiyyahText by remember { mutableStateOf("0") }

    val title = stringResource(R.string.mirath_title)

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(title, color = ext.textPrimary) },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("mirath_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.close_action), tint = ext.textPrimary)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 640.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Scholar Consultation Disclaimer
                item {
                    GlassCard(cornerRadius = 20.dp, highlighted = true, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(Icons.Rounded.Info, contentDescription = null, tint = ext.goldAccent)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.mirath_disclaimer),
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.textPrimary,
                            )
                        }
                    }
                }

                // Estate Inputs
                item {
                    GlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            NumericField(stringResource(R.string.mirath_gross_estate), estateText, { v ->
                                estateText = v
                                viewModel.updateMirath { it.copy(totalEstate = v.toDoubleOrNull() ?: 0.0) }
                            }, Modifier.fillMaxWidth().testTag("mirath_estate_input"))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                NumericField(stringResource(R.string.mirath_funeral), funeralText, { v ->
                                    funeralText = v
                                    viewModel.updateMirath { it.copy(funeralExpenses = v.toDoubleOrNull() ?: 0.0) }
                                }, Modifier.weight(1f))
                                NumericField(stringResource(R.string.mirath_debts), debtText, { v ->
                                    debtText = v
                                    viewModel.updateMirath { it.copy(debts = v.toDoubleOrNull() ?: 0.0) }
                                }, Modifier.weight(1f))
                            }
                            NumericField(stringResource(R.string.mirath_wasiyyah), wasiyyahText, { v ->
                                wasiyyahText = v
                                viewModel.updateMirath { it.copy(bequestWasiyyah = v.toDoubleOrNull() ?: 0.0) }
                            }, Modifier.fillMaxWidth())
                            if (res.bequestWasCapped) {
                                Text(stringResource(R.string.mirath_wasiyyah_capped), style = MaterialTheme.typography.labelSmall, color = ext.goldAccent)
                            }
                        }
                    }
                }

                // Heirs Selection
                item {
                    GlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(stringResource(R.string.mirath_deceased_gender), style = MaterialTheme.typography.titleSmall, color = ext.textPrimary)
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                listOf(
                                    DeceasedGender.MALE to stringResource(R.string.gender_male),
                                    DeceasedGender.FEMALE to stringResource(R.string.gender_female),
                                ).forEachIndexed { idx, (gender, lbl) ->
                                    SegmentedButton(
                                        selected = input.deceasedGender == gender,
                                        onClick = { viewModel.updateMirath { it.copy(deceasedGender = gender) } },
                                        shape = SegmentedButtonDefaults.itemShape(idx, 2),
                                    ) { Text(lbl) }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(stringResource(R.string.mirath_has_spouse), color = ext.textPrimary)
                                Switch(
                                    checked = input.hasSpouse,
                                    onCheckedChange = { checked -> viewModel.updateMirath { it.copy(hasSpouse = checked) } },
                                )
                            }

                            if (input.hasSpouse && input.deceasedGender == DeceasedGender.MALE) {
                                StepperRow(
                                    label = stringResource(R.string.mirath_wife_count),
                                    value = input.wifeCount,
                                    useBnDigits = useBnDigits,
                                    min = 1,
                                    max = 4,
                                    onChange = { c -> viewModel.updateMirath { it.copy(wifeCount = c) } },
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(stringResource(R.string.mirath_father_alive), color = ext.textPrimary)
                                Switch(
                                    checked = input.fatherAlive,
                                    onCheckedChange = { checked -> viewModel.updateMirath { it.copy(fatherAlive = checked) } },
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(stringResource(R.string.mirath_mother_alive), color = ext.textPrimary)
                                Switch(
                                    checked = input.motherAlive,
                                    onCheckedChange = { checked -> viewModel.updateMirath { it.copy(motherAlive = checked) } },
                                )
                            }

                            StepperRow(stringResource(R.string.mirath_sons), input.sons, useBnDigits, 0, 20) { c ->
                                viewModel.updateMirath { it.copy(sons = c) }
                            }
                            StepperRow(stringResource(R.string.mirath_daughters), input.daughters, useBnDigits, 0, 20) { c ->
                                viewModel.updateMirath { it.copy(daughters = c) }
                            }
                            StepperRow(stringResource(R.string.mirath_brothers), input.fullBrothers, useBnDigits, 0, 20) { c ->
                                viewModel.updateMirath { it.copy(fullBrothers = c) }
                            }
                            StepperRow(stringResource(R.string.mirath_sisters), input.fullSisters, useBnDigits, 0, 20) { c ->
                                viewModel.updateMirath { it.copy(fullSisters = c) }
                            }
                        }
                    }
                }

                // Distribution Results
                item {
                    GlassCard(cornerRadius = 24.dp, highlighted = true, modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SummaryRow(
                                stringResource(R.string.mirath_net_estate),
                                DigitFormatter.formatDecimal(res.netDistributableEstate, 2, useBnDigits),
                            )
                            if (res.adjustmentApplied == "AWL") {
                                GoldBadge(stringResource(R.string.mirath_awl_note))
                            } else if (res.adjustmentApplied == "RADD") {
                                GoldBadge(stringResource(R.string.mirath_radd_note))
                            }
                            HorizontalDivider(color = ext.glassBorder)

                            val linesForShare = mutableListOf<String>()
                            res.shares.forEach { share ->
                                val roleName = heirRoleLabel(share.roleKey)
                                val countSuffix = if (share.count > 1) " (×${DigitFormatter.formatNumber(share.count, useBnDigits)})" else ""
                                val pctText = "${DigitFormatter.formatDecimal(share.percentage, 1, useBnDigits)}%"
                                val amtText = DigitFormatter.formatDecimal(share.totalAmount, 2, useBnDigits)
                                linesForShare.add("$roleName$countSuffix: ${share.fractionLabel} ($pctText) -> $amtText")
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("$roleName$countSuffix", style = MaterialTheme.typography.titleSmall, color = ext.textPrimary)
                                        Text("${share.fractionLabel} • $pctText", style = MaterialTheme.typography.labelSmall, color = ext.textSecondary)
                                        share.noteKey?.let { nk ->
                                            val noteStr = when (nk) {
                                                "note_blocked" -> stringResource(R.string.note_blocked)
                                                "note_umariyyatan" -> stringResource(R.string.note_umariyyatan)
                                                else -> ""
                                            }
                                            if (noteStr.isNotEmpty()) {
                                                Text(noteStr, style = MaterialTheme.typography.labelSmall, color = ext.goldAccent)
                                            }
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(amtText, style = MaterialTheme.typography.titleMedium, color = ext.goldAccent, fontWeight = FontWeight.Bold)
                                        if (share.count > 1) {
                                            Text(
                                                text = "${DigitFormatter.formatDecimal(share.perPersonAmount, 2, useBnDigits)} /1",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ext.textSecondary,
                                            )
                                        }
                                    }
                                }
                            }

                            if (res.remainderToBaitulMal > 1e-2) {
                                Text(
                                    text = stringResource(
                                        R.string.mirath_baitul_mal,
                                        DigitFormatter.formatDecimal(res.remainderToBaitulMal, 2, useBnDigits),
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.textSecondary,
                                )
                            }

                            Button(
                                onClick = {
                                    val body = "$title\n${linesForShare.joinToString("\n")}"
                                    context.startActivity(
                                        Intent.createChooser(
                                            Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, body)
                                            },
                                            null,
                                        )
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.share_summary))
                            }
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FitrahScreen(
    onBack: () -> Unit,
    viewModel: CalculatorsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val ext = NoorThemeTokens.colors
    val useBnDigits = state.settings.useBanglaDigits
    val context = LocalContext.current
    val input = state.fitrahInput
    val res = state.fitrahResult
    var priceText by remember { mutableStateOf("70") }

    val title = stringResource(R.string.fitrah_title)
    val perPersonLabel = stringResource(R.string.fitrah_per_person)
    val totalLabel = stringResource(R.string.fitrah_total)

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(title, color = ext.textPrimary) },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("fitrah_back_button")) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.close_action), tint = ext.textPrimary)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 620.dp)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    GlassCard(cornerRadius = 24.dp, highlighted = true, modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SummaryRow(perPersonLabel, DigitFormatter.formatDecimal(res.perPersonAmount, 2, useBnDigits))
                            HorizontalDivider(color = ext.glassBorder)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(totalLabel, style = MaterialTheme.typography.titleMedium, color = ext.goldAccent, fontWeight = FontWeight.Bold)
                                Text(
                                    text = DigitFormatter.formatDecimal(res.totalAmount, 2, useBnDigits),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = ext.goldAccent,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Button(
                                onClick = {
                                    val body = "$title\n$perPersonLabel: ${DigitFormatter.formatDecimal(res.perPersonAmount, 2, useBnDigits)}\n$totalLabel: ${DigitFormatter.formatDecimal(res.totalAmount, 2, useBnDigits)}"
                                    context.startActivity(
                                        Intent.createChooser(
                                            Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, body)
                                            },
                                            null,
                                        )
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(Icons.Rounded.Share, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(stringResource(R.string.share_summary))
                            }
                        }
                    }
                }

                item {
                    GlassCard(cornerRadius = 22.dp, modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            StepperRow(
                                label = stringResource(R.string.fitrah_family_members),
                                value = input.familyMembers,
                                useBnDigits = useBnDigits,
                                min = 1,
                                max = 50,
                                onChange = { m -> viewModel.updateFitrah { it.copy(familyMembers = m) } },
                            )
                            Text(stringResource(R.string.fitrah_staple_type), style = MaterialTheme.typography.titleSmall, color = ext.textPrimary)
                            val staples = listOf(
                                FitrahStaple.WHEAT_FLOUR to R.string.staple_wheat,
                                FitrahStaple.BARLEY to R.string.staple_barley,
                                FitrahStaple.DATES to R.string.staple_dates,
                                FitrahStaple.RAISINS to R.string.staple_raisins,
                                FitrahStaple.CUSTOM to R.string.staple_custom,
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                staples.forEach { (st, resId) ->
                                    FilterChip(
                                        selected = input.staple == st,
                                        onClick = { viewModel.updateFitrah { it.copy(staple = st) } },
                                        label = { Text(stringResource(resId)) },
                                    )
                                }
                            }
                            NumericField(
                                label = stringResource(R.string.fitrah_unit_price),
                                value = priceText,
                                onValueChange = { v ->
                                    priceText = v
                                    viewModel.updateFitrah { it.copy(pricePerKgOrUnit = v.toDoubleOrNull() ?: 0.0) }
                                },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun heirRoleLabel(roleKey: String): String = when (roleKey) {
    "heir_husband" -> stringResource(R.string.heir_husband)
    "heir_wife" -> stringResource(R.string.heir_wife)
    "heir_father" -> stringResource(R.string.heir_father)
    "heir_mother" -> stringResource(R.string.heir_mother)
    "heir_son" -> stringResource(R.string.heir_son)
    "heir_daughter" -> stringResource(R.string.heir_daughter)
    "heir_full_brother" -> stringResource(R.string.heir_full_brother)
    else -> stringResource(R.string.heir_full_sister)
}

@Composable
private fun SummaryRow(label: String, value: String) {
    val ext = NoorThemeTokens.colors
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = ext.textSecondary)
        Text(value, style = MaterialTheme.typography.titleSmall, color = ext.textPrimary, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun NumericField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = { raw ->
            val filtered = raw.filter { it.isDigit() || it == '.' }
            onValueChange(filtered)
        },
        label = { Text(label, maxLines = 1) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier,
    )
}

@Composable
private fun StepperRow(
    label: String,
    value: Int,
    useBnDigits: Boolean,
    min: Int,
    max: Int,
    onChange: (Int) -> Unit,
) {
    val ext = NoorThemeTokens.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = ext.textPrimary)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { if (value > min) onChange(value - 1) }, enabled = value > min) {
                Icon(Icons.Rounded.Remove, contentDescription = null)
            }
            GoldBadge(text = DigitFormatter.formatNumber(value, useBnDigits))
            IconButton(onClick = { if (value < max) onChange(value + 1) }, enabled = value < max) {
                Icon(Icons.Rounded.Add, contentDescription = null)
            }
        }
    }
}
