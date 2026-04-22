package mofo.com.pestscout.util

/**
 * Mirrors the backend SpeciesCode enum so the mobile app can render
 * the same pest/disease/beneficial catalog without a network call.
 */
data class SpeciesEntry(
    val code: String,
    val displayName: String,
    val category: ObservationCategory
)

enum class ObservationCategory {
    PEST, DISEASE, BENEFICIAL
}

object SpeciesCatalog {

    val pests = listOf(
        SpeciesEntry("THRIPS", "Thrips", ObservationCategory.PEST),
        SpeciesEntry("RED_SPIDER_MITE", "Red spider mite", ObservationCategory.PEST),
        SpeciesEntry("WHITEFLIES", "Whiteflies", ObservationCategory.PEST),
        SpeciesEntry("MEALYBUGS", "Mealybugs", ObservationCategory.PEST),
        SpeciesEntry("CATERPILLARS", "Caterpillars", ObservationCategory.PEST),
        SpeciesEntry("FALSE_CODLING_MOTH", "False codling moth", ObservationCategory.PEST),
        SpeciesEntry("PEST_OTHER", "Other pest", ObservationCategory.PEST),
    )

    val diseases = listOf(
        SpeciesEntry("DOWNY_MILDEW", "Downy mildew", ObservationCategory.DISEASE),
        SpeciesEntry("POWDERY_MILDEW", "Powdery mildew", ObservationCategory.DISEASE),
        SpeciesEntry("BOTRYTIS", "Botrytis", ObservationCategory.DISEASE),
        SpeciesEntry("VERTICILLIUM", "Verticillium", ObservationCategory.DISEASE),
        SpeciesEntry("BACTERIAL_WILT", "Bacterial wilt", ObservationCategory.DISEASE),
        SpeciesEntry("DISEASE_OTHER", "Other disease", ObservationCategory.DISEASE),
    )

    val beneficials = listOf(
        SpeciesEntry("BENEFICIAL_PP", "PP", ObservationCategory.BENEFICIAL),
        SpeciesEntry("BENEFICIAL_OTHER", "Other beneficial", ObservationCategory.BENEFICIAL),
    )

    val all = pests + diseases + beneficials

    fun findByCode(code: String): SpeciesEntry? = all.find { it.code == code }

    fun byCategory(category: ObservationCategory): List<SpeciesEntry> = all.filter { it.category == category }
}

/**
 * Severity level mapping — matches SeverityLevel.java on the backend.
 */
data class SeverityLevel(
    val name: String,
    val minInclusive: Int,
    val maxInclusive: Int,
    val colorHex: String
)

object SeverityLevels {
    val levels = listOf(
        SeverityLevel("ZERO", 0, 0, "#2ecc71"),
        SeverityLevel("LOW", 1, 5, "#f1c40f"),
        SeverityLevel("MODERATE", 6, 10, "#e67e22"),
        SeverityLevel("HIGH", 11, 20, "#e74c3c"),
        SeverityLevel("VERY_HIGH", 21, 30, "#c0392b"),
        SeverityLevel("EMERGENCY", 31, Int.MAX_VALUE, "#7f0000"),
    )

    fun fromCount(count: Int): SeverityLevel =
        levels.firstOrNull { count in it.minInclusive..it.maxInclusive } ?: levels.last()
}
