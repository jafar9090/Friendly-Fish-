package com.dedaa.echoreport.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.dedaa.echoreport.data.ReportStore
import com.dedaa.echoreport.data.SettingsStore
import com.dedaa.echoreport.model.ClinicProfile
import com.dedaa.echoreport.model.EchoReport
import com.dedaa.echoreport.model.SectionContent
import com.dedaa.echoreport.model.Templates
import com.dedaa.echoreport.pdf.EchoPrinter
import com.dedaa.echoreport.security.PinManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class EchoViewModel(app: Application) : AndroidViewModel(app) {

    private val appContext: android.content.Context = app.applicationContext
    private val store = ReportStore(app)
    private val settings = SettingsStore(app)
    val pin = PinManager(app)

    var report by mutableStateOf(EchoReport.blank())
        private set
    var profile by mutableStateOf(settings.load())
        private set
    var archive by mutableStateOf<List<EchoReport>>(emptyList())
        private set
    var archiveQuery by mutableStateOf("")
        private set
    var previewFile by mutableStateOf<File?>(null)
        private set
    var previewStamp by mutableStateOf(0L)
        private set
    var archiveUnlocked by mutableStateOf(false)
    var message by mutableStateOf<String?>(null)

    private var editingSavedReport = false

    // ------------------------------------------------------------------ report

    fun update(transform: (EchoReport) -> EchoReport) {
        report = transform(report)
    }

    fun setMeasurement(key: String, value: String) {
        update { it.copy(measurements = it.measurements + (key to value)) }
    }

    fun setSection(key: String, text: String) {
        val others = report.sections.filterNot { it.key == key }
        val ordered = Templates.sections.mapNotNull { def ->
            when (def.key) {
                key -> SectionContent(key, text)
                else -> others.firstOrNull { it.key == def.key }
            }
        }
        update { it.copy(sections = ordered) }
    }

    fun appendToSection(key: String, phrase: String) {
        val current = report.sectionText(key).trim()
        val next = if (current.isEmpty()) phrase else "$current $phrase"
        setSection(key, next)
    }

    fun resetSection(key: String) {
        setSection(key, Templates.def(key)?.normalText.orEmpty())
    }

    fun resetAllToNormal() {
        update {
            it.copy(
                sections = Templates.sections.map { def -> SectionContent(def.key, def.normalText) },
                conclusion = Templates.NORMAL_CONCLUSION,
                recommendation = "",
            )
        }
        message = "أُعيدت كل الفقرات إلى القالب الطبيعي"
    }

    fun newReport() {
        report = EchoReport.blank()
        previewFile = null
        editingSavedReport = false
        message = "تقرير جديد"
    }

    fun openFromArchive(saved: EchoReport) {
        report = saved
        editingSavedReport = true
        previewFile = null
    }

    // ------------------------------------------------------------------ profile

    fun saveProfile(next: ClinicProfile) {
        profile = next
        settings.save(next)
        message = "حُفظت بيانات العيادة"
    }

    // ------------------------------------------------------------------ preview

    fun refreshPreview() {
        viewModelScope.launch {
            val file = withContext(Dispatchers.IO) {
                runCatching { EchoPrinter.writePdf(appContext, report, profile) }.getOrNull()
            }
            if (file != null) {
                previewFile = file
                previewStamp = System.currentTimeMillis()
            }
        }
    }

    // ------------------------------------------------------------------ print

    /** Saves the report into the archive, then opens the system print dialog. */
    fun printAndArchive(context: android.content.Context) {
        val toSave = report
        viewModelScope.launch {
            withContext(Dispatchers.IO) { store.save(toSave) }
            editingSavedReport = true
            runCatching { EchoPrinter.print(context, toSave, profile) }
                .onFailure { message = "تعذّر فتح نافذة الطباعة: ${it.message}" }
            loadArchive()
        }
    }

    fun savePdfOnly() {
        val toSave = report
        viewModelScope.launch {
            val file = withContext(Dispatchers.IO) {
                store.save(toSave)
                EchoPrinter.writePdf(appContext, toSave, profile)
            }
            editingSavedReport = true
            previewFile = file
            previewStamp = System.currentTimeMillis()
            loadArchive()
            message = "حُفظ التقرير في الأرشيف"
        }
    }

    // ------------------------------------------------------------------ archive

    fun loadArchive() {
        viewModelScope.launch {
            archive = withContext(Dispatchers.IO) { store.search(archiveQuery) }
        }
    }

    fun updateArchiveQuery(query: String) {
        archiveQuery = query
        loadArchive()
    }

    fun deleteFromArchive(id: String) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) { store.delete(id) }
            loadArchive()
            message = "حُذف التقرير"
        }
    }

    fun pdfForArchived(saved: EchoReport, onReady: (File?) -> Unit) {
        viewModelScope.launch {
            val file = withContext(Dispatchers.IO) {
                runCatching { EchoPrinter.writePdf(appContext, saved, profile) }.getOrNull()
            }
            onReady(file)
        }
    }

    fun exportArchive(asCsv: Boolean, onReady: (File?) -> Unit) {
        viewModelScope.launch {
            val file = withContext(Dispatchers.IO) {
                runCatching { if (asCsv) store.exportCsv() else store.exportJson() }.getOrNull()
            }
            onReady(file)
        }
    }

    fun isEditingSaved(): Boolean = editingSavedReport
}
