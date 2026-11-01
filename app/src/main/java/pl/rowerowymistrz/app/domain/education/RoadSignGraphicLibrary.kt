package pl.rowerowymistrz.app.domain.education

/**
 * Graphic-asset manifest for the current educational starter catalog.
 *
 * An entry in this manifest is NOT proof that an image file exists. A sign becomes
 * renderable only after its Android VectorDrawable is added and its artwork review
 * status is advanced. Never substitute a generic icon for an official sign drawing.
 */
enum class GraphicReviewStatus {
    SOURCE_NOT_EXTRACTED,
    ARTWORK_DRAFT,
    LEGAL_ARTWORK_REVIEWED,
    READY
}

data class RoadSignGraphicEntry(
    val code: String,
    val assetName: String,
    val reviewStatus: GraphicReviewStatus = GraphicReviewStatus.SOURCE_NOT_EXTRACTED,
    val sourceDocument: String = "Dz.U. 2019 poz. 2311, z późn. zm.",
    val reuseRightsVerified: Boolean = false
)

object RoadSignGraphicLibrary {
    /** Expected resource names under app/src/main/res/drawable-nodpi/. */
    val entries: List<RoadSignGraphicEntry> = listOf(
        RoadSignGraphicEntry(code = "A-5", assetName = "road_sign_a_5"),
        RoadSignGraphicEntry(code = "A-7", assetName = "road_sign_a_7"),
        RoadSignGraphicEntry(code = "A-8", assetName = "road_sign_a_8"),
        RoadSignGraphicEntry(code = "A-9", assetName = "road_sign_a_9"),
        RoadSignGraphicEntry(code = "A-10", assetName = "road_sign_a_10"),
        RoadSignGraphicEntry(code = "A-16", assetName = "road_sign_a_16"),
        RoadSignGraphicEntry(code = "A-17", assetName = "road_sign_a_17"),
        RoadSignGraphicEntry(code = "A-21", assetName = "road_sign_a_21"),
        RoadSignGraphicEntry(code = "A-24", assetName = "road_sign_a_24"),
        RoadSignGraphicEntry(code = "A-29", assetName = "road_sign_a_29"),
        RoadSignGraphicEntry(code = "A-30", assetName = "road_sign_a_30"),
        RoadSignGraphicEntry(code = "B-1", assetName = "road_sign_b_1"),
        RoadSignGraphicEntry(code = "B-2", assetName = "road_sign_b_2"),
        RoadSignGraphicEntry(code = "B-9", assetName = "road_sign_b_9"),
        RoadSignGraphicEntry(code = "B-20", assetName = "road_sign_b_20"),
        RoadSignGraphicEntry(code = "B-21", assetName = "road_sign_b_21"),
        RoadSignGraphicEntry(code = "B-22", assetName = "road_sign_b_22"),
        RoadSignGraphicEntry(code = "C-12", assetName = "road_sign_c_12"),
        RoadSignGraphicEntry(code = "C-13", assetName = "road_sign_c_13"),
        RoadSignGraphicEntry(code = "C-13a", assetName = "road_sign_c_13a"),
        RoadSignGraphicEntry(code = "C-16", assetName = "road_sign_c_16"),
        RoadSignGraphicEntry(code = "C-16a", assetName = "road_sign_c_16a"),
        RoadSignGraphicEntry(code = "C-13 + C-16 (uklad poziomy)", assetName = "road_sign_c_13_c_16_uklad_poziomy"),
        RoadSignGraphicEntry(code = "C-13 + C-16 (uklad pionowy)", assetName = "road_sign_c_13_c_16_uklad_pionowy"),
        RoadSignGraphicEntry(code = "D-1", assetName = "road_sign_d_1"),
        RoadSignGraphicEntry(code = "D-2", assetName = "road_sign_d_2"),
        RoadSignGraphicEntry(code = "D-3", assetName = "road_sign_d_3"),
        RoadSignGraphicEntry(code = "D-4a", assetName = "road_sign_d_4a"),
        RoadSignGraphicEntry(code = "D-4b", assetName = "road_sign_d_4b"),
        RoadSignGraphicEntry(code = "D-6", assetName = "road_sign_d_6"),
        RoadSignGraphicEntry(code = "D-6a", assetName = "road_sign_d_6a"),
        RoadSignGraphicEntry(code = "D-6b", assetName = "road_sign_d_6b"),
        RoadSignGraphicEntry(code = "D-40", assetName = "road_sign_d_40"),
        RoadSignGraphicEntry(code = "D-41", assetName = "road_sign_d_41"),
        RoadSignGraphicEntry(code = "D-42", assetName = "road_sign_d_42"),
        RoadSignGraphicEntry(code = "D-43", assetName = "road_sign_d_43"),
        RoadSignGraphicEntry(code = "G-3", assetName = "road_sign_g_3"),
        RoadSignGraphicEntry(code = "G-4", assetName = "road_sign_g_4"),
        RoadSignGraphicEntry(code = "R-1", assetName = "road_sign_r_1"),
        RoadSignGraphicEntry(code = "R-1a", assetName = "road_sign_r_1a"),
        RoadSignGraphicEntry(code = "R-1b", assetName = "road_sign_r_1b"),
        RoadSignGraphicEntry(code = "R-3", assetName = "road_sign_r_3"),
        RoadSignGraphicEntry(code = "R-4", assetName = "road_sign_r_4"),
        RoadSignGraphicEntry(code = "R-4a", assetName = "road_sign_r_4a"),
        RoadSignGraphicEntry(code = "R-4b", assetName = "road_sign_r_4b"),
        RoadSignGraphicEntry(code = "R-4c", assetName = "road_sign_r_4c"),
        RoadSignGraphicEntry(code = "R-4d", assetName = "road_sign_r_4d"),
        RoadSignGraphicEntry(code = "R-4e", assetName = "road_sign_r_4e"),
        RoadSignGraphicEntry(code = "T-1", assetName = "road_sign_t_1"),
        RoadSignGraphicEntry(code = "T-6a", assetName = "road_sign_t_6a"),
        RoadSignGraphicEntry(code = "T-7", assetName = "road_sign_t_7"),
        RoadSignGraphicEntry(code = "T-27", assetName = "road_sign_t_27"),
        RoadSignGraphicEntry(code = "E-1c", assetName = "road_sign_e_1c"),
        RoadSignGraphicEntry(code = "F-23", assetName = "road_sign_f_23"),
        RoadSignGraphicEntry(code = "F-24", assetName = "road_sign_f_24")
    )

    private val byCode = entries.associateBy { it.code }

    fun entryFor(code: String): RoadSignGraphicEntry? = byCode[code]

    val totalEntries: Int get() = entries.size
    val readyEntries: Int get() = entries.count { it.reviewStatus == GraphicReviewStatus.READY }
}
