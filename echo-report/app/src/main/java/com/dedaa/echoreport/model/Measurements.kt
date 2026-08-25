package com.dedaa.echoreport.model

/**
 * Reference ranges follow the ASE / EACVI recommendations for cardiac chamber
 * quantification in adults. Values are sex specific where the guidelines are.
 */
data class MeasurementDef(
    val key: String,
    val label: String,
    val unit: String,
    val maleMin: Double?,
    val maleMax: Double?,
    val femaleMin: Double?,
    val femaleMax: Double?,
    val derived: Boolean = false,
) {
    fun min(sex: Sex): Double? = if (sex == Sex.FEMALE) femaleMin else maleMin
    fun max(sex: Sex): Double? = if (sex == Sex.FEMALE) femaleMax else maleMax

    fun rangeText(sex: Sex): String {
        val lo = min(sex)
        val hi = max(sex)
        return when {
            lo != null && hi != null -> "${fmt(lo)} - ${fmt(hi)}"
            hi != null -> "< ${fmt(hi)}"
            lo != null -> "> ${fmt(lo)}"
            else -> "-"
        }
    }

    /** null when the field is empty or not a number, so the report stays silent about it. */
    fun isAbnormal(raw: String, sex: Sex): Boolean? {
        val v = raw.trim().replace(',', '.').toDoubleOrNull() ?: return null
        val lo = min(sex)
        val hi = max(sex)
        if (lo != null && v < lo) return true
        if (hi != null && v > hi) return true
        return false
    }

    private fun fmt(v: Double): String =
        if (v == v.toLong().toDouble()) v.toLong().toString() else v.toString()
}

object Measurements {

    const val IVSD = "IVSd"
    const val LVPWD = "LVPWd"
    const val LVEDD = "LVEDD"
    const val LVESD = "LVESD"
    const val LA = "LA"
    const val AO = "Ao"
    const val RVD = "RVd"
    const val EF = "EF"
    const val FS = "FS"
    const val EA = "E/A"
    const val TAPSE = "TAPSE"
    const val PASP = "PASP"
    const val IVC = "IVC"

    val all: List<MeasurementDef> = listOf(
        MeasurementDef(IVSD, "Interventricular septum (d)", "cm", 0.6, 1.0, 0.6, 0.9),
        MeasurementDef(LVPWD, "LV posterior wall (d)", "cm", 0.6, 1.0, 0.6, 0.9),
        MeasurementDef(LVEDD, "LV end-diastolic diameter", "cm", 4.2, 5.8, 3.8, 5.2),
        MeasurementDef(LVESD, "LV end-systolic diameter", "cm", 2.5, 4.0, 2.2, 3.5),
        MeasurementDef(LA, "Left atrium (AP)", "cm", 3.0, 4.0, 2.7, 3.8),
        MeasurementDef(AO, "Aortic root", "cm", 2.4, 3.7, 2.1, 3.4),
        MeasurementDef(RVD, "RV basal diameter", "cm", 2.5, 4.1, 2.5, 4.1),
        MeasurementDef(EF, "Ejection fraction", "%", 52.0, 72.0, 54.0, 74.0, derived = true),
        MeasurementDef(FS, "Fractional shortening", "%", 25.0, 45.0, 25.0, 45.0, derived = true),
        MeasurementDef(EA, "Mitral E/A ratio", "", 0.8, 2.0, 0.8, 2.0),
        MeasurementDef(TAPSE, "TAPSE", "cm", 1.7, null, 1.7, null),
        MeasurementDef(PASP, "Estimated PASP", "mmHg", null, 35.0, null, 35.0),
        MeasurementDef(IVC, "Inferior vena cava", "cm", null, 2.1, null, 2.1),
    )

    fun def(key: String): MeasurementDef? = all.firstOrNull { it.key == key }

    private fun num(values: Map<String, String>, key: String): Double? =
        values[key]?.trim()?.replace(',', '.')?.toDoubleOrNull()

    /** Fractional shortening from the linear LV dimensions. */
    fun computeFs(values: Map<String, String>): Double? {
        val edd = num(values, LVEDD) ?: return null
        val esd = num(values, LVESD) ?: return null
        if (edd <= 0.0 || esd < 0.0 || esd >= edd) return null
        return (edd - esd) / edd * 100.0
    }

    /** Ejection fraction estimated from linear dimensions (Teichholz). */
    fun computeEf(values: Map<String, String>): Double? {
        val edd = num(values, LVEDD) ?: return null
        val esd = num(values, LVESD) ?: return null
        if (edd <= 0.0 || esd < 0.0 || esd >= edd) return null
        val edv = teichholz(edd)
        val esv = teichholz(esd)
        if (edv <= 0.0) return null
        return (edv - esv) / edv * 100.0
    }

    private fun teichholz(d: Double): Double = 7.0 * d * d * d / (2.4 + d)

    fun round1(v: Double): String = String.format(java.util.Locale.US, "%.1f", v)
}
