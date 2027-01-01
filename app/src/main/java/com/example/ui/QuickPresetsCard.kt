package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.BoosterCatalog
import com.example.model.OfficialModeCatalog
import com.example.model.QuickPreset

/**
 * Compact 1-tap quick preset strip for favorite Mode + Booster + Perk combinations.
 * Stored locally in CalibrationSnapshot (zero network, zero DB).
 */
@Composable
fun QuickPresetsCard(
    presets: List<QuickPreset>,
    activeModeId: String?,
    activeBoosterId: String?,
    activePerkIds: Pair<String?, String?>? = null,
    activeModifiers: Set<com.example.model.ModifierId> = emptySet(),
    activeGridDim: Int = 7,
    activeHotColor: com.example.model.PieceColor? = null,
    activeMutationVariant: com.example.model.MutationLabVariant = com.example.model.MutationLabVariant.SOLO,
    activeSoloQuestSubModeId: String? = null,
    onApplyPreset: (QuickPreset) -> Unit,
    onSaveCurrentPreset: (String) -> Unit,
    onDeletePreset: (String) -> Unit
) {
    var showSaveDialog by remember { mutableStateOf(false) }
    var manageMode by remember { mutableStateOf(false) }
    var presetName by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Preset Cepat",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (presets.isNotEmpty()) {
                        TextButton(
                            onClick = { manageMode = !manageMode },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("quick_presets_manage_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(if (manageMode) "Selesai" else "Atur", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    TextButton(
                        onClick = {
                            presetName = ""
                            showSaveDialog = true
                        },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("quick_presets_save_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Simpan", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            if (presets.isEmpty()) {
                Text(
                    text = "Belum ada preset. Tekan Simpan untuk menyimpan kombinasi mode, booster, dan perk aktif.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    presets.forEach { preset ->
                        val perksMatch = (preset.perk1Id == null && preset.perk2Id == null) ||
                            (activePerkIds?.first == preset.perk1Id && activePerkIds?.second == preset.perk2Id)
                        val isMatch = activeModeId == preset.officialModeId &&
                            (preset.boosterId == null || preset.boosterId == activeBoosterId) &&
                            perksMatch &&
                            preset.modifiers == activeModifiers &&
                            preset.gridDim == activeGridDim &&
                            preset.hotColor == activeHotColor &&
                            preset.mutationLabVariant == activeMutationVariant &&
                            preset.soloQuestSubModeId == activeSoloQuestSubModeId
                        val modeName = OfficialModeCatalog.findById(preset.officialModeId)?.displayName
                        val boosterShort = preset.boosterId?.let { BoosterCatalog.findById(it)?.shortName }
                        val subLabel = buildString {
                            if (boosterShort != null) append(boosterShort)
                            else if (modeName != null && modeName != preset.label) append(modeName)
                            if (preset.gridDim > 7) {
                                if (isNotEmpty()) append(" • ")
                                append("${preset.gridDim}×${preset.gridDim}")
                            }
                        }

                        Surface(
                            onClick = {
                                if (!manageMode) onApplyPreset(preset)
                            },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("quick_preset_${preset.id}"),
                            shape = RoundedCornerShape(12.dp),
                            color = if (isMatch) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            border = BorderStroke(
                                1.dp,
                                if (isMatch) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    start = 12.dp,
                                    end = if (manageMode) 2.dp else 12.dp
                                ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(verticalArrangement = Arrangement.Center) {
                                    Text(
                                        text = preset.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isMatch) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (subLabel.isNotEmpty()) {
                                        Text(
                                            text = subLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                if (manageMode) {
                                    IconButton(
                                        onClick = { onDeletePreset(preset.id) },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("delete_preset_${preset.id}")
                                            .semantics { contentDescription = "Hapus preset ${preset.label}" }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Close,
                                            contentDescription = "Hapus",
                                            tint = MaterialTheme.colorScheme.tertiary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Simpan Preset Cepat", style = MaterialTheme.typography.titleMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Menyimpan mode, ukuran grid, booster, dan perk yang sedang dipilih.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val duplicateExists = presets.any {
                        it.label.equals(presetName.trim(), ignoreCase = true)
                    }
                    OutlinedTextField(
                        value = presetName,
                        onValueChange = { presetName = it.take(28) },
                        singleLine = true,
                        label = { Text("Nama preset") },
                        placeholder = { Text("Mis. Rally Doctor Color") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("quick_preset_name_input")
                    )
                    if (duplicateExists) {
                        Text(
                            text = "Nama sudah ada — menyimpan akan memperbarui preset tersebut.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            },
            confirmButton = {
                val duplicateExists = presets.any {
                    it.label.equals(presetName.trim(), ignoreCase = true)
                }
                Button(
                    onClick = {
                        val trimmed = presetName.trim()
                        if (trimmed.isNotEmpty()) {
                            onSaveCurrentPreset(trimmed)
                            showSaveDialog = false
                        }
                    },
                    enabled = presetName.trim().isNotEmpty(),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("quick_preset_confirm_save")
                ) {
                    Text(if (duplicateExists) "Perbarui" else "Simpan")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showSaveDialog = false },
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Batal")
                }
            }
        )
    }
}
