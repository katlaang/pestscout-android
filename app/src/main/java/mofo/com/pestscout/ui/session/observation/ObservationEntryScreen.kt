package mofo.com.pestscout.ui.session.observation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import mofo.com.pestscout.ui.common.theme.severityColorFromCount
import mofo.com.pestscout.util.SpeciesCatalog

/**
 * The observation entry screen mirrors the paper scouting sheet (Scouting_Report.xlsx):
 *
 *  Bay ID | Bed ID | Red Spider | Thrips | Whiteflies | M/bugs | FCM | ... | Diseases... | Remarks
 *  A      | 1      | [count]    | ...
 *         | 2      |            | ...
 *  B      | 3      | ...
 *
 * Scouts tap a cell in the grid to enter a pest/disease count for that bay+bed+species combination.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ObservationEntryScreen(
    sessionId: String,
    targetId: String,
    onBack: () -> Unit,
    viewModel: ObservationEntryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(sessionId, targetId) {
        viewModel.loadSession(sessionId, targetId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Record Observations") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    if (uiState.pendingCount > 0) {
                        Badge(containerColor = MaterialTheme.colorScheme.error) {
                            Text("${uiState.pendingCount}")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Session header info
            if (uiState.sessionDate != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        Column {
                            Text("Date", style = MaterialTheme.typography.labelSmall)
                            Text(uiState.sessionDate!!, style = MaterialTheme.typography.bodyMedium)
                        }
                        uiState.targetName?.let {
                            Column {
                                Text("Section", style = MaterialTheme.typography.labelSmall)
                                Text(it, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        uiState.crop?.let {
                            Column {
                                Text("Crop", style = MaterialTheme.typography.labelSmall)
                                Text(it, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }

            // Category tabs
            TabRow(
                selectedTabIndex = uiState.selectedCategoryIndex
            ) {
                listOf("Pests", "Diseases", "Beneficial").forEachIndexed { index, title ->
                    Tab(
                        selected = uiState.selectedCategoryIndex == index,
                        onClick = { viewModel.selectCategory(index) },
                        text = { Text(title, fontSize = 13.sp) }
                    )
                }
            }

            // Scouting grid — horizontally scrollable table
            val species = when (uiState.selectedCategoryIndex) {
                0 -> SpeciesCatalog.pests
                1 -> SpeciesCatalog.diseases
                else -> SpeciesCatalog.beneficials
            }

            if (uiState.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                val scrollState = rememberScrollState()

                // Column headers
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(scrollState)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .padding(vertical = 8.dp)
                ) {
                    // Fixed columns
                    HeaderCell("Bay", width = 50)
                    HeaderCell("Bed", width = 50)

                    // Species columns
                    species.forEach { entry ->
                        HeaderCell(
                            text = entry.displayName.take(10),
                            width = 72
                        )
                    }

                    HeaderCell("Notes", width = 100)
                }

                // Grid rows
                LazyColumn(modifier = Modifier.horizontalScroll(scrollState)) {
                    items(uiState.gridRows) { row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            // Bay label (shown only for first bed in bay)
                            DataCell(
                                text = row.bayLabel ?: "",
                                width = 50,
                                bold = true
                            )

                            // Bed label
                            DataCell(text = row.bedLabel, width = 50)

                            // Species count cells — tappable
                            species.forEach { speciesEntry ->
                                val cellKey = "${row.bayIndex}:${row.bedIndex}:${speciesEntry.code}"
                                val currentCount = uiState.cellValues[cellKey]

                                CountCell(
                                    count = currentCount,
                                    width = 72,
                                    onClick = {
                                        viewModel.openCountDialog(
                                            bayIndex = row.bayIndex,
                                            bayTag = row.bayLabel ?: "Bay-${row.bayIndex}",
                                            benchIndex = row.bedIndex,
                                            benchTag = row.bedLabel,
                                            speciesCode = speciesEntry.code,
                                            speciesName = speciesEntry.displayName,
                                            currentCount = currentCount
                                        )
                                    }
                                )
                            }

                            // Notes cell
                            DataCell(
                                text = uiState.rowNotes["${row.bayIndex}:${row.bedIndex}"] ?: "",
                                width = 100
                            )
                        }
                    }
                }
            }
        }
    }

    // Count entry dialog
    if (uiState.dialogState != null) {
        CountEntryDialog(
            state = uiState.dialogState!!,
            onCountChange = viewModel::onDialogCountChange,
            onNotesChange = viewModel::onDialogNotesChange,
            onConfirm = viewModel::confirmCount,
            onDismiss = viewModel::dismissDialog
        )
    }
}

@Composable
private fun HeaderCell(text: String, width: Int) {
    Box(
        modifier = Modifier
            .width(width.dp)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DataCell(text: String, width: Int, bold: Boolean = false) {
    Box(
        modifier = Modifier
            .width(width.dp)
            .heightIn(min = 44.dp)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = if (bold) MaterialTheme.typography.labelMedium
            else MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CountCell(count: Int?, width: Int, onClick: () -> Unit) {
    val bgColor = if (count != null && count > 0) {
        severityColorFromCount(count).copy(alpha = 0.2f)
    } else {
        Color.Transparent
    }

    Box(
        modifier = Modifier
            .width(width.dp)
            .heightIn(min = 44.dp)
            .background(bgColor)
            .border(0.25.dp, MaterialTheme.colorScheme.outlineVariant)
            .clickable(onClick = onClick)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = count?.toString() ?: "",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = if (count != null && count > 10) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun CountEntryDialog(
    state: CountDialogState,
    onCountChange: (String) -> Unit,
    onNotesChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(state.speciesName, style = MaterialTheme.typography.titleMedium)
                Text(
                    "Bay ${state.bayTag} / Bed ${state.benchTag}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = state.countText,
                    onValueChange = onCountChange,
                    label = { Text("Count") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = state.notes,
                    onValueChange = onNotesChange,
                    label = { Text("Notes (optional)") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
