package pl.rowerowymistrz.app.domain.education

/**
 * Verified filename-to-catalog mapping for the road-sign, traffic-signal, and road-marking SVGs.
 *
 * Maps catalog sign codes to SVG assets under app/src/main/assets/.
 * Visual geometry of compound signs (including C-13/C-16 horizontal vs vertical splits)
 * was verified directly against the SVG path coordinates.
 */
object RoadSignSvgAssets {
    private val pathsByCode = mapOf(
        // Ostrzegawcze (A)
        "A-1" to "road_signs/source/warning/pl_road_sign_a_1.svg",
        "A-2" to "road_signs/source/warning/pl_road_sign_a_2.svg",
        "A-3" to "road_signs/source/warning/pl_road_sign_a_3.svg",
        "A-4" to "road_signs/source/warning/pl_road_sign_a_4.svg",
        "A-5" to "road_signs/source/warning/pl_road_sign_a_5.svg",
        "A-6a" to "road_signs/source/warning/pl_road_sign_a_6a.svg",
        "A-6b" to "road_signs/source/warning/pl_road_sign_a_6b.svg",
        "A-6c" to "road_signs/source/warning/pl_road_sign_a_6c.svg",
        "A-7" to "road_signs/source/warning/pl_road_sign_a_7.svg",
        "A-8" to "road_signs/source/warning/pl_road_sign_a_8.svg",
        "A-9" to "road_signs/source/warning/pl_road_sign_a_9.svg",
        "A-10" to "road_signs/source/warning/pl_road_sign_a_10.svg",
        "A-11" to "road_signs/source/warning/pl_road_sign_a_11.svg",
        "A-11a" to "road_signs/source/warning/pl_road_sign_a_11a.svg",
        "A-14" to "road_signs/source/warning/pl_road_sign_a_14.svg",
        "A-15" to "road_signs/source/warning/pl_road_sign_a_15.svg",
        "A-16" to "road_signs/source/warning/pl_road_sign_a_16.svg",
        "A-17" to "road_signs/source/warning/pl_road_sign_a_17.svg",
        "A-21" to "road_signs/source/warning/pl_road_sign_a_21.svg",
        "A-22" to "road_signs/source/warning/pl_road_sign_a_22.svg",
        "A-23" to "road_signs/source/warning/pl_road_sign_a_23.svg",
        "A-24" to "road_signs/source/warning/pl_road_sign_a_24.svg",
        "A-29" to "road_signs/source/warning/pl_road_sign_a_29.svg",
        "A-30" to "road_signs/source/warning/pl_road_sign_a_30.svg",

        // Zakazu (B)
        "B-1" to "road_signs/source/prohibitory/pl_road_sign_b_1.svg",
        "B-2" to "road_signs/source/prohibitory/pl_road_sign_b_2.svg",
        "B-9" to "road_signs/source/prohibitory/pl_road_sign_b_9.svg",
        "B-20" to "road_signs/source/prohibitory/pl_road_sign_b_20.svg",
        "B-21" to "road_signs/source/prohibitory/pl_road_sign_b_21.svg",
        "B-22" to "road_signs/source/prohibitory/pl_road_sign_b_22.svg",
        "B-23" to "road_signs/source/prohibitory/pl_road_sign_b_23.svg",
        "B-31" to "road_signs/source/prohibitory/pl_road_sign_b_31.svg",
        "B-33" to "road_signs/source/prohibitory/pl_road_sign_b_33_40.svg",
        "B-34" to "road_signs/source/prohibitory/pl_road_sign_b_34_40.svg",
        "B-35" to "road_signs/source/prohibitory/pl_road_sign_b_35.svg",
        "B-36" to "road_signs/source/prohibitory/pl_road_sign_b_36.svg",
        "B-41" to "road_signs/source/prohibitory/pl_road_sign_b_41.svg",
        "B-43" to "road_signs/source/prohibitory/pl_road_sign_b_43_30.svg",
        "B-44" to "road_signs/source/prohibitory/pl_road_sign_b_44_30.svg",

        // Nakazu (C)
        "C-1" to "road_signs/source/mandatory/pl_road_sign_c_1.svg",
        "C-2" to "road_signs/source/mandatory/pl_road_sign_c_2.svg",
        "C-3" to "road_signs/source/mandatory/pl_road_sign_c_3.svg",
        "C-4" to "road_signs/source/mandatory/pl_road_sign_c_4.svg",
        "C-5" to "road_signs/source/mandatory/pl_road_sign_c_5.svg",
        "C-6" to "road_signs/source/mandatory/pl_road_sign_c_6.svg",
        "C-7" to "road_signs/source/mandatory/pl_road_sign_c_7.svg",
        "C-8" to "road_signs/source/mandatory/pl_road_sign_c_8.svg",
        "C-9" to "road_signs/source/mandatory/pl_road_sign_c_9.svg",
        "C-10" to "road_signs/source/mandatory/pl_road_sign_c_10.svg",
        "C-11" to "road_signs/source/mandatory/pl_road_sign_c_11.svg",
        "C-12" to "road_signs/source/mandatory/pl_road_sign_c_12.svg",
        "C-13" to "road_signs/source/mandatory/pl_road_sign_c_13.svg",
        "C-13a" to "road_signs/source/mandatory/pl_road_sign_c_13a.svg",
        "C-16" to "road_signs/source/mandatory/pl_road_sign_c_16.svg",
        "C-16a" to "road_signs/source/mandatory/pl_road_sign_c_16a.svg",
        "C-13 + C-16 (układ poziomy)" to "road_signs/source/mandatory/pl_road_sign_c_13_16.svg",
        "C-13 + C-16 (układ pionowy)" to "road_signs/source/mandatory/pl_road_sign_c_13_16a.svg",
        "C-13 + C-16 (układ pionowy — piesi po lewej)" to "road_signs/source/mandatory/pl_road_sign_c_13_16b.svg",

        // Informacyjne (D)
        "D-1" to "road_signs/source/priority/pl_road_sign_d_1.svg",
        "D-2" to "road_signs/source/priority/pl_road_sign_d_2.svg",
        "D-3" to "road_signs/source/information/pl_road_sign_d_3.svg",
        "D-4a" to "road_signs/source/information/pl_road_sign_d_4a.svg",
        "D-4b" to "road_signs/source/information/pl_road_sign_d_4b.svg",
        "D-5" to "road_signs/source/information/pl_road_sign_d_5.svg",
        "D-6" to "road_signs/source/information/pl_road_sign_d_6.svg",
        "D-6a" to "road_signs/source/information/pl_road_sign_d_6a.svg",
        "D-6b" to "road_signs/source/information/pl_road_sign_d_6b.svg",
        "D-18" to "road_signs/source/information/pl_road_sign_d_18.svg",
        "D-40" to "road_signs/source/information/pl_road_sign_d_40.svg",
        "D-41" to "road_signs/source/information/pl_road_sign_d_41.svg",
        "D-42" to "road_signs/source/information/pl_road_sign_d_42.svg",
        "D-43" to "road_signs/source/information/pl_road_sign_d_43.svg",
        "D-46" to "road_signs/source/information/pl_road_sign_d_46.svg",
        "D-47" to "road_signs/source/information/pl_road_sign_d_47.svg",
        "D-52" to "road_signs/source/information/pl_road_sign_d_52.svg",
        "D-53" to "road_signs/source/information/pl_road_sign_d_53.svg",

        // Przed przejazdami kolejowymi (G)
        "G-1a" to "road_signs/source/railway/pl_road_sign_g_1a.svg",
        "G-1b" to "road_signs/source/railway/pl_road_sign_g_1b.svg",
        "G-1c" to "road_signs/source/railway/pl_road_sign_g_1c.svg",
        "G-3" to "road_signs/additional/znak_g_3.svg",
        "G-4" to "road_signs/additional/znak_g_4.svg",

        // Szlaki rowerowe (R)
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

        // Tabliczki (T)
        "T-1" to "road_signs/source/additional/pl_road_sign_t_1.svg",
        "T-2" to "road_signs/source/additional/pl_road_sign_t_2.svg",
        "T-3" to "road_signs/source/additional/pl_road_sign_t_3.svg",
        "T-6a" to "road_signs/source/additional/pl_road_sign_t_6a.svg",
        "T-6b" to "road_signs/source/additional/pl_road_sign_t_6b.svg",
        "T-7" to "road_signs/source/additional/pl_road_sign_t_7.svg",
        "T-22" to "road_signs/source/additional/pl_road_sign_t_22.svg",
        "T-27" to "road_signs/source/additional/pl_road_sign_t_27.svg",

        // Kierunku (E) i uzupełniające (F)
        "E-1c" to "road_signs/additional/znak_e_1c.svg",
        "F-23" to "road_signs/additional/znak_f_23.svg",
        "F-24" to "road_signs/additional/znak_f_24.svg"
    )

    private val auxiliaryPathsByCode = mapOf(
        "S-1" to "road_signs/signals/s_1.svg",
        "S-2" to "road_signs/signals/s_2.svg",
        "S-6" to "road_signs/signals/s_6.svg",
        "P-10" to "road_signs/markings/p_10.svg",
        "P-11" to "road_signs/markings/p_11.svg",
        "P-13" to "road_signs/markings/p_13.svg",
        "P-23" to "road_signs/markings/p_23.svg"
    )

    fun pathFor(code: String): String? = pathsByCode[code]

    fun auxiliaryPathFor(code: String): String? = auxiliaryPathsByCode[code]
}
