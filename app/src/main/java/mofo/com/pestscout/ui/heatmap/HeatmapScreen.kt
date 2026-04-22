package mofo.com.pestscout.ui.heatmap

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import mofo.com.pestscout.data.remote.dto.HeatmapCellDto
import mofo.com.pestscout.data.remote.dto.HeatmapSectionDto
import mofo.com.pestscout.ui.common.theme.severityColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeatmapScreen(
    farmId: String,
    onBack: () -> Unit,
    viewModel: HeatmapViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(farmId) { viewModel.loadHeatmap(farmId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Heat Map") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Week navigator
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.previousWeek() }) {
                    Icon(Icons.Default.ChevronLeft, "Previous week")
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "Week ${uiState.week}",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        "${uiState.year}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    uiState.farmName?.let {
                        Text(it, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                IconButton(onClick = { viewModel.nextWeek() }) {
                    Icon(Icons.Default.ChevronRight, "Next week")
                }
            }

            when {
                uiState.isLoading -> {
                    Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                uiState.errorMessage != null -> {
                    Text(
                        uiState.errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                else -> {
                    // Severity legend
                    SeverityLegend()

                    Spacer(Modifier.height(16.dp))

                    // Section heatmaps
                    if (uiState.sections.isEmpty()) {
                        Text(
                            "No observation data for this week.",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        uiState.sections.forEach { section ->
                            SectionHeatmap(section)
                            Spacer(Modifier.height(16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SeverityLegend() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        LegendItem("Zero", Color(0xFF2ECC71))
        LegendItem("Low", Color(0xFFF1C40F))
        LegendItem("Mod", Color(0xFFE67E22))
        LegendItem("High", Color(0xFFE74C3C))
        LegendItem("V.High", Color(0xFFC0392B))
        LegendItem("Emrg", Color(0xFF7F0000))
    }
}

@Composable
private fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .background(color, MaterialTheme.shapes.extraSmall)
        )
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, fontSize = 10.sp)
    }
}

@Composable
private fun SectionHeatmap(section: HeatmapSectionDto) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                section.targetName,
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            if (section.cells.isEmpty()) {
                Text(
                    "No data",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                return@Column
            }

            // Build the grid: rows = bayCount, cols = benchesPerBay
            val maxBay = section.cells.maxOfOrNull { it.bayIndex } ?: 0
            val maxBench = section.cells.maxOfOrNull { it.benchIndex } ?: 0
            val cellMap = section.cells.associateBy { "${it.bayIndex}:${it.benchIndex}" }

            // Column headers
            Row {
                Box(Modifier.width(40.dp)) // Bay label column
                for (bench in 1..maxBench) {
                    Box(
                        modifier = Modifier.size(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("B$bench", fontSize = 9.sp)
                    }
                }
            }

            // Grid rows
            for (bay in 1..maxBay) {
                Row {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${('A' + bay - 1)}", fontSize = 11.sp)
                    }

                    for (bench in 1..maxBench) {
                        val cell = cellMap["$bay:$bench"]
                        HeatmapCell(cell)
                    }
                }
            }
        }
    }
}

@Composable
private fun HeatmapCell(cell: HeatmapCellDto?) {
    val bgColor = if (cell != null) {
        severityColor(cell.severityLevel).copy(alpha = 0.7f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    }

    Box(
        modifier = Modifier
            .size(40.dp)
            .background(bgColor)
            .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant),
        contentAlignment = Alignment.Center
    ) {
        if (cell != null && cell.totalCount > 0) {
            Text(
                cell.totalCount.toString(),
                fontSize = 10.sp,
                color = if (cell.totalCount > 10) Color.White else Color.Black,
                textAlign = TextAlign.Center
            )
        }
    }
}
