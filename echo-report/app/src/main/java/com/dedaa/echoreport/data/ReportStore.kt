package com.dedaa.echoreport.data

import android.content.Context
import com.dedaa.echoreport.model.EchoReport
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.io.File

/**
 * The patient archive: a single JSON file inside the app's private storage, so it is
 * not visible to the gallery, to other apps or to a file manager. Every printed report
 * is appended here.
 */
class ReportStore(context: Context) {

    private val appContext = context.applicationContext
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private val listSerializer = ListSerializer(EchoReport.serializer())

    private val dir: File
        get() = File(appContext.filesDir, "archive").apply { if (!exists()) mkdirs() }

    private val file: File
        get() = File(dir, "patients.json")

    @Synchronized
    fun loadAll(): List<EchoReport> {
        val f = file
        if (!f.exists()) return emptyList()
        return runCatching { json.decodeFromString(listSerializer, f.readText()) }
            .getOrElse { emptyList() }
            .sortedByDescending { it.createdAt }
    }

    @Synchronized
    fun save(report: EchoReport) {
        val current = loadAll().filterNot { it.id == report.id }
        writeAll(listOf(report) + current)
    }

    @Synchronized
    fun delete(id: String) {
        writeAll(loadAll().filterNot { it.id == id })
    }

    @Synchronized
    fun deleteAll() {
        writeAll(emptyList())
    }

    fun search(query: String): List<EchoReport> {
        val q = query.trim()
        if (q.isEmpty()) return loadAll()
        return loadAll().filter {
            it.patientName.contains(q, ignoreCase = true) ||
                it.fileNo.contains(q, ignoreCase = true) ||
                it.referringDoctor.contains(q, ignoreCase = true)
        }
    }

    /** A copy of the whole archive in the cache dir, ready to be shared or backed up. */
    fun exportJson(): File {
        val exports = File(appContext.cacheDir, "exports").apply { if (!exists()) mkdirs() }
        val out = File(exports, "echo_archive_${System.currentTimeMillis()}.json")
        out.writeText(json.encodeToString(listSerializer, loadAll()))
        return out
    }

    fun exportCsv(): File {
        val exports = File(appContext.cacheDir, "exports").apply { if (!exists()) mkdirs() }
        val out = File(exports, "echo_archive_${System.currentTimeMillis()}.csv")
        val sb = StringBuilder("Date,File No,Patient,Age,Sex,Referring Doctor,EF,Conclusion\n")
        loadAll().forEach { r ->
            val ef = r.resolvedMeasurements()["EF"].orEmpty()
            sb.append(
                listOf(
                    formatDate(r.studyDate),
                    r.fileNo,
                    r.patientName,
                    r.age,
                    r.sex.name,
                    r.referringDoctor,
                    ef,
                    r.conclusion.replace("\n", " "),
                ).joinToString(",") { csvCell(it) },
            ).append('\n')
        }
        out.writeText("﻿$sb")
        return out
    }

    private fun csvCell(value: String): String =
        "\"" + value.replace("\"", "\"\"") + "\""

    private fun writeAll(reports: List<EchoReport>) {
        val tmp = File(dir, "patients.json.tmp")
        tmp.writeText(json.encodeToString(listSerializer, reports))
        if (!tmp.renameTo(file)) {
            file.writeText(tmp.readText())
            tmp.delete()
        }
    }

    companion object {
        fun formatDate(millis: Long): String =
            java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.US).format(java.util.Date(millis))

        fun formatDateTime(millis: Long): String =
            java.text.SimpleDateFormat("dd/MM/yyyy  HH:mm", java.util.Locale.US).format(java.util.Date(millis))
    }
}
