package com.dedaa.echoreport.data

import android.content.Context
import com.dedaa.echoreport.model.ClinicProfile

/** Clinic letterhead and the reporting doctor, reused on every report. */
class SettingsStore(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("echo_settings", Context.MODE_PRIVATE)

    fun load(): ClinicProfile = ClinicProfile(
        clinicName = prefs.getString(KEY_CLINIC, "").orEmpty(),
        clinicSubtitle = prefs.getString(KEY_SUBTITLE, "").orEmpty(),
        doctorName = prefs.getString(KEY_DOCTOR, "").orEmpty(),
        doctorTitle = prefs.getString(KEY_DOCTOR_TITLE, "").orEmpty(),
        phone = prefs.getString(KEY_PHONE, "").orEmpty(),
        address = prefs.getString(KEY_ADDRESS, "").orEmpty(),
    )

    fun save(profile: ClinicProfile) {
        prefs.edit()
            .putString(KEY_CLINIC, profile.clinicName)
            .putString(KEY_SUBTITLE, profile.clinicSubtitle)
            .putString(KEY_DOCTOR, profile.doctorName)
            .putString(KEY_DOCTOR_TITLE, profile.doctorTitle)
            .putString(KEY_PHONE, profile.phone)
            .putString(KEY_ADDRESS, profile.address)
            .apply()
    }

    private companion object {
        const val KEY_CLINIC = "clinic_name"
        const val KEY_SUBTITLE = "clinic_subtitle"
        const val KEY_DOCTOR = "doctor_name"
        const val KEY_DOCTOR_TITLE = "doctor_title"
        const val KEY_PHONE = "phone"
        const val KEY_ADDRESS = "address"
    }
}
