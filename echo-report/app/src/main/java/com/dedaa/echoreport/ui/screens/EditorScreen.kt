package com.dedaa.echoreport.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.item
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.dedaa.echoreport.data.ReportStore
import com.dedaa.echoreport.model.Measurements
import com.dedaa.echoreport.model.Sex
import com.dedaa.echoreport.model.Templates
import com.dedaa.echoreport.ui.EchoViewModel
import com.dedaa.echoreport.ui.components.LabeledField
import com.dedaa.echoreport.ui.components.PdfPreview
import com.dedaa.echoreport.ui.components.PhraseChips
import com.dedaa.echoreport.ui.components.SectionCard
import com.dedaa.echoreport.ui.theme.Alert
import com.dedaa.echoreport.ui.theme.Muted
import kotlinx.coroutines.delay
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    vm: EchoViewModel,
    onOpenArchive: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val context = LocalContext.current
    val snackbarHost = remember { SnackbarHostState() }

    LaunchedEffect(vm.report, vm.profile) {
        delay(450)
        vm.refreshPreview()
    }

    LaunchedEffect(vm.message) {
        vm.message?.let {
            snackbarHost.showSnackbar(it)
            vm.message = null
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHost) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("تقرير إيكو القلب", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = vm.profile.clinicName.ifBlank { "لم تُضبط بيانات العيادة بعد" },
                            style = MaterialTheme.typography.labelSmall,
                            color = Muted,
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { vm.newReport() }) {
                        Icon(Icons.Filled.Add, contentDescription = "تقرير جديد")
                    }
                    IconButton(onClick = onOpenArchive) {
                        Icon(Icons.Filled.Lock, contentDescription = "أرشيف المرضى")
                    }
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = "الإعدادات")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
        bottomBar = {
            BottomAppBar(containerColor = MaterialTheme.colorScheme.surface) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(
                        onClick = { vm.printAndArchive(context) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Filled.Print, contentDescription = null)
                        Text("  طباعة وحفظ في الأرشيف")
                    }
                    OutlinedButton(onClick = { vm.savePdfOnly() }) {
                        Icon(Icons.Filled.Save, contentDescription = null)
                        Text("  حفظ فقط")
                    }
                    TextButton(onClick = { vm.resetAllToNormal() }) {
                        Icon(Icons.Filled.Restore, contentDescription = null)
                        Text("  قالب طبيعي")
                    }
                }
            }
        },
    ) { padding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            val twoPane = maxWidth >= 860.dp
            if (twoPane) {
                Row(Modifier.fillMaxSize()) {
                    ReportForm(vm, Modifier.weight(1.15f))
                    VerticalDivider()
                    PdfPreview(
                        file = vm.previewFile,
                        stamp = vm.previewStamp,
                        modifier = Modifier.weight(1f),
                    )
                }
            } else {
                ReportForm(vm, Modifier.fillMaxSize())
            }
        }
    }
}

@Composable
private fun ReportForm(vm: EchoViewModel, modifier: Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { PatientCard(vm) }
        item { MeasurementsCard(vm) }
        items(Templates.sections, key = { it.key }) { def ->
            FindingCard(vm, def.key, def.title, def.arabicTitle, def.quickPhrases)
        }
        item { ConclusionCard(vm) }
        item { Box(Modifier.width(1.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PatientCard(vm: EchoViewModel) {
    val context = LocalContext.current
    val report = vm.report

    SectionCard(title = "بيانات المريض", subtitle = "تظهر في ترويسة التقرير") {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LabeledField(
                    label = "اسم المريض",
                    value = report.patientName,
                    onValueChange = { v -> vm.update { it.copy(patientName = v) } },
                    modifier = Modifier.weight(2f),
                )
                LabeledField(
                    label = "رقم الملف",
                    value = report.fileNo,
                    onValueChange = { v -> vm.update { it.copy(fileNo = v) } },
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                LabeledField(
                    label = "العمر",
                    value = report.age,
                    onValueChange = { v -> vm.update { it.copy(age = v) } },
                    modifier = Modifier.weight(1f),
                )
                Row(
                    modifier = Modifier.weight(1.4f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FilterChip(
                        selected = report.sex == Sex.MALE,
                        onClick = { vm.update { it.copy(sex = Sex.MALE) } },
                        label = { Text("ذكر") },
                    )
                    FilterChip(
                        selected = report.sex == Sex.FEMALE,
                        onClick = { vm.update { it.copy(sex = Sex.FEMALE) } },
                        label = { Text("أنثى") },
                    )
                }
                OutlinedButton(
                    onClick = {
                        val cal = Calendar.getInstance().apply { timeInMillis = report.studyDate }
                        DatePickerDialog(
                            context,
                            { _, year, month, day ->
                                val picked = Calendar.getInstance().apply { set(year, month, day, 12, 0, 0) }
                                vm.update { it.copy(studyDate = picked.timeInMillis) }
                            },
                            cal.get(Calendar.YEAR),
                            cal.get(Calendar.MONTH),
                            cal.get(Calendar.DAY_OF_MONTH),
                        ).show()
                    },
                    modifier = Modifier.weight(1.2f),
                ) {
                    Text(ReportStore.formatDate(report.studyDate))
                }
            }
            LabeledField(
                label = "الطبيب المُرسِل",
                value = report.referringDoctor,
                onValueChange = { v -> vm.update { it.copy(referringDoctor = v) } },
                modifier = Modifier.fillMaxWidth(),
            )
            LabeledField(
                label = "سبب الفحص (Indication)",
                value = report.indication,
                onValueChange = { v -> vm.update { it.copy(indication = v) } },
                modifier = Modifier.fillMaxWidth(),
            )
            PhraseChips(
                phrases = Templates.indicationPhrases,
                onPick = { phrase ->
                    vm.update {
                        val current = it.indication.trim()
                        it.copy(indication = if (current.isEmpty()) phrase else "$current, $phrase")
                    }
                },
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LabeledField(
                    label = "ضغط الدم",
                    value = report.bloodPressure,
                    onValueChange = { v -> vm.update { it.copy(bloodPressure = v) } },
                    placeholder = "120/80",
                    modifier = Modifier.weight(1f),
                )
                LabeledField(
                    label = "النبض",
                    value = report.heartRate,
                    onValueChange = { v -> vm.update { it.copy(heartRate = v) } },
                    numeric = true,
                    modifier = Modifier.weight(1f),
                )
                LabeledField(
                    label = "الطول (سم)",
                    value = report.heightCm,
                    onValueChange = { v -> vm.update { it.copy(heightCm = v) } },
                    numeric = true,
                    modifier = Modifier.weight(1f),
                )
                LabeledField(
                    label = "الوزن (كغ)",
                    value = report.weightKg,
                    onValueChange = { v -> vm.update { it.copy(weightKg = v) } },
                    numeric = true,
                    modifier = Modifier.weight(1f),
                )
            }
            Text("النظم", style = MaterialTheme.typography.labelSmall, color = Muted)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Templates.rhythmOptions.forEach { option ->
                    FilterChip(
                        selected = report.rhythm == option,
                        onClick = { vm.update { it.copy(rhythm = option) } },
                        label = { Text(option, style = MaterialTheme.typography.labelSmall) },
                    )
                }
            }
        }
    }
}

@Composable
private fun MeasurementsCard(vm: EchoViewModel) {
    val report = vm.report
    val resolved = report.resolvedMeasurements()

    SectionCard(
        title = "القياسات",
        subtitle = "القيم خارج المدى الطبيعي تُميَّز بالأحمر · EF و FS يُحسبان تلقائياً",
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Measurements.all.chunked(3).forEach { rowDefs ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowDefs.forEach { def ->
                        val typed = report.measurements[def.key].orEmpty()
                        val shown = if (def.derived && typed.isBlank()) {
                            resolved[def.key].orEmpty()
                        } else {
                            typed
                        }
                        val abnormal = def.isAbnormal(shown, report.sex) == true
                        LabeledField(
                            label = "${def.key} ${if (def.unit.isNotBlank()) "(${def.unit})" else ""}",
                            value = typed,
                            onValueChange = { vm.setMeasurement(def.key, it) },
                            placeholder = if (def.derived && shown.isNotBlank()) shown else null,
                            numeric = true,
                            isError = abnormal,
                            supporting = if (abnormal) {
                                "خارج الطبيعي (${def.rangeText(report.sex)})"
                            } else {
                                def.rangeText(report.sex)
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    repeat(3 - rowDefs.size) {
                        Box(Modifier.weight(1f))
                    }
                }
            }
            report.bsa()?.let {
                Text(
                    text = "مساحة سطح الجسم BSA = ${Measurements.round1(it)} م²",
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                )
            }
            if (Measurements.computeEf(report.measurements) == null &&
                report.measurements[Measurements.LVEDD]?.isNotBlank() == true
            ) {
                Text(
                    text = "لحساب EF تلقائياً أدخل LVEDD و LVESD (ويجب أن يكون LVESD أصغر).",
                    style = MaterialTheme.typography.labelSmall,
                    color = Alert,
                )
            }
        }
    }
}

@Composable
private fun FindingCard(
    vm: EchoViewModel,
    key: String,
    title: String,
    arabicTitle: String,
    phrases: List<String>,
) {
    val text = vm.report.sectionText(key)
    val isNormal = text.trim() == Templates.def(key)?.normalText?.trim()

    SectionCard(
        title = arabicTitle,
        subtitle = title,
        trailing = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!isNormal) {
                    Text(
                        text = "مُعدَّل",
                        style = MaterialTheme.typography.labelSmall,
                        color = Alert,
                    )
                }
                TextButton(onClick = { vm.resetSection(key) }) { Text("طبيعي") }
            }
        },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            LabeledField(
                label = "",
                value = text,
                onValueChange = { vm.setSection(key, it) },
                singleLine = false,
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
            )
            PhraseChips(phrases = phrases, onPick = { vm.appendToSection(key, it) })
        }
    }
}

@Composable
private fun ConclusionCard(vm: EchoViewModel) {
    SectionCard(title = "الخلاصة والتوصية", subtitle = "Conclusion & recommendation") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            LabeledField(
                label = "الخلاصة",
                value = vm.report.conclusion,
                onValueChange = { v -> vm.update { it.copy(conclusion = v) } },
                singleLine = false,
                minLines = 2,
                modifier = Modifier.fillMaxWidth(),
            )
            PhraseChips(
                phrases = Templates.conclusionPhrases,
                onPick = { phrase ->
                    vm.update {
                        val current = it.conclusion.trim()
                        it.copy(conclusion = if (current.isEmpty()) phrase else "$current $phrase")
                    }
                },
            )
            LabeledField(
                label = "التوصية",
                value = vm.report.recommendation,
                onValueChange = { v -> vm.update { it.copy(recommendation = v) } },
                singleLine = false,
                minLines = 2,
                modifier = Modifier.fillMaxWidth(),
            )
            PhraseChips(
                phrases = Templates.recommendationPhrases,
                onPick = { phrase ->
                    vm.update {
                        val current = it.recommendation.trim()
                        it.copy(recommendation = if (current.isEmpty()) phrase else "$current $phrase")
                    }
                },
            )
        }
    }
}
