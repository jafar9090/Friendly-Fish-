package com.dedaa.echoreport.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.dedaa.echoreport.ui.EchoViewModel
import com.dedaa.echoreport.ui.components.LabeledField
import com.dedaa.echoreport.ui.components.SectionCard
import com.dedaa.echoreport.ui.theme.Alert
import com.dedaa.echoreport.ui.theme.Muted
import androidx.compose.foundation.layout.Row

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(vm: EchoViewModel, onBack: () -> Unit) {
    var profile by remember { mutableStateOf(vm.profile) }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var pinMessage by remember { mutableStateOf<String?>(null) }
    var biometric by remember { mutableStateOf(vm.pin.biometricEnabled()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("الإعدادات") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SectionCard(
                title = "ترويسة التقرير",
                subtitle = "تظهر في أعلى كل تقرير مطبوع",
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LabeledField(
                        label = "اسم العيادة / المستشفى",
                        value = profile.clinicName,
                        onValueChange = { profile = profile.copy(clinicName = it) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    LabeledField(
                        label = "سطر فرعي (اختياري)",
                        value = profile.clinicSubtitle,
                        onValueChange = { profile = profile.copy(clinicSubtitle = it) },
                        placeholder = "Echocardiography Laboratory",
                        modifier = Modifier.fillMaxWidth(),
                    )
                    LabeledField(
                        label = "الهاتف",
                        value = profile.phone,
                        onValueChange = { profile = profile.copy(phone = it) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    LabeledField(
                        label = "العنوان",
                        value = profile.address,
                        onValueChange = { profile = profile.copy(address = it) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            SectionCard(title = "الطبيب المسؤول", subtitle = "يظهر عند مكان التوقيع") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LabeledField(
                        label = "اسم الطبيب",
                        value = profile.doctorName,
                        onValueChange = { profile = profile.copy(doctorName = it) },
                        placeholder = "Dr. ...",
                        modifier = Modifier.fillMaxWidth(),
                    )
                    LabeledField(
                        label = "الاختصاص / اللقب",
                        value = profile.doctorTitle,
                        onValueChange = { profile = profile.copy(doctorTitle = it) },
                        placeholder = "Consultant Cardiologist",
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            Button(
                onClick = { vm.saveProfile(profile) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("حفظ بيانات العيادة")
            }

            SectionCard(title = "قفل الأرشيف", subtitle = "حماية بيانات المرضى") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("الدخول بالبصمة", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                text = "عند تعطيلها يُطلب الرمز دائماً",
                                style = MaterialTheme.typography.labelSmall,
                                color = Muted,
                            )
                        }
                        Switch(
                            checked = biometric,
                            onCheckedChange = {
                                biometric = it
                                vm.pin.setBiometricEnabled(it)
                            },
                        )
                    }
                    OutlinedTextField(
                        value = newPin,
                        onValueChange = { newPin = it.filter(Char::isDigit).take(8) },
                        label = { Text("رمز جديد") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = confirmPin,
                        onValueChange = { confirmPin = it.filter(Char::isDigit).take(8) },
                        label = { Text("تأكيد الرمز") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    pinMessage?.let {
                        Text(it, color = Alert, style = MaterialTheme.typography.labelSmall)
                    }
                    Button(
                        onClick = {
                            when {
                                newPin.length < 4 -> pinMessage = "الرمز يجب أن يكون 4 أرقام على الأقل"
                                newPin != confirmPin -> pinMessage = "الرمزان غير متطابقين"
                                else -> {
                                    vm.pin.setPin(newPin)
                                    newPin = ""
                                    confirmPin = ""
                                    pinMessage = null
                                    vm.message = "تم تغيير الرمز"
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("تغيير الرمز")
                    }
                }
            }

            SectionCard(title = "نسخة احتياطية", subtitle = "تصدير كل التقارير كملف واحد") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "الأرشيف مخزّن داخل التطبيق فقط. إذا حُذف التطبيق تُحذف التقارير معه، " +
                            "لذلك احتفظ بنسخة احتياطية بين وقت وآخر.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Muted,
                    )
                }
            }
        }
    }
}
