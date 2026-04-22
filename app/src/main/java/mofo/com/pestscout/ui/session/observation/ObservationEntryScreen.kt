package mofo.com.pestscout.ui.session.observation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Badge
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.platform.LocalFocusManager
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import mofo.com.pestscout.ui.common.theme.severityColorFromCount
import mofo.com.pestscout.util.SpeciesCatalog

private val PestHeaderColor = Color(0xFFC8E6C9)
private val BeneficialHeaderColor = Color(0xFFFFF9C4)
private val DiseaseHeaderColor = Color(0xFFFFCDD2)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ObservationEntryScreen(
    sessionId: String,
    targetId: String,
    onPhotoCapture: (sessionId: String, targetId: String, bayIndex: Int, benchIndex: Int, spotIndex: Int) -> Unit,
    onBack: () -> Unit,
    viewModel: ObservationEntryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()
    val focusManager = LocalFocusManager.current
    val coroutineScope = rememberCoroutineScope()
    var activeCellKey by rememberSaveable { mutableStateOf<String?>(null) }
    val pests = SpeciesCatalog.pests
    val beneficials = SpeciesCatalog.beneficials
    val diseases = SpeciesCatalog.diseases
    val allSpecies = pests + beneficials + diseases

    LaunchedEffect(sessionId, targetId) {
        viewModel.loadSession(sessionId, targetId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(uiState.sectionName ?: "Section observations")
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (uiState.pendingCount > 0) {
                        Badge(containerColor = MaterialTheme.colorScheme.error) {
                            Text(uiState.pendingCount.toString())
                        }
                    }
                    TextButton(onClick = onBack) {
                        Text("Done")
                    }
                }
            )
        }
    ) { padding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                uiState.sectionSize?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "Tap a value to type. Counts auto-save. Remarks are on the far right.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                uiState.errorMessage?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            if (uiState.gridRows.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No section layout is available for this session.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                return@Scaffold
            }

            val colWidth = 80
            val bayColWidth = 72
            val benchColWidth = 64
            val remarksColWidth = 176
            val tableWidth = bayColWidth + benchColWidth + (colWidth * allSpecies.size) + remarksColWidth

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .horizontalScroll(scrollState, enabled = false)
                    .draggable(
                        orientation = Orientation.Horizontal,
                        state = rememberDraggableState { delta ->
                            scrollState.dispatchRawDelta(-delta)
                        },
                        onDragStarted = {
                            focusManager.clearFocus(force = true)
                            activeCellKey = null
                        }
                    )
            ) {
                Column(
                    modifier = Modifier
                        .width(tableWidth.dp)
                        .fillMaxHeight()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                    ) {
                        Spacer(modifier = Modifier.width((bayColWidth + benchColWidth).dp))

                        Box(
                            modifier = Modifier
                                .width((colWidth * pests.size).dp)
                                .background(PestHeaderColor)
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "PEST",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width((colWidth * beneficials.size).dp)
                                .background(BeneficialHeaderColor)
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "BENEFICIAL",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFF57F17)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width((colWidth * diseases.size).dp)
                                .background(DiseaseHeaderColor)
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "DISEASE",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFC62828)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .width(remarksColWidth.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "REMARKS",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(vertical = 4.dp)
                    ) {
                        HeaderCell("BAY", bayColWidth)
                        HeaderCell("BED", benchColWidth)

                        pests.forEach { entry ->
                            SpeciesHeaderCell(
                                name = entry.displayName,
                                width = colWidth,
                                background = PestHeaderColor.copy(alpha = 0.3f)
                            )
                        }

                        beneficials.forEach { entry ->
                            SpeciesHeaderCell(
                                name = entry.displayName,
                                width = colWidth,
                                background = BeneficialHeaderColor.copy(alpha = 0.3f)
                            )
                        }

                        diseases.forEach { entry ->
                            SpeciesHeaderCell(
                                name = entry.displayName,
                                width = colWidth,
                                background = DiseaseHeaderColor.copy(alpha = 0.3f)
                            )
                        }

                        HeaderCell("", remarksColWidth)
                    }

                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(uiState.gridRows) { row ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(bayColWidth.dp)
                                        .heightIn(min = 44.dp)
                                        .padding(4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (row.showBayLabel) {
                                        Text(
                                            text = row.bayTag,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .width(benchColWidth.dp)
                                        .heightIn(min = 44.dp)
                                        .padding(4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = row.benchTag,
                                        style = MaterialTheme.typography.bodySmall,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        fontSize = 11.sp
                                    )
                                }

                                allSpecies.forEach { speciesEntry ->
                                    val cellKey = "${row.bayIndex}:${row.benchIndex}:${speciesEntry.code}"
                                    EditableCountCell(
                                        text = uiState.cellTexts[cellKey].orEmpty(),
                                        count = uiState.cellValues[cellKey],
                                        width = colWidth,
                                        isEditing = activeCellKey == cellKey,
                                        onActivate = {
                                            activeCellKey = cellKey
                                        },
                                        onTextChange = { value ->
                                            viewModel.onCellTextChange(
                                                bayIndex = row.bayIndex,
                                                bayTag = row.bayTag,
                                                benchIndex = row.benchIndex,
                                                benchTag = row.benchTag,
                                                speciesCode = speciesEntry.code,
                                                text = value
                                            )
                                        },
                                        onCommit = {
                                            viewModel.commitCellValue(
                                                bayIndex = row.bayIndex,
                                                bayTag = row.bayTag,
                                                benchIndex = row.benchIndex,
                                                benchTag = row.benchTag,
                                                speciesCode = speciesEntry.code
                                            )
                                            activeCellKey = null
                                        }
                                    )
                                }

                                val rowKey = "${row.bayIndex}:${row.benchIndex}"
                                val remarkEditorKey = "remark:$rowKey"
                                EditableRemarkCell(
                                    text = uiState.rowRemarks[rowKey].orEmpty(),
                                    width = remarksColWidth,
                                    isEditing = activeCellKey == remarkEditorKey,
                                    onActivate = {
                                        activeCellKey = remarkEditorKey
                                    },
                                    onTextChange = { value ->
                                        viewModel.onRowRemarkChange(
                                            bayIndex = row.bayIndex,
                                            benchIndex = row.benchIndex,
                                            text = value,
                                            defaultSpeciesCode = allSpecies.first().code
                                        )
                                    },
                                    onCommit = {
                                        viewModel.commitRowRemark(
                                            bayIndex = row.bayIndex,
                                            bayTag = row.bayTag,
                                            benchIndex = row.benchIndex,
                                            benchTag = row.benchTag,
                                            defaultSpeciesCode = allSpecies.first().code
                                        )
                                        activeCellKey = null
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (scrollState.maxValue > 0) {
                Slider(
                    value = scrollState.value.toFloat(),
                    onValueChange = { value ->
                        focusManager.clearFocus(force = true)
                        activeCellKey = null
                        coroutineScope.launch {
                            scrollState.scrollTo(value.roundToInt())
                        }
                    },
                    valueRange = 0f..scrollState.maxValue.toFloat(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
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
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SpeciesHeaderCell(name: String, width: Int, background: Color) {
    Box(
        modifier = Modifier
            .width(width.dp)
            .background(background)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelSmall,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            fontSize = 10.sp
        )
    }
}

@Composable
private fun EditableCountCell(
    text: String,
    count: Int?,
    width: Int,
    isEditing: Boolean,
    onActivate: () -> Unit,
    onTextChange: (String) -> Unit,
    onCommit: () -> Unit
) {
    val background = if (count != null && count > 0) {
        severityColorFromCount(count)
    } else {
        Color.Transparent
    }

    val textColor = when {
        count == null || count <= 0 -> MaterialTheme.colorScheme.onSurface
        count >= 6 -> Color.White
        else -> Color.Black
    }

    Box(
        modifier = Modifier
            .width(width.dp)
            .heightIn(min = 44.dp)
            .background(background)
            .border(0.25.dp, MaterialTheme.colorScheme.outlineVariant)
            .padding(horizontal = 4.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        if (isEditing) {
            val focusRequester = remember { FocusRequester() }

            LaunchedEffect(isEditing) {
                if (isEditing) {
                    focusRequester.requestFocus()
                }
            }

            BasicTextField(
                value = text,
                onValueChange = onTextChange,
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = { onCommit() }
                ),
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = if (count != null && count > 0) FontWeight.Bold else FontWeight.Normal,
                    textAlign = TextAlign.Center,
                    color = textColor
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .onFocusChanged {
                        if (!it.isFocused) {
                            onCommit()
                        }
                    },
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        innerTextField()
                    }
                }
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onActivate)
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (count != null && count > 0) FontWeight.Bold else FontWeight.Normal,
                    textAlign = TextAlign.Center,
                    color = textColor
                )
            }
        }
    }
}

@Composable
private fun EditableRemarkCell(
    text: String,
    width: Int,
    isEditing: Boolean,
    onActivate: () -> Unit,
    onTextChange: (String) -> Unit,
    onCommit: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(width.dp)
            .heightIn(min = 56.dp)
            .border(0.25.dp, MaterialTheme.colorScheme.outlineVariant)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        if (isEditing) {
            val focusRequester = remember { FocusRequester() }

            LaunchedEffect(isEditing) {
                if (isEditing) {
                    focusRequester.requestFocus()
                }
            }

            BasicTextField(
                value = text,
                onValueChange = onTextChange,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onCommit() }),
                textStyle = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .onFocusChanged {
                        if (!it.isFocused) {
                            onCommit()
                        }
                    },
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(2.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        innerTextField()
                    }
                }
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onActivate)
                    .padding(2.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (text.isBlank()) {
                    Text(
                        text = "Add remarks",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Click to edit",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
