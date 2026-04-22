package mofo.com.pestscout.ui.session.recommendation

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Science
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

/**
 * Recommendation entry screen matching the backend RecommendationType enum:
 *   BIOLOGICAL_CONTROL, CHEMICAL_SPRAYS, OTHER_METHODS
 *
 * These correspond to the "Management Resources" section in Key_Features.docx:
 *   - Biological Control: Natural pest management methods
 *   - Chemical Sprays: Recommended products, rates, PHI
 *   - Other Methods: IPM practices, cultural controls
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecommendationEntryScreen(
    biologicalControl: String,
    chemicalSprays: String,
    otherMethods: String,
    onBiologicalControlChange: (String) -> Unit,
    onChemicalSpraysChange: (String) -> Unit,
    onOtherMethodsChange: (String) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recommendations") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    TextButton(onClick = onSave) {
                        Text("Save")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                "Add your recommendations for this scouting session.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            RecommendationField(
                label = "Biological Control",
                hint = "Natural pest management methods (e.g., predatory mites, parasitic wasps)",
                icon = Icons.Default.Biotech,
                value = biologicalControl,
                onValueChange = onBiologicalControlChange
            )

            RecommendationField(
                label = "Chemical Sprays",
                hint = "Recommended products, application rates, PHI",
                icon = Icons.Default.Science,
                value = chemicalSprays,
                onValueChange = onChemicalSpraysChange
            )

            RecommendationField(
                label = "Other Methods",
                hint = "IPM practices, cultural controls, environmental adjustments",
                icon = Icons.Default.MoreHoriz,
                value = otherMethods,
                onValueChange = onOtherMethodsChange
            )
        }
    }
}

@Composable
private fun RecommendationField(
    label: String,
    hint: String,
    icon: ImageVector,
    value: String,
    onValueChange: (String) -> Unit
) {
    Column {
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.titleSmall)
        }

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(hint, style = MaterialTheme.typography.bodySmall) },
            minLines = 3,
            maxLines = 6,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
