package pl.rowerowymistrz.app.domain.education

/**
 * Review manifest for the starter road-sign SVG assets.
 *
 * A filename match and visual identity check do not constitute legal approval of
 * the technical drawing. Keep entries at ARTWORK_DRAFT until checked against the
 * current Polish technical annex and rendered on an Android device.
 */
enum class GraphicReviewStatus {
    SOURCE_NOT_EXTRACTED,
    ARTWORK_DRAFT,
    LEGAL_ARTWORK_REVIEWED,
    READY
}

data class RoadSignGraphicEntry(
    val code: String,
    /** Relative path inside app/src/main/assets/. */
    val assetName: String?,
    val reviewStatus: GraphicReviewStatus,
    val sourceDocument: String = "Imported Polish road-sign SVG source pack",
    val reuseRightsVerified: Boolean = false
)

object RoadSignGraphicLibrary {
    val entries: List<RoadSignGraphicEntry> = RoadSignLearningCatalog.signs.map { sign ->
        RoadSignGraphicEntry(
            code = sign.code,
            assetName = sign.imageAssetKey,
            reviewStatus = if (sign.imageAssetKey == null) {
                GraphicReviewStatus.SOURCE_NOT_EXTRACTED
            } else {
                GraphicReviewStatus.ARTWORK_DRAFT
            }
        )
    }

    private val byCode = entries.associateBy { it.code }

    fun entryFor(code: String): RoadSignGraphicEntry? = byCode[code]

    val totalEntries: Int get() = entries.size
    val mappedEntries: Int get() = entries.count { it.assetName != null }
    val readyEntries: Int get() = entries.count { it.reviewStatus == GraphicReviewStatus.READY }
}
