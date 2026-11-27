package com.hairline.tracker.data

enum class ScaleType(val label: String, val subtitle: String) {
    NORWOOD("Norwood", "Male Pattern (1–7)"),
    LUDWIG("Ludwig", "Female Pattern (I–III)")
}

data class ScaleStageInfo(
    val id: String,
    val scaleType: ScaleType,
    val numberLabel: String,
    val title: String,
    val clinicalSummary: String,
    val trackingFocus: String
)

data class ScaleRecord(
    val stageId: String,
    val dateKey: String,
    val note: String = ""
)

object HairLossScales {

    val norwoodStages: List<ScaleStageInfo> = listOf(
        ScaleStageInfo(
            id = "NW_1",
            scaleType = ScaleType.NORWOOD,
            numberLabel = "Stage 1",
            title = "No Significant Loss",
            clinicalSummary = "Full hairline with minimal or no recession at the temples.",
            trackingFocus = "Capture baseline Front & Temple photos every 6 months or if shedding increases."
        ),
        ScaleStageInfo(
            id = "NW_2",
            scaleType = ScaleType.NORWOOD,
            numberLabel = "Stage 2",
            title = "Mature / Mild Temple Recession",
            clinicalSummary = "Slight, symmetrical triangular recession at the frontotemporal corners.",
            trackingFocus = "Focus on Left & Right Temple + Front Hairline angles twice a week."
        ),
        ScaleStageInfo(
            id = "NW_3",
            scaleType = ScaleType.NORWOOD,
            numberLabel = "Stage 3",
            title = "Distinct M-Shaped Hairline",
            clinicalSummary = "Deeper, clearly visible temple recession forming an M, U, or V shape.",
            trackingFocus = "Track Front Hairline & Temples closely; check Crown for early vertex thinning."
        ),
        ScaleStageInfo(
            id = "NW_4",
            scaleType = ScaleType.NORWOOD,
            numberLabel = "Stage 4",
            title = "Frontal + Crown Thinning",
            clinicalSummary = "Deeper frontal recession paired with a thinning crown, separated by a solid mid-scalp band.",
            trackingFocus = "Track Front, Temples, and Crown consistently to monitor both zones."
        ),
        ScaleStageInfo(
            id = "NW_5",
            scaleType = ScaleType.NORWOOD,
            numberLabel = "Stage 5",
            title = "Narrowing Mid-Scalp Bridge",
            clinicalSummary = "Frontal and crown thinning areas enlarge; the hair bridge between them becomes thin and narrow.",
            trackingFocus = "Use Top View + Crown + Front angles to monitor bridge density."
        ),
        ScaleStageInfo(
            id = "NW_6",
            scaleType = ScaleType.NORWOOD,
            numberLabel = "Stage 6",
            title = "Merged Frontal & Crown Zone",
            clinicalSummary = "The mid-scalp bridge is lost; frontal and crown thinning merge into one continuous region.",
            trackingFocus = "Focus on Top View & Crown to track miniaturized hair and overall coverage."
        ),
        ScaleStageInfo(
            id = "NW_7",
            scaleType = ScaleType.NORWOOD,
            numberLabel = "Stage 7",
            title = "Horseshoe Band Remaining",
            clinicalSummary = "Advanced pattern loss leaving a horseshoe-shaped band of hair around the sides and back.",
            trackingFocus = "Track Top View & Crown for any stabilization or fine vellus regrowth."
        )
    )

    val ludwigStages: List<ScaleStageInfo> = listOf(
        ScaleStageInfo(
            id = "LW_1",
            scaleType = ScaleType.LUDWIG,
            numberLabel = "Stage I",
            title = "Mild Central Part Widening",
            clinicalSummary = "Early thinning along the central part; the frontal hairline is typically preserved.",
            trackingFocus = "Capture Top View along your natural part twice a week in consistent lighting."
        ),
        ScaleStageInfo(
            id = "LW_2",
            scaleType = ScaleType.LUDWIG,
            numberLabel = "Stage II",
            title = "Moderate Part & Volume Loss",
            clinicalSummary = "Noticeable widening of the central part with reduced volume across the top of the scalp.",
            trackingFocus = "Track Top View and Crown angles to measure part-width recovery over 3–6 months."
        ),
        ScaleStageInfo(
            id = "LW_3",
            scaleType = ScaleType.LUDWIG,
            numberLabel = "Stage III",
            title = "Diffuse Crown Thinning",
            clinicalSummary = "Extensive diffuse thinning across the top and crown, with scalp clearly visible.",
            trackingFocus = "Use Top View, Crown, and Front angles to track overall scalp coverage."
        )
    )

    fun allStages(): List<ScaleStageInfo> = norwoodStages + ludwigStages

    fun findById(id: String?): ScaleStageInfo? = allStages().firstOrNull { it.id == id }

    /**
     * Computes the Norwood stage (NW_1..NW_7) from clinical observations:
     * @param templeLevel 0=None, 1=Mild triangular, 2=Deep M-shape, 3=Severe/receded
     * @param crownLevel 0=Full, 1=Mild vertex thinning, 2=Clear crown spot, 3=Large/merged
     * @param bridgeLevel 0=Thick & solid, 1=Narrowing/thinning, 2=Missing/merged
     */
    fun assessNorwood(templeLevel: Int, crownLevel: Int, bridgeLevel: Int): ScaleStageInfo {
        val index = when {
            bridgeLevel >= 2 && templeLevel >= 3 && crownLevel >= 3 -> 6 // Stage 7
            bridgeLevel >= 2 || (crownLevel >= 3 && templeLevel >= 2) -> 5 // Stage 6
            bridgeLevel == 1 && crownLevel >= 2 -> 4 // Stage 5
            crownLevel >= 2 && templeLevel >= 2 -> 3 // Stage 4
            crownLevel == 1 && templeLevel >= 2 -> 3 // Stage 4 (early) / 3 Vertex
            templeLevel >= 2 || crownLevel >= 1 -> 2 // Stage 3
            templeLevel == 1 -> 1 // Stage 2
            else -> 0 // Stage 1
        }
        return norwoodStages[index]
    }

    /**
     * Computes the Ludwig stage (LW_1..LW_3) from clinical observations:
     * @param partWidth 0=Tight/normal, 1=Mildly widened, 2=Clearly wide
     * @param scalpVisibility 0=Minimal, 1=Visible in bright light, 2=Clearly visible across top
     */
    fun assessLudwig(partWidth: Int, scalpVisibility: Int): ScaleStageInfo {
        val score = partWidth + scalpVisibility
        val index = when {
            score >= 3 -> 2 // Stage III
            score >= 2 -> 1 // Stage II
            else -> 0 // Stage I
        }
        return ludwigStages[index]
    }
}
