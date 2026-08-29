package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lan
import androidx.compose.material.icons.filled.Router
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.Amber500
import com.example.ui.theme.Cyan400
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Rose400
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class RouterIpInfo(
    val brand: String,
    val ip: String,
    val defaultUser: String,
    val defaultPass: String,
    val note: String
)

data class ProtocolInfo(
    val name: String,
    val rating: String,
    val ratingColor: Color,
    val encryption: String,
    val description: String
)

@Composable
fun RouterGuideSection(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var copiedIp by remember { mutableStateOf<String?>(null) }
    var selectedCategory by remember { mutableStateOf(0) } // 0: Router IPs, 1: Protocols, 2: Frequency Bands

    fun copyText(label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText(label, text)
        clipboard.setPrimaryClip(clip)
        copiedIp = text
        coroutineScope.launch {
            delay(2000)
            copiedIp = null
        }
    }

    val routerList = listOf(
        RouterIpInfo("TP-Link", "192.168.0.1", "admin", "admin", "Also accessible via tplinkwifi.net"),
        RouterIpInfo("Netgear", "192.168.1.1", "admin", "password", "Also routerlogin.net"),
        RouterIpInfo("ASUS", "192.168.1.1", "admin", "admin", "Also router.asus.com"),
        RouterIpInfo("Linksys", "192.168.1.1", "admin", "admin", "Also linksyssmartwifi.com"),
        RouterIpInfo("D-Link", "192.168.0.1", "admin", "(blank)", "Leave password empty by default"),
        RouterIpInfo("Huawei", "192.168.8.1", "admin", "admin", "Or 192.168.100.1 on GPON ONTs"),
        RouterIpInfo("Cisco / Comcast", "10.0.0.1", "admin", "password", "Common for Xfinity & commercial gateways"),
        RouterIpInfo("Google Nest WiFi", "192.168.86.1", "N/A", "Google Home App", "Configured exclusively via Google Home app"),
        RouterIpInfo("Ubiquiti UniFi", "192.168.1.1", "root", "ubnt", "UniFi OS console")
    )

    val protocolList = listOf(
        ProtocolInfo("WPA3-SAE (Personal)", "Best", Emerald400, "128-bit / 192-bit Galois", "Latest standard. Uses Simultaneous Authentication of Equals to prevent dictionary attacks."),
        ProtocolInfo("WPA2-PSK (AES)", "Standard", Cyan400, "128-bit AES-CCMP", "Most widely supported secure standard. Recommended for legacy device compatibility."),
        ProtocolInfo("WPA-TKIP", "Deprecated", Amber500, "RC4 / TKIP", "Vulnerable to Beck and Tews attacks. Disable TKIP in router settings."),
        ProtocolInfo("WEP (Wired Equivalent)", "Insecure", Rose400, "64/128-bit RC4", "Broken encryption. Can be cracked in under 3 minutes. Never use!"),
        ProtocolInfo("Open / Captive Portal", "Unencrypted", Rose400, "None", "All traffic is sent over the air in clear text unless HTTPS/VPN is used.")
    )

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Wi-Fi & Router Reference Dictionary",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Quick reference guide for default gateway IPs, security standards, and wireless bands.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Tab selection chips
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedCategory == 0,
                    onClick = { selectedCategory = 0 },
                    label = { Text("Default Router IPs") },
                    shape = RoundedCornerShape(12.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Cyan400.copy(alpha = 0.2f),
                        selectedLabelColor = Cyan400
                    )
                )
                FilterChip(
                    selected = selectedCategory == 1,
                    onClick = { selectedCategory = 1 },
                    label = { Text("Security Protocols") },
                    shape = RoundedCornerShape(12.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Cyan400.copy(alpha = 0.2f),
                        selectedLabelColor = Cyan400
                    )
                )
                FilterChip(
                    selected = selectedCategory == 2,
                    onClick = { selectedCategory = 2 },
                    label = { Text("Frequency Bands") },
                    shape = RoundedCornerShape(12.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Cyan400.copy(alpha = 0.2f),
                        selectedLabelColor = Cyan400
                    )
                )
            }
        }

        if (selectedCategory == 0) {
            item {
                Text(
                    text = "Popular Router Gateways & Default Credentials",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            items(routerList) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Router, contentDescription = null, tint = Cyan400, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = item.brand, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surface,
                                modifier = Modifier.clickable { copyText("IP", item.ip) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = item.ip,
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                                        fontWeight = FontWeight.Bold,
                                        color = Cyan400
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = if (copiedIp == item.ip) Icons.Default.Check else Icons.Default.ContentCopy,
                                        contentDescription = "Copy IP",
                                        tint = if (copiedIp == item.ip) Emerald400 else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text(
                                text = "User: ${item.defaultUser}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Pass: ${item.defaultPass}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = item.note,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        } else if (selectedCategory == 1) {
            item {
                Text(
                    text = "Wi-Fi Security Protocols Comparison",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            items(protocolList) { proto ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = proto.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = proto.ratingColor.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = proto.rating,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = proto.ratingColor,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Encryption: ${proto.encryption}",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Cyan400
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = proto.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            // Frequency Bands Details
            item {
                Text(
                    text = "Understanding Wi-Fi Frequency Bands",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                BandInfoCard(
                    title = "2.4 GHz Band (Long Range & IoT)",
                    range = "High (up to 45m / 150ft indoors)",
                    speed = "Up to 450-600 Mbps (Wi-Fi 4/6)",
                    penetration = "Excellent through concrete walls and solid doors",
                    useCase = "Best for smart bulbs, robot vacuums, security cameras, smart plugs, and large homes."
                )
            }

            item {
                BandInfoCard(
                    title = "5 GHz Band (High Speed & Low Latency)",
                    range = "Medium (up to 15m / 50ft indoors)",
                    speed = "Up to 1.3-4.8 Gbps (Wi-Fi 5/6)",
                    penetration = "Moderate (attenuated easily by brick/concrete)",
                    useCase = "Best for 4K video streaming, online gaming, Zoom video calls, and laptops."
                )
            }

            item {
                BandInfoCard(
                    title = "6 GHz Band (Wi-Fi 6E & Wi-Fi 7)",
                    range = "Short (line-of-sight / single room)",
                    speed = "Up to 9.6 - 46 Gbps ultra-low latency",
                    penetration = "Low (requires open space / mesh beacons)",
                    useCase = "Zero-interference dedicated bandwidth for VR headsets, heavy NAS transfers, and Gigabit fiber."
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun BandInfoCard(
    title: String,
    range: String,
    speed: String,
    penetration: String,
    useCase: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Sensors, contentDescription = null, tint = Cyan400, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

            Text(text = "• Speed: $speed", style = MaterialTheme.typography.bodySmall)
            Text(text = "• Coverage Range: $range", style = MaterialTheme.typography.bodySmall)
            Text(text = "• Wall Penetration: $penetration", style = MaterialTheme.typography.bodySmall)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Recommended for: $useCase",
                style = MaterialTheme.typography.bodySmall,
                color = Cyan400,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
