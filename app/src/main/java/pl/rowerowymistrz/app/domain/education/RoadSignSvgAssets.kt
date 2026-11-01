package pl.rowerowymistrz.app.domain.education

/**
 * Verified filename-to-catalog mapping for the imported SVG source files.
 *
 * Maps catalog sign codes to SVG assets. Visual identity was checked using the generated
 * contact sheet; legal correctness and publication readiness remain separate reviews.
 */
object RoadSignSvgAssets {
    private val pathsByCode = mapOf(
        "A-5" to "road_signs/source/warning/pl_road_sign_a_5.svg",
        "A-7" to "road_signs/source/warning/pl_road_sign_a_7.svg",
        "A-8" to "road_signs/source/warning/pl_road_sign_a_8.svg",
        "A-9" to "road_signs/source/warning/pl_road_sign_a_9.svg",
        "A-10" to "road_signs/source/warning/pl_road_sign_a_10.svg",
        "A-16" to "road_signs/source/warning/pl_road_sign_a_16.svg",
        "A-17" to "road_signs/source/warning/pl_road_sign_a_17.svg",
        "A-21" to "road_signs/source/warning/pl_road_sign_a_21.svg",
        "A-24" to "road_signs/source/warning/pl_road_sign_a_24.svg",
        "A-29" to "road_signs/source/warning/pl_road_sign_a_29.svg",
        "A-30" to "road_signs/source/warning/pl_road_sign_a_30.svg",
        "B-1" to "road_signs/source/prohibitory/pl_road_sign_b_1.svg",
        "B-2" to "road_signs/source/prohibitory/pl_road_sign_b_2.svg",
        "B-9" to "road_signs/source/prohibitory/pl_road_sign_b_9.svg",
        "B-20" to "road_signs/source/prohibitory/pl_road_sign_b_20.svg",
        "B-21" to "road_signs/source/prohibitory/pl_road_sign_b_21.svg",
        "B-22" to "road_signs/source/prohibitory/pl_road_sign_b_22.svg",
        "C-12" to "road_signs/source/mandatory/pl_road_sign_c_12.svg",
        "C-13" to "road_signs/source/mandatory/znak_c_13.svg",
        "C-13a" to "road_signs/source/mandatory/znak_c_13a.svg",
        "C-16" to "road_signs/source/mandatory/pl_road_sign_c_16.svg",
        "C-16a" to "road_signs/source/mandatory/pl_road_sign_c_16a.svg",
        "C-13 + C-16 (uklad poziomy)" to "road_signs/source/mandatory/pl_road_sign_c_13_16a.svg",
        "C-13 + C-16 (uklad pionowy)" to "road_signs/source/mandatory/pl_road_sign_c_13_16b.svg",
        "D-1" to "road_signs/source/priority/pl_road_sign_d_1.svg",
        "D-2" to "road_signs/source/priority/pl_road_sign_d_2.svg",
        "D-3" to "road_signs/source/information/pl_road_sign_d_3.svg",
        "D-4a" to "road_signs/source/information/pl_road_sign_d_4a.svg",
        "D-4b" to "road_signs/source/information/pl_road_sign_d_4b.svg",
        "D-6" to "road_signs/source/information/pl_road_sign_d_6.svg",
        "D-6a" to "road_signs/source/information/pl_road_sign_d_6a.svg",
        "D-6b" to "road_signs/source/information/pl_road_sign_d_6b.svg",
        "D-40" to "road_signs/source/information/pl_road_sign_d_40.svg",
        "D-41" to "road_signs/source/information/pl_road_sign_d_41.svg",
        "D-42" to "road_signs/source/information/pl_road_sign_d_42.svg",
        "D-43" to "road_signs/source/information/pl_road_sign_d_43.svg",
        "G-3" to "road_signs/additional/znak_g_3.svg",
        "G-4" to "road_signs/additional/znak_g_4.svg",
        "R-1" to "road_signs/additional/znak_r_1.svg",
        "R-1a" to "road_signs/additional/znak_r_1a.svg",
        "R-1b" to "road_signs/additional/znak_r_1b.svg",
        "R-3" to "road_signs/additional/znak_r_3.svg",
        "R-4" to "road_signs/additional/znak_r_4.svg",
        "R-4a" to "road_signs/additional/znak_r_4a.svg",
        "R-4b" to "road_signs/additional/znak_r_4b.svg",
        "R-4c" to "road_signs/additional/znak_r_4c.svg",
        "R-4d" to "road_signs/additional/znak_r_4d.svg",
        "R-4e" to "road_signs/additional/znak_r_4e.svg",
        "T-1" to "road_signs/source/additional/pl_road_sign_t_1.svg",
        "T-6a" to "road_signs/source/additional/pl_road_sign_t_6a.svg",
        "T-7" to "road_signs/source/additional/pl_road_sign_t_7.svg",
        "T-27" to "road_signs/source/additional/pl_road_sign_t_27.svg",
        "E-1c" to "road_signs/additional/znak_e_1c.svg",
        "F-23" to "road_signs/additional/znak_f_23.svg",
        "F-24" to "road_signs/additional/znak_f_24.svg"
    )

    fun pathFor(code: String): String? = pathsByCode[code]
}
