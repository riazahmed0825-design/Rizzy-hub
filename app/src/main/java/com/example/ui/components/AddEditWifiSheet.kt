package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.WifiEntry
import com.example.ui.theme.Cyan400
import com.example.util.PasswordSecurityUtils

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditWifiSheet(
    existingEntry: WifiEntry?,
    onDismiss: () -> Unit,
    onSave: (WifiEntry) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var ssid by remember { mutableStateOf(existingEntry?.ssid ?: "") }
    var password by remember { mutableStateOf(existingEntry?.password ?: "") }
    var securityType by remember { mutableStateOf(existingEntry?.securityType ?: "WPA2-PSK") }
    var category by remember { mutableStateOf(existingEntry?.category ?: "Home") }
    var band by remember { mutableStateOf(existingEntry?.band ?: "Dual Band (2.4/5 GHz)") }
    var notes by remember { mutableStateOf(existingEntry?.notes ?: "") }
    var routerAdminIp by remember { mutableStateOf(existingEntry?.routerAdminIp ?: "192.168.1.1") }
    var routerAdminPassword by remember { mutableStateOf(existingEntry?.routerAdminPassword ?: "") }
    var pinWps by remember { mutableStateOf(existingEntry?.pinWps ?: "") }
    var isHidden by remember { mutableStateOf(existingEntry?.isHidden ?: false) }
    var isFavorite by remember { mutableStateOf(existingEntry?.isFavorite ?: false) }

    var isPasswordVisible by remember { mutableStateOf(false) }
    var ssidError by remember { mutableStateOf<String?>(null) }

    val categories = listOf("Home", "Work", "Coffee Shop", "Travel", "Friends", "IoT", "Public", "Other")
    val securityTypes = listOf("WPA3-SAE", "WPA2-PSK", "WPA/WPA2", "WEP", "Open")
    val bands = listOf("Dual Band (2.4/5 GHz)", "5 GHz", "2.4 GHz", "6 GHz (Wi-Fi 6E)")

    val analysis = remember(password) {
        PasswordSecurityUtils.analyzePassword(password)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
                .testTag("add_edit_sheet")
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (existingEntry == null) "Add Wi-Fi Network" else "Edit Network",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // SSID Input
            OutlinedTextField(
                value = ssid,
                onValueChange = {
                    ssid = it
                    if (it.isNotBlank()) ssidError = null
                },
                label = { Text("Network Name (SSID) *") },
                placeholder = { Text("e.g., Home_Fiber_5G") },
                leadingIcon = { Icon(Icons.Default.Wifi, contentDescription = null, tint = Cyan400) },
                isError = ssidError != null,
                supportingText = ssidError?.let { { Text(it, color = MaterialTheme.colorScheme.error) } },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ssid_input_field"),
                shape = RoundedCornerShape(14.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Password Input
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Wi-Fi Password") },
                placeholder = { Text("Leave blank if Open network") },
                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Cyan400) },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Quick Generate Button
                        IconButton(
                            onClick = {
                                password = PasswordSecurityUtils.generatePassword(length = 16)
                                isPasswordVisible = true
                            },
                            modifier = Modifier.testTag("generate_random_password_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Casino,
                                contentDescription = "Generate strong password",
                                tint = Cyan400
                            )
                        }

                        IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                            Icon(
                                imageVector = if (isPasswordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle password visibility"
                            )
                        }
                    }
                },
                visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("password_input_field"),
                shape = RoundedCornerShape(14.dp)
            )

            // Password Strength Indicator
            if (password.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Strength: ${analysis.strength.label} (${analysis.score}%)",
                        style = MaterialTheme.typography.labelSmall,
                        color = analysis.strength.color,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Entropy: ${analysis.entropyBits} bits",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { (analysis.score / 100f).coerceIn(0.05f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = analysis.strength.color,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Security Type Selector
            Text(
                text = "Security Type",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                securityTypes.forEach { type ->
                    FilterChip(
                        selected = securityType == type,
                        onClick = {
                            securityType = type
                            if (type == "Open") password = ""
                        },
                        label = { Text(type) },
                        shape = RoundedCornerShape(10.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Cyan400.copy(alpha = 0.2f),
                            selectedLabelColor = Cyan400
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Category Selector
            Text(
                text = "Category / Tag",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) },
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Frequency Band Selector
            Text(
                text = "Frequency Band",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                bands.forEach { b ->
                    FilterChip(
                        selected = band == b,
                        onClick = { band = b },
                        label = { Text(b) },
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Router Gateway & Admin Details (Collapsible or Clean Fields)
            Text(
                text = "Gateway & Technical Info (Optional)",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = routerAdminIp,
                    onValueChange = { routerAdminIp = it },
                    label = { Text("Router IP") },
                    placeholder = { Text("192.168.1.1") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                OutlinedTextField(
                    value = pinWps,
                    onValueChange = { pinWps = it },
                    label = { Text("WPS PIN") },
                    placeholder = { Text("12345678") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = routerAdminPassword,
                onValueChange = { routerAdminPassword = it },
                label = { Text("Router Admin Password") },
                placeholder = { Text("Admin credentials for router gateway") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Notes
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes & Location Details") },
                placeholder = { Text("e.g. Master bedroom mesh node, 500 Mbps fiber") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Checkbox options
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = isHidden,
                    onCheckedChange = { isHidden = it }
                )
                Text(
                    text = "Hidden SSID Network",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Save & Cancel Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Cancel")
                }

                Button(
                    onClick = {
                        if (ssid.isBlank()) {
                            ssidError = "SSID name is required"
                            return@Button
                        }
                        val entry = (existingEntry ?: WifiEntry(ssid = ssid.trim(), password = password))
                            .copy(
                                ssid = ssid.trim(),
                                password = password,
                                securityType = securityType,
                                category = category,
                                band = band,
                                notes = notes.trim(),
                                routerAdminIp = routerAdminIp.trim(),
                                routerAdminPassword = routerAdminPassword.trim(),
                                pinWps = pinWps.trim(),
                                isHidden = isHidden,
                                isFavorite = isFavorite,
                                updatedAt = System.currentTimeMillis()
                            )
                        onSave(entry)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("save_wifi_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Cyan400, contentColor = MaterialTheme.colorScheme.onPrimary)
                ) {
                    Text(if (existingEntry == null) "Add to Dictionary" else "Update Network", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
