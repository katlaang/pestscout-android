package mofo.com.pestscout.ui.analytics

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import mofo.com.pestscout.data.remote.dto.*
import mofo.com.pestscout.data.repository.AnalyticsRepository
import mofo.com.pestscout.util.Resource
import javax.inject.Inject

data class TrendsState(
    val isLoading: Boolean = false,
    val weeklyPestTrends: List<WeeklyPestTrendDto> = emptyList(),
    val severityTrend: List<SeverityTrendPointDto> = emptyList(),
    val pestDistribution: List<PestDistributionItemDto> = emptyList(),
    val diseaseDistribution: List<DiseaseDistributionItemDto> = emptyList(),
    val error: String? = null
)

@HiltViewModel
class TrendsViewModel @Inject constructor(
    private val analyticsRepository: AnalyticsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(TrendsState())
    val state = _state.asStateFlow()

    fun loadTrends(farmId: String) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)

            // Load all analytics data in parallel
            val weeklyResult = analyticsRepository.getWeeklyPestTrends(farmId)
            val severityResult = analyticsRepository.getSeverityTrend(farmId)
            val fullDashResult = analyticsRepository.getFullDashboard(farmId)

            _state.value = _state.value.copy(
                isLoading = false,
                weeklyPestTrends = (weeklyResult as? Resource.Success)?.data ?: emptyList(),
                severityTrend = (severityResult as? Resource.Success)?.data ?: emptyList(),
                pestDistribution = (fullDashResult as? Resource.Success)?.data?.pestDistribution ?: emptyList(),
                diseaseDistribution = (fullDashResult as? Resource.Success)?.data?.diseaseDistribution ?: emptyList(),
                error = (weeklyResult as? Resource.Error)?.message
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrendsScreen(
    farmId: String,
    onBack: () -> Unit,
    viewModel: TrendsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(farmId) { viewModel.loadTrends(farmId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Analytics & Trends") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
                }
            )
        }
    ) { padding ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            return@Scaffold
        }

        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            state.error?.let {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Text(it, modifier = Modifier.padding(16.dp))
                }
            }

            // ── Weekly Pest Trends ──
            if (state.weeklyPestTrends.isNotEmpty()) {
                Text("Weekly Pest Trends", style = MaterialTheme.typography.titleMedium)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp).horizontalScroll(rememberScrollState())) {
                        // Header row
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Week", modifier = Modifier.width(80.dp), style = MaterialTheme.typography.labelSmall)
                            listOf("Thrips", "R.Spider", "Whitefly", "M.Bugs", "Caterpillar", "FCM", "Other").forEach {
                                Text(it, modifier = Modifier.width(64.dp), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        state.weeklyPestTrends.forEach { trend ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    trend.week,
                                    modifier = Modifier.width(80.dp),
                                    style = MaterialTheme.typography.bodySmall
                                )
                                listOf(
                                    trend.thrips, trend.redSpider, trend.whiteflies, trend.mealybugs,
                                    trend.caterpillars, trend.fcm, trend.otherPests
                                ).forEach { count ->
                                    val bgColor = when {
                                        count == 0 -> Color(0xFF2ECC71)
                                        count <= 5 -> Color(0xFFF1C40F)
                                        count <= 10 -> Color(0xFFE67E22)
                                        count <= 20 -> Color(0xFFE74C3C)
                                        else -> Color(0xFF7F0000)
                                    }
                                    Surface(
                                        color = bgColor,
                                        shape = MaterialTheme.shapes.small,
                                        modifier = Modifier.width(64.dp)
                                    ) {
                                        Text(
                                            "$count", modifier = Modifier.padding(4.dp),
                                            style = MaterialTheme.typography.bodySmall, color = Color.White
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                        }
                    }
                }
            }

            // ── Severity Trend ──
            if (state.severityTrend.isNotEmpty()) {
                Text("Severity Distribution by Week", style = MaterialTheme.typography.titleMedium)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        state.severityTrend.forEach { point ->
                            val total = point.zero + point.low + point.medium + point.high + point.critical
                            Text(point.week, style = MaterialTheme.typography.labelSmall)
                            if (total > 0) {
                                Row(modifier = Modifier.fillMaxWidth().height(24.dp)) {
                                    val fractions = listOf(
                                        point.zero to Color(0xFF2ECC71),
                                        point.low to Color(0xFFF1C40F),
                                        point.medium to Color(0xFFE67E22),
                                        point.high to Color(0xFFE74C3C),
                                        point.critical to Color(0xFF7F0000)
                                    )
                                    fractions.forEach { (count, color) ->
                                        if (count > 0) {
                                            Surface(
                                                color = color,
                                                modifier = Modifier.weight(count.toFloat()).fillMaxHeight()
                                            ) {}
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                        // Legend
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            listOf(
                                "Zero" to Color(0xFF2ECC71), "Low" to Color(0xFFF1C40F),
                                "Med" to Color(0xFFE67E22), "High" to Color(0xFFE74C3C),
                                "Crit" to Color(0xFF7F0000)
                            ).forEach { (label, color) ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        color = color,
                                        modifier = Modifier.size(12.dp),
                                        shape = MaterialTheme.shapes.small
                                    ) {}
                                    Spacer(Modifier.width(4.dp))
                                    Text(label, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }

            // ── Pest Distribution ──
            if (state.pestDistribution.isNotEmpty()) {
                Text("Pest Distribution", style = MaterialTheme.typography.titleMedium)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.pestDistribution.forEach { item ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(item.name, style = MaterialTheme.typography.bodyMedium)
                                Text("${item.count} (${item.percentage}%)", style = MaterialTheme.typography.bodySmall)
                            }
                            LinearProgressIndicator(
                                progress = { (item.percentage / 100.0).toFloat() },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            // ── Disease Distribution ──
            if (state.diseaseDistribution.isNotEmpty()) {
                Text("Disease Distribution", style = MaterialTheme.typography.titleMedium)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.diseaseDistribution.forEach { item ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(item.name, style = MaterialTheme.typography.bodyMedium)
                                Text("${item.count} (${item.percentage}%)", style = MaterialTheme.typography.bodySmall)
                            }
                            LinearProgressIndicator(
                                progress = { (item.percentage / 100.0).toFloat() },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            if (state.weeklyPestTrends.isEmpty() && state.severityTrend.isEmpty()) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.TrendingUp, contentDescription = null, modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("No trend data available yet", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "Complete scouting sessions to see trends", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
