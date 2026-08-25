package com.dedaa.echoreport.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.dedaa.echoreport.data.ReportStore
import com.dedaa.echoreport.model.EchoReport
import com.dedaa.echoreport.model.Measurements
import com.dedaa.echoreport.model.Sex
import com.dedaa.echoreport.pdf.EchoPrinter
import com.dedaa.echoreport.ui.EchoViewModel
import com.dedaa.echoreport.ui.theme.Muted
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArchiveScreen(
    vm: EchoViewModel,
    onBack: () -> Unit,
    onOpenReport: (EchoReport) -> Unit,
) {
    val context = LocalContext.current
    var pendingDelete by remember { mutableStateOf<EchoReport?>(null) }

    LaunchedEffect(Unit) { vm.loadArchive() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("أرشيف المرضى", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "${vm.archive.size} تقرير محفوظ",
                            style = MaterialTheme.typography.labelSmall,
                            color = Muted,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        vm.exportArchive(asCsv = true) { file ->
                            file?.let { shareFile(context, it, "text/csv") }
                        }
                    }) {
                        Icon(Icons.Filled.Download, contentDescription = "تصدير Excel/CSV")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
        ) {
            OutlinedTextField(
                value = vm.archiveQuery,
                onValueChange = { vm.updateArchiveQuery(it) },
                label = { Text("بحث بالاسم أو رقم الملف أو الطبيب المرسل") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
            )

            if (vm.archive.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "لا توجد تقارير محفوظة بعد",
                        color = Muted,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(vm.archive, key = { it.id }) { saved ->
                        ArchiveRow(
                            report = saved,
                            onOpen = { onOpenReport(saved) },
                            onPrint = {
                                EchoPrinter.print(context, saved, vm.profile)
                            },
                            onShare = {
                                vm.pdfForArchived(saved) { file ->
                                    file?.let { shareFile(context, it, "application/pdf") }
                                }
                            },
                            onDelete = { pendingDelete = saved },
                        )
                    }
                }
            }
        }
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("حذف التقرير") },
            text = { Text("سيُحذف تقرير ${target.patientName.ifBlank { "بدون اسم" }} نهائياً من الأرشيف.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.deleteFromArchive(target.id)
                    pendingDelete = null
                }) { Text("حذف") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("إلغاء") }
            },
        )
    }
}

@Composable
private fun ArchiveRow(
    report: EchoReport,
    onOpen: () -> Unit,
    onPrint: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = report.patientName.ifBlank { "بدون اسم" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    val sex = if (report.sex == Sex.FEMALE) "أنثى" else "ذكر"
                    val ef = report.resolvedMeasurements()[Measurements.EF]
                    Text(
                        text = buildString {
                            append(ReportStore.formatDate(report.studyDate))
                            if (report.fileNo.isNotBlank()) append("  ·  ملف ${report.fileNo}")
                            if (report.age.isNotBlank()) append("  ·  ${report.age} سنة")
                            append("  ·  $sex")
                            if (!ef.isNullOrBlank()) append("  ·  EF $ef%")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Muted,
                    )
                }
                IconButton(onClick = onPrint) {
                    Icon(Icons.Filled.Print, contentDescription = "إعادة طباعة")
                }
                IconButton(onClick = onShare) {
                    Icon(Icons.Filled.Share, contentDescription = "مشاركة PDF")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "حذف")
                }
            }
            if (report.conclusion.isNotBlank()) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                Text(
                    text = report.conclusion,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            TextButton(onClick = onOpen) { Text("فتح للتعديل") }
        }
    }
}

private fun shareFile(context: Context, file: File, mimeType: String) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "مشاركة"))
}
