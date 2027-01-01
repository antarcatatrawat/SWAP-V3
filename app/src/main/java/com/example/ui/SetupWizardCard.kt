package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.engine.PairRecommendation
import com.example.engine.StrategyProfileResolver
import com.example.model.ContextualInputKind
import com.example.model.ModeCategoryTab
import com.example.model.ModifierId
import com.example.model.MutationLabVariant
import com.example.model.OfficialModeCatalog
import com.example.model.OfficialModeEntry
import com.example.model.OfficialModifierCatalog
import com.example.model.PermanentMutation
import com.example.model.PieceColor

/**
 * Mandatory 3-step pre-match setup wizard:
 * 1) Mode (47 Daily incl. 10 Studio, 8 Solo, PvP Standar, Match Rumble)
 * 2) Modifier (confirm Tanpa Modifier or up to 3 of 31 official modifiers + contextual inputs)
 * 3) Booster & 2 Perk (pick 1 from Top 3 distinct-booster recommendations)
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SetupWizardCard(
    state: AdvisorUiState,
    viewModel: SoloAdvisorViewModel
) {
    val wizard = state.setupWizard
    val selectedEntry = remember(wizard.selectedOfficialModeId, state.mode) {
        OfficialModeCatalog.findById(wizard.selectedOfficialModeId)
            ?: OfficialModeCatalog.defaultEntryFor(state.mode)
    }
    val strategy = remember(state.mode, state.params, selectedEntry) {
        StrategyProfileResolver.resolve(state.mode, state.params, selectedEntry)
    }
    val isExpanded = !wizard.isWizardCollapsed

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("setup_wizard_card"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (wizard.canStartOverlay) 1.2.dp else 1.dp,
            color = if (wizard.canStartOverlay) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header row + expand toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (wizard.canStartOverlay) "Setup Manual Siap ✓" else "Setup Manual (Opsional · 3 langkah)",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (wizard.canStartOverlay) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isExpanded || wizard.canStartOverlay) {
                            "${if (wizard.canStartOverlay) "Kunci Manual Penuh • " else ""}${strategy.strategySummaryTag}"
                        } else {
                            "Ketuk untuk pilih mode, modifier, atau paket secara manual"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                TextButton(
                    onClick = { viewModel.toggleWizardExpanded() },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("wizard_edit_setup_button")
                ) {
                    Text(
                        text = if (isExpanded) "Tutup ▲" else "Buka ▼",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Collapsed confirmed readiness summary
            if (wizard.canStartOverlay && !isExpanded) {
                ConfirmedSummaryBanner(state = state, selectedEntry = selectedEntry, strategy = strategy, wizard = wizard, viewModel = viewModel)
                return@Column
            }

            if (!isExpanded) {
                return@Column
            }

            // 3-step stepper pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                SetupStep.entries.forEach { step ->
                    val active = wizard.currentStep == step
                    val done = when (step) {
                        SetupStep.MODE -> wizard.modeConfirmed
                        SetupStep.MODIFIER -> wizard.modifierConfirmed
                        SetupStep.PAIR -> wizard.pairConfirmed
                    }
                    Surface(
                        onClick = { viewModel.jumpToWizardStep(step) },
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .height(48.dp)
                            .testTag("wizard_step_${step.stepNumber}"),
                        shape = RoundedCornerShape(10.dp),
                        color = when {
                            active -> MaterialTheme.colorScheme.primary
                            done -> MaterialTheme.colorScheme.secondaryContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                active -> MaterialTheme.colorScheme.primary
                                done -> MaterialTheme.colorScheme.secondary
                                else -> MaterialTheme.colorScheme.outline
                            }
                        )
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 6.dp)) {
                            Text(
                                text = if (done && !active) "${step.label} ✓" else step.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = when {
                                    active -> MaterialTheme.colorScheme.onPrimary
                                    done -> MaterialTheme.colorScheme.secondary
                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Active step body
            when (wizard.currentStep) {
                SetupStep.MODE -> WizardStepModeContent(
                    state = state,
                    selectedEntry = selectedEntry,
                    viewModel = viewModel
                )
                SetupStep.MODIFIER -> WizardStepModifierContent(
                    state = state,
                    selectedEntry = selectedEntry,
                    viewModel = viewModel
                )
                SetupStep.PAIR -> WizardStepPairContent(
                    state = state,
                    selectedEntry = selectedEntry,
                    strategySummary = strategy.strategySummaryTag,
                    viewModel = viewModel
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ConfirmedSummaryBanner(
    state: AdvisorUiState,
    selectedEntry: OfficialModeEntry,
    strategy: com.example.engine.StrategyProfile,
    wizard: SetupWizardState,
    viewModel: SoloAdvisorViewModel
) {
    val pair = wizard.selectedPair
    val modNames = if (strategy.effectiveModifiers.isEmpty()) {
        "Tanpa Modifier"
    } else {
        strategy.effectiveModifiers.joinToString(", ") { mod ->
            OfficialModifierCatalog.findById(mod)?.displayName ?: mod.displayName
        }
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("wizard_lock_badge"),
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Lock,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "Kunci Manual Penuh Aktif — mode, modifier & paket tidak ditimpa deteksi otomatis hingga Anda reset.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Text(
                text = "Mode: ${strategy.officialMode.displayName} (${selectedEntry.code})",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Modifier: $modNames",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (pair != null) {
                Text(
                    text = "Paket: ${pair.booster.name} + ${pair.perk1.name} & ${pair.perk2.name}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                strategy.honestyBadges.take(4).forEach { badge ->
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.jumpToWizardStep(SetupStep.MODE) },
                    contentPadding = PaddingValues(horizontal = 6.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text(
                        "Ganti Mode",
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = { viewModel.jumpToWizardStep(SetupStep.MODIFIER) },
                    contentPadding = PaddingValues(horizontal = 6.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text(
                        "Ubah Mod",
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = { viewModel.jumpToWizardStep(SetupStep.PAIR) },
                    contentPadding = PaddingValues(horizontal = 6.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text(
                        "Ganti Paket",
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            TextButton(
                onClick = { viewModel.resetManualSetupToAuto() },
                modifier = Modifier
                    .align(Alignment.End)
                    .minimumInteractiveComponentSize()
                    .testTag("wizard_reset_to_auto_button")
            ) {
                Text(
                    "Kembali ke Deteksi Otomatis",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
private fun WizardStepModeContent(
    state: AdvisorUiState,
    selectedEntry: OfficialModeEntry,
    viewModel: SoloAdvisorViewModel
) {
    val wizard = state.setupWizard
    val filteredModes = remember(wizard.selectedTab, wizard.modeSearchQuery) {
        OfficialModeCatalog.filterForTab(wizard.selectedTab, wizard.modeSearchQuery)
    }
    val lastSnapshot = state.calibration.lastSetupSnapshot

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (lastSnapshot != null) {
            val savedModeName = remember(lastSnapshot.officialModeId) {
                OfficialModeCatalog.findById(lastSnapshot.officialModeId)?.displayName ?: lastSnapshot.officialModeId
            }
            val savedBoosterName = remember(lastSnapshot.boosterId) {
                lastSnapshot.boosterId?.let { com.example.model.BoosterCatalog.findById(it)?.name }
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Column {
                            Text(
                                text = "Terakhir: $savedModeName",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = buildString {
                                    append("${lastSnapshot.modifiers.size} mod")
                                    if (savedBoosterName != null) append(" • $savedBoosterName")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    OutlinedButton(
                        onClick = { viewModel.applyLastSetupSnapshot() },
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(48.dp)
                            .testTag("wizard_apply_last_setup")
                    ) {
                        Text("Pakai Terakhir", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                }
            }
        }
        Text(
            "Pilih mode yang sama dengan event di game. Jika ragu, biarkan deteksi otomatis berjalan atau mulai dari mode Solo/Score Rally; Anda bisa mengubahnya kapan saja.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        OutlinedTextField(
            value = wizard.modeSearchQuery,
            onValueChange = { viewModel.setModeSearchQuery(it) },
            placeholder = { Text("Cari mode harian, solo, atau format khusus...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            },
            trailingIcon = {
                if (wizard.modeSearchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { viewModel.setModeSearchQuery("") },
                        modifier = Modifier.testTag("wizard_mode_search_clear")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Hapus pencarian mode",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("wizard_mode_search")
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ModeCategoryTab.entries.forEach { tab ->
                val active = wizard.selectedTab == tab && wizard.modeSearchQuery.isBlank()
                Surface(
                    onClick = {
                        viewModel.setModeSearchQuery("")
                        viewModel.selectWizardTab(tab)
                    },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .testTag("wizard_tab_${tab.name.lowercase()}"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline)
                ) {
                    Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = tab.displayName,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Bounded scrollable catalog list (safe inside parent verticalScroll)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 280.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (filteredModes.isEmpty()) {
                Text(
                    text = "Mode tidak ditemukan untuk \"${wizard.modeSearchQuery}\".",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(8.dp)
                )
            } else {
                filteredModes.forEach { entry ->
                    val isSelected = entry.id == selectedEntry.id
                    Surface(
                        onClick = { viewModel.selectOfficialMode(entry.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("wizard_mode_${entry.id}"),
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background,
                        border = BorderStroke(
                            if (isSelected) 1.5.dp else 1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${entry.code} • ${entry.displayName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${entry.unlockBadge} • ${entry.verificationStatus.badgeLabel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            Text(
                                text = entry.shortRuleText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Strategi: ${entry.strategyTag}${if (entry.hasSoloRebalanceNotice) " • Solo rebalance" else ""}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // Special detail notices / sub-selectors for selected mode
        selectedEntry.antiConfusionNote?.let { note ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = note,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(8.dp)
                )
            }
        }
        selectedEntry.unverifiedNote?.let { unv ->
            Text(
                text = "Catatan Verifikasi: $unv",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.tertiary
            )
        }

        // Mutation Lab 4-variant selector
        if (selectedEntry.id == "mutation_lab_solo" || selectedEntry.id == "mutation_lab_daily") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MutationLabVariant.entries.forEach { variant ->
                    val active = state.params.mutationLabVariant == variant
                    Surface(
                        onClick = { viewModel.setMutationLabVariant(variant) },
                        modifier = Modifier.minimumInteractiveComponentSize().height(48.dp).testTag("wizard_mutation_variant_${variant.name.lowercase()}"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline)
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = variant.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Solo Quest active sub-mode selector
        if (selectedEntry.id == "solo_quest") {
            val questSubs = listOf(
                "cosmic_rush" to "Cosmic Rush",
                "perfect_heist" to "Perfect Heist",
                "score_rally" to "Score Rally",
                "speed_solo" to "Speed Solo",
                "mutation_lab_solo" to "Mutation Lab"
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                questSubs.forEach { (id, label) ->
                    val active = state.params.soloQuestSubModeId == id
                    Surface(
                        onClick = { viewModel.setSoloQuestSubMode(if (active) null else id) },
                        modifier = Modifier.minimumInteractiveComponentSize().height(48.dp).testTag("wizard_solo_quest_$id"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline)
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        Button(
            onClick = { viewModel.confirmModeStep() },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("wizard_confirm_mode_button"),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Konfirmasi Mode (${selectedEntry.displayName}) → Langkah 2")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WizardStepModifierContent(
    state: AdvisorUiState,
    selectedEntry: OfficialModeEntry,
    viewModel: SoloAdvisorViewModel
) {
    val activeExtraCount = state.params.activeModifiers.count {
        it != selectedEntry.overlappingModifierId && OfficialModifierCatalog.findById(it) != null
    }
    var showMutations by remember { mutableStateOf(state.params.activeMutations.isNotEmpty()) }
    var modSearchQuery by remember { mutableStateOf("") }

    val filteredModifiers = remember(modSearchQuery) {
        val q = modSearchQuery.trim()
        if (q.isEmpty()) {
            OfficialModifierCatalog.allModifiers
        } else {
            OfficialModifierCatalog.allModifiers.filter { mod ->
                mod.displayName.contains(q, ignoreCase = true) ||
                    mod.code.contains(q, ignoreCase = true) ||
                    mod.shortRuleText.contains(q, ignoreCase = true)
            }
        }
    }

    val requiredContext = remember(selectedEntry, state.params.activeModifiers) {
        buildSet {
            addAll(selectedEntry.contextualInputs)
            state.params.activeModifiers.forEach { id ->
                OfficialModifierCatalog.findById(id)?.let { addAll(it.contextualInputs) }
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "Pilih hanya modifier yang aktif di pertandingan. Jika tidak memakai modifier, tekan Tanpa Modifier.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Pilih hingga 3 Modifier ($activeExtraCount/3 aktif)",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            OutlinedButton(
                onClick = { viewModel.confirmNoModifiers() },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .testTag("wizard_confirm_no_modifier_button")
            ) {
                Text("Tanpa Modifier", style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
        }

        selectedEntry.overlappingModifierId?.let { overlap ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = "Aktif otomatis dari Mode ${selectedEntry.displayName}: ${overlap.displayName} (tidak memakai kuota 3 slot)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(8.dp)
                )
            }
        }

        if (state.params.activeModifiers.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                state.params.activeModifiers.forEach { modId ->
                    val modEntry = OfficialModifierCatalog.findById(modId)
                    Surface(
                        onClick = { viewModel.toggleWizardModifier(modId) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(48.dp),
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${modEntry?.displayName ?: modId.displayName} ✕",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        OutlinedTextField(
            value = modSearchQuery,
            onValueChange = { modSearchQuery = it },
            placeholder = { Text("Cari modifier (misal 5 Colors, Boosted, Sprint)...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            },
            trailingIcon = {
                if (modSearchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { modSearchQuery = "" },
                        modifier = Modifier.testTag("wizard_mod_search_clear")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Hapus pencarian modifier",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("wizard_mod_search")
        )

        // Scrollable 31 official modifiers list
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 260.dp)
                .verticalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (filteredModifiers.isEmpty()) {
                Text(
                    text = "Modifier \"$modSearchQuery\" tidak ditemukan.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(8.dp)
                )
            } else {
                filteredModifiers.forEach { mod ->
                    val isOverlapping = mod.id == selectedEntry.overlappingModifierId
                    val active = isOverlapping || mod.id in state.params.activeModifiers
                    Surface(
                        onClick = { viewModel.toggleWizardModifier(mod.id) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .height(48.dp)
                            .testTag("wizard_mod_${mod.id.name.lowercase()}"),
                        shape = RoundedCornerShape(10.dp),
                        color = when {
                            isOverlapping -> MaterialTheme.colorScheme.secondaryContainer
                            active -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.background
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                isOverlapping -> MaterialTheme.colorScheme.secondary
                                active -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.outline
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${if (active) "✓ " else ""}${mod.code} ${mod.displayName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        val activePalette = remember(selectedEntry, state.params.activeModifiers) {
            val palSize = when {
                ModifierId.SEVEN_COLORS in state.params.activeModifiers -> 7
                ModifierId.FIVE_COLORS in state.params.activeModifiers ||
                    selectedEntry.overlappingModifierId == ModifierId.FIVE_COLORS -> 5
                else -> 6
            }
            PieceColor.defaultForSize(palSize)
        }
        // Dynamic contextual inputs matching chosen Mode / Modifiers
        if (ContextualInputKind.HOT_COLOR in requiredContext) {
            ColorChoiceStrip(
                title = "Pilih Warna Hot Color:",
                palette = activePalette,
                selectedColors = state.params.hotColor?.let { setOf(it) } ?: emptySet(),
                onToggle = { color ->
                    viewModel.updateParams { p -> p.copy(hotColor = if (p.hotColor == color) null else color) }
                },
                testTagPrefix = "wizard_hot"
            )
        }
        if (ContextualInputKind.ENERGIZED_COLORS in requiredContext) {
            ColorChoiceStrip(
                title = "Pilih hingga 2 Warna Energized (${state.params.energizedColors.size}/2):",
                palette = activePalette,
                selectedColors = state.params.energizedColors,
                onToggle = { color ->
                    viewModel.updateParams { p ->
                        val next = if (color in p.energizedColors) {
                            p.energizedColors - color
                        } else if (p.energizedColors.size < 2) {
                            p.energizedColors + color
                        } else {
                            p.energizedColors.drop(1).toSet() + color
                        }
                        p.copy(energizedColors = next)
                    }
                },
                testTagPrefix = "wizard_energized"
            )
        }
        if (ContextualInputKind.EXTRA_MOVES_X in requiredContext) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Ambang Extra Moves (X):", style = MaterialTheme.typography.labelSmall)
                listOf(3, 4, 5, 6).forEach { x ->
                    val active = state.params.extraMoveMinMatch == x
                    Surface(
                        onClick = { viewModel.updateParams { it.copy(extraMoveMinMatch = x) } },
                        modifier = Modifier.minimumInteractiveComponentSize().height(48.dp).testTag("wizard_extra_x_$x"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = "Match $x+",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
        if (ContextualInputKind.TARGET_COLUMN in requiredContext) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val isSuperSized = ModifierId.SUPER_SIZED in state.params.activeModifiers ||
                    state.params.selectedOfficialModeId == "super_sized"
                val expectedCols = if (isSuperSized) state.calibration.superSizedGridSize.coerceIn(8, 9) else 7
                Text("Kolom Aktif:", style = MaterialTheme.typography.labelSmall)
                (0 until expectedCols).forEach { col ->
                    val active = state.params.activeTargetColumn == col
                    Surface(
                        onClick = {
                            viewModel.updateParams {
                                it.copy(activeTargetColumn = if (it.activeTargetColumn == col) null else col)
                            }
                        },
                        modifier = Modifier.minimumInteractiveComponentSize().height(48.dp).testTag("wizard_col_$col"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = "K${col + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
        if (ContextualInputKind.ROUNDS in requiredContext) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Ronde (${state.params.currentRound}/${state.params.totalRounds}):", style = MaterialTheme.typography.labelSmall)
                OutlinedButton(
                    onClick = {
                        viewModel.updateParams { p ->
                            val nextTotal = (p.totalRounds - 1).coerceIn(1, 20)
                            p.copy(totalRounds = nextTotal, currentRound = p.currentRound.coerceIn(1, nextTotal))
                        }
                    },
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier.minimumInteractiveComponentSize().height(48.dp).testTag("wizard_rounds_dec")
                ) { Text("-Total", style = MaterialTheme.typography.labelSmall) }
                OutlinedButton(
                    onClick = {
                        viewModel.updateParams { p ->
                            val nextTotal = (p.totalRounds + 1).coerceIn(1, 20)
                            p.copy(totalRounds = nextTotal, currentRound = p.currentRound.coerceIn(1, nextTotal))
                        }
                    },
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier.minimumInteractiveComponentSize().height(48.dp).testTag("wizard_rounds_inc")
                ) { Text("+Total", style = MaterialTheme.typography.labelSmall) }
                OutlinedButton(
                    onClick = {
                        viewModel.updateParams { p ->
                            p.copy(currentRound = (p.currentRound - 1).coerceIn(1, p.totalRounds))
                        }
                    },
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier.minimumInteractiveComponentSize().height(48.dp).testTag("wizard_round_curr_dec")
                ) { Text("-Ronde", style = MaterialTheme.typography.labelSmall) }
                OutlinedButton(
                    onClick = {
                        viewModel.updateParams { p ->
                            p.copy(currentRound = (p.currentRound + 1).coerceIn(1, p.totalRounds))
                        }
                    },
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier.minimumInteractiveComponentSize().height(48.dp).testTag("wizard_round_curr_inc")
                ) { Text("+Ronde", style = MaterialTheme.typography.labelSmall) }
            }
        }
        if (ContextualInputKind.KNOCKOUT_HP in requiredContext) {
            val selfHp = state.params.playerHp ?: 250
            val oppHp = state.params.opponentHp ?: 250
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("HP Anda $selfHp:", style = MaterialTheme.typography.labelSmall)
                OutlinedButton(
                    onClick = { viewModel.updateParams { it.copy(playerHp = ((it.playerHp ?: 250) - 25).coerceIn(1, 9999)) } },
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier.minimumInteractiveComponentSize().height(48.dp).testTag("wizard_hp_self_dec")
                ) { Text("-25", style = MaterialTheme.typography.labelSmall) }
                OutlinedButton(
                    onClick = { viewModel.updateParams { it.copy(playerHp = ((it.playerHp ?: 250) + 25).coerceIn(1, 9999)) } },
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier.minimumInteractiveComponentSize().height(48.dp).testTag("wizard_hp_self_inc")
                ) { Text("+25", style = MaterialTheme.typography.labelSmall) }
                Text("Lawan $oppHp:", style = MaterialTheme.typography.labelSmall)
                OutlinedButton(
                    onClick = { viewModel.updateParams { it.copy(opponentHp = ((it.opponentHp ?: 250) - 25).coerceIn(1, 9999)) } },
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier.minimumInteractiveComponentSize().height(48.dp).testTag("wizard_hp_opp_dec")
                ) { Text("-25", style = MaterialTheme.typography.labelSmall) }
                OutlinedButton(
                    onClick = { viewModel.updateParams { it.copy(opponentHp = ((it.opponentHp ?: 250) + 25).coerceIn(1, 9999)) } },
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier.minimumInteractiveComponentSize().height(48.dp).testTag("wizard_hp_opp_inc")
                ) { Text("+25", style = MaterialTheme.typography.labelSmall) }
            }
        }
        if (ContextualInputKind.COSMIC_OXYGEN in requiredContext ||
            (selectedEntry.id == "solo_quest" && state.params.soloQuestSubModeId == "cosmic_rush")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Oksigen Awal (O₂):", style = MaterialTheme.typography.labelSmall)
                listOf(20, 30, 40, 60).forEach { sec ->
                    val active = (state.params.oxygenSeconds ?: 40) == sec
                    Surface(
                        onClick = { viewModel.updateParams { it.copy(oxygenSeconds = sec) } },
                        modifier = Modifier.minimumInteractiveComponentSize().height(48.dp).testTag("wizard_o2_$sec"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = "${sec}d",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
        if (ContextualInputKind.COLUMN_MULTIPLIERS in requiredContext || ContextualInputKind.VEGAS_SPOTS in requiredContext) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = "Info Kontekstual: Nilai pengali kolom / posisi Vegas akan dibaca dari papan & HUD saat overlay berjalan.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(8.dp)
                )
            }
        }

        // Permanent Mutations expandable sub-row (always accessible for Mutation Lab / board buffs)
        TextButton(
            onClick = { showMutations = !showMutations },
            modifier = Modifier.minimumInteractiveComponentSize()
        ) {
            Text(
                text = if (showMutations) "Sembunyikan Mutasi Permanen ▲" else "Mutasi Permanen (${state.params.activeMutations.size}) ▼",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
        }
        AnimatedVisibility(visible = showMutations) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                PermanentMutation.entries.forEach { mut ->
                    val active = mut in state.params.activeMutations
                    Surface(
                        onClick = { viewModel.toggleMutation(mut) },
                        modifier = Modifier.minimumInteractiveComponentSize().height(48.dp).testTag("wizard_perm_${mut.name.lowercase()}"),
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.background,
                        border = BorderStroke(1.dp, if (active) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline)
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                            Text(mut.shortTag, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = { viewModel.jumpToWizardStep(SetupStep.MODE) },
                contentPadding = PaddingValues(horizontal = 10.dp),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .testTag("wizard_back_to_mode_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text("Mode", style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
            Button(
                onClick = { viewModel.confirmModifierStep() },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("wizard_confirm_modifier_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    "Top 3 Booster & Perk →",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ColorChoiceStrip(
    title: String,
    selectedColors: Set<PieceColor>,
    onToggle: (PieceColor) -> Unit,
    testTagPrefix: String,
    palette: List<PieceColor> = PieceColor.PALETTE_6
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
        palette.forEach { color ->
            val selected = color in selectedColors
            Surface(
                onClick = { onToggle(color) },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .height(48.dp)
                    .testTag("${testTagPrefix}_${color.name.lowercase()}"),
                shape = RoundedCornerShape(10.dp),
                color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.background,
                border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline)
            ) {
                Box(modifier = Modifier.padding(horizontal = 12.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = color.symbol,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun WizardStepPairContent(
    state: AdvisorUiState,
    selectedEntry: OfficialModeEntry,
    strategySummary: String,
    viewModel: SoloAdvisorViewModel
) {
    val top3 = state.pairResults.take(3)
    val selectedPair = state.setupWizard.selectedPair

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "Pilih satu paket untuk memberi konteks pada saran langkah. Ini tidak mengaktifkan booster atau perk di game. ‘Milikku’ membatasi saran ke inventaris yang Anda isi.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Pilih 1 dari Top 3 untuk ${selectedEntry.displayName}",
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    text = "Strategi otomatis: $strategySummary",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Surface(
                    onClick = { viewModel.setPairFilterOwned(false) },
                    modifier = Modifier.minimumInteractiveComponentSize().height(48.dp).testTag("wizard_pair_ideal"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (!state.pairFilterOwned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Box(modifier = Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                        Text(
                            "Ideal",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (!state.pairFilterOwned) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Surface(
                    onClick = { viewModel.setPairFilterOwned(true) },
                    modifier = Modifier.minimumInteractiveComponentSize().height(48.dp).testTag("wizard_pair_owned"),
                    shape = RoundedCornerShape(10.dp),
                    color = if (state.pairFilterOwned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Box(modifier = Modifier.padding(horizontal = 10.dp), contentAlignment = Alignment.Center) {
                        Text(
                            "Milikku",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (state.pairFilterOwned) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Memilih 1 paket mengunci penuh mode, modifier & loadout saat overlay hingga direset ke Otomatis.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        val shieldText = if (state.calibration.inventory.shieldActive) "Shield Aktif" else "Tanpa Shield"
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$shieldText • Stakes ${state.calibration.inventory.stakesMultiplier}×",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
            TextButton(
                onClick = { viewModel.openSheet(ActiveSheet.PAIR) },
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text("Atur Inventaris ›", style = MaterialTheme.typography.labelSmall)
            }
        }

        if (top3.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Belum ada paket yang cocok dengan filter \"Milikku\".",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Tandai booster & perk yang Anda miliki di Inventaris, atau beralih ke saran Ideal.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.setPairFilterOwned(false) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("wizard_pair_empty_ideal_button")
                        ) {
                            Text("Pakai Saran Ideal", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { viewModel.openSheet(ActiveSheet.PAIR) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("wizard_pair_empty_inventory_button")
                        ) {
                            Text("Atur Inventaris", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                    }
                }
            }
        } else {
            top3.forEachIndexed { idx, rec ->
                WizardPairOptionCard(
                    rank = idx + 1,
                    rec = rec,
                    effectiveCost = com.example.model.BoosterCatalog.effectiveChargeCost(rec.booster, state.params),
                    isSelected = selectedPair?.booster?.id == rec.booster.id &&
                        selectedPair.perk1.id == rec.perk1.id &&
                        selectedPair.perk2.id == rec.perk2.id,
                    onSelect = { viewModel.selectWizardPair(rec) }
                )
            }
        }

        OutlinedButton(
            onClick = { viewModel.jumpToWizardStep(SetupStep.MODIFIER) },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("wizard_back_to_modifier_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text("Ubah Modifier", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun WizardPairOptionCard(
    rank: Int,
    rec: PairRecommendation,
    effectiveCost: Int,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Surface(
        onClick = onSelect,
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .testTag("wizard_pair_card_$rank"),
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.background,
        border = BorderStroke(
            if (isSelected || rank == 1) 1.5.dp else 1.dp,
            when {
                isSelected -> MaterialTheme.colorScheme.primary
                rank == 1 -> MaterialTheme.colorScheme.secondary
                else -> MaterialTheme.colorScheme.outline
            }
        )
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "#$rank ${rec.booster.name} (${rec.booster.tier.shortLabel})",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "$effectiveCost energi • ${rec.booster.animationLengthSeconds}d",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Text(
                text = "2 Perk: ${rec.perk1.name} + ${rec.perk2.name}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = rec.reason,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            rec.targetHint?.let { target ->
                Text(
                    text = "Target: $target",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            rec.economyWarning?.let { warn ->
                Text(
                    text = warn,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.tertiary
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Kepercayaan: ${rec.confidenceLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = onSelect,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                    ),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(
                        text = if (isSelected) "Dipilih ✓" else "Pilih Paket #$rank",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}
