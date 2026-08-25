package com.dedaa.echoreport.model

import kotlinx.serialization.Serializable

@Serializable
enum class Sex { MALE, FEMALE }

@Serializable
data class SectionContent(
    val key: String,
    val text: String,
)

@Serializable
data class EchoReport(
    val id: String,
    val createdAt: Long,
    val patientName: String = "",
    val age: String = "",
    val sex: Sex = Sex.MALE,
    val fileNo: String = "",
    val referringDoctor: String = "",
    val studyDate: Long = System.currentTimeMillis(),
    val indication: String = "",
    val heightCm: String = "",
    val weightKg: String = "",
    val bloodPressure: String = "",
    val heartRate: String = "",
    val rhythm: String = "Sinus rhythm",
    val measurements: Map<String, String> = emptyMap(),
    val sections: List<SectionContent> = emptyList(),
    val conclusion: String = "",
    val recommendation: String = "",
) {
    fun sectionText(key: String): String =
        sections.firstOrNull { it.key == key }?.text.orEmpty()

    /** Body surface area, Du Bois formula. Blank when height or weight is missing. */
    fun bsa(): Double? {
        val h = heightCm.trim().replace(',', '.').toDoubleOrNull() ?: return null
        val w = weightKg.trim().replace(',', '.').toDoubleOrNull() ?: return null
        if (h <= 0.0 || w <= 0.0) return null
        return 0.007184 * Math.pow(h, 0.725) * Math.pow(w, 0.425)
    }

    /** Measurements with EF and FS filled in from the linear dimensions when left empty. */
    fun resolvedMeasurements(): Map<String, String> {
        val out = measurements.toMutableMap()
        if (out[Measurements.EF].isNullOrBlank()) {
            Measurements.computeEf(measurements)?.let { out[Measurements.EF] = Measurements.round1(it) }
        }
        if (out[Measurements.FS].isNullOrBlank()) {
            Measurements.computeFs(measurements)?.let { out[Measurements.FS] = Measurements.round1(it) }
        }
        return out
    }

    companion object {
        fun blank(): EchoReport = EchoReport(
            id = java.util.UUID.randomUUID().toString(),
            createdAt = System.currentTimeMillis(),
            sections = Templates.sections.map { SectionContent(it.key, it.normalText) },
            conclusion = Templates.NORMAL_CONCLUSION,
            recommendation = "",
        )
    }
}

@Serializable
data class ClinicProfile(
    val clinicName: String = "",
    val clinicSubtitle: String = "",
    val doctorName: String = "",
    val doctorTitle: String = "",
    val phone: String = "",
    val address: String = "",
)
