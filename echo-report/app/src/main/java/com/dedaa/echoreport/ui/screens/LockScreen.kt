package com.dedaa.echoreport.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import com.dedaa.echoreport.security.BiometricGate
import com.dedaa.echoreport.security.PinManager
import com.dedaa.echoreport.ui.theme.Alert
import com.dedaa.echoreport.ui.theme.Muted

@Composable
fun LockScreen(
    pinManager: PinManager,
    onUnlocked: () -> Unit,
    onCancel: () -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val isSetup = !pinManager.isPinSet()

    var pin by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    val biometricPossible = !isSetup && pinManager.biometricEnabled() &&
        activity != null && BiometricGate.isAvailable(context)

    LaunchedEffect(biometricPossible) {
        if (biometricPossible && activity != null) {
            BiometricGate.prompt(activity, onSuccess = onUnlocked, onFailure = { })
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Card(modifier = Modifier.width(420.dp)) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Icon(
                    Icons.Filled.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = if (isSetup) "اختر رمزاً لحماية الأرشيف" else "أرشيف المرضى مقفل",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = if (isSetup) {
                        "الأرشيف يحتوي بيانات مرضى. اختر رمزاً من 4 أرقام على الأقل، ولن يمكن استرجاعه إذا نسيته."
                    } else {
                        "أدخل الرمز للدخول إلى سجلات المرضى"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Muted,
                )

                OutlinedTextField(
                    value = pin,
                    onValueChange = { pin = it.filter(Char::isDigit).take(8); error = null },
                    label = { Text("الرمز") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                if (isSetup) {
                    OutlinedTextField(
                        value = confirm,
                        onValueChange = { confirm = it.filter(Char::isDigit).take(8); error = null },
                        label = { Text("تأكيد الرمز") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                error?.let {
                    Text(text = it, color = Alert, style = MaterialTheme.typography.labelSmall)
                }

                Button(
                    onClick = {
                        if (isSetup) {
                            when {
                                pin.length < 4 -> error = "الرمز يجب أن يكون 4 أرقام على الأقل"
                                pin != confirm -> error = "الرمزان غير متطابقين"
                                else -> {
                                    pinManager.setPin(pin)
                                    onUnlocked()
                                }
                            }
                        } else {
                            if (pinManager.verify(pin)) onUnlocked() else error = "رمز غير صحيح"
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(if (isSetup) "حفظ الرمز والدخول" else "دخول")
                }

                if (biometricPossible && activity != null) {
                    OutlinedButton(
                        onClick = {
                            BiometricGate.prompt(
                                activity,
                                onSuccess = onUnlocked,
                                onFailure = { error = it },
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Filled.Fingerprint, contentDescription = null)
                        Text("  الدخول بالبصمة")
                    }
                }

                TextButton(onClick = onCancel) { Text("رجوع") }
            }
        }
    }
}
