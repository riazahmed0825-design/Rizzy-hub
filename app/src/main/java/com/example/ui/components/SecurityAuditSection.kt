package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GppBad
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.GppMaybe
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.WifiEntry
import com.example.ui.theme.Amber500
import com.example.ui.theme.Cyan400
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Rose400
import com.example.ui.theme.Slate800
import com.example.util.PasswordSecurityUtils
import com.example.util.PasswordStrength

@Composable
fun SecurityAuditSection(
    entries: List<WifiEntry>,
    onSelectEntry: (WifiEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val auditResults = remember(entries) {
        val weakList = mutableListOf<Pair<WifiEntry, String>>()
        val openList = mutableListOf<WifiEntry>()
        val wepList = mutableListOf<WifiEntry>()
        var totalScore = 0

        for (entry in entries) {
            val analysis = PasswordSecurityUtils.analyzePassword(entry.password)
            totalScore += analysis.score

            if (entry.securityType.contains("Open", ignoreCase = true) || entry.password.isEmpty()) {
                openList.add(entry)
            } else if (entry.securityType.contains("WEP", ignoreCase = true)) {
                wepList.add(entry)
            } else if (analysis.strength == PasswordStrength.WEAK || analysis.strength == PasswordStrength.VERY_WEAK) {
                weakList.add(Pair(entry, "Weak password complexity (${analysis.entropyBits} bits)"))
            }
        }

        val averageScore = if (entries.isNotEmpty()) totalScore / entries.size else 100
        Triple(averageScore, weakList, Pair(openList, wepList))
    }

    val healthScore = auditResults.first
    val weakEntries = auditResults.second
    val openEntries = auditResults.third.first
    val wepEntries = auditResults.third.second

    val healthColor = when {
        healthScore >= 80 -> Emerald400
        healthScore >= 50 -> Amber500
        else -> Rose400
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Security Audit & Vault Health",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Automated analysis of your saved Wi-Fi networks and password vulnerability risks.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Vault Health Score Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("security_audit_score_card"),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(healthColor.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (healthScore >= 75) Icons.Default.GppGood else if (healthScore >= 50) Icons.Default.GppMaybe else Icons.Default.GppBad,
                            contentDescription = null,
                            tint = healthColor,
                            modifier = Modifier.size(44.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "$healthScore%",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = healthColor
                    )

                    Text(
                        text = when {
                            healthScore >= 80 -> "Excellent Vault Security"
                            healthScore >= 60 -> "Good Security (A few weak items)"
                            else -> "Vulnerabilities Detected"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    LinearProgressIndicator(
                        progress = { (healthScore / 100f).coerceIn(0.05f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = healthColor,
                        trackColor = MaterialTheme.colorScheme.surface
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Stats Grid Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        AuditStatItem(label = "Total Networks", value = "${entries.size}", color = Cyan400)
                        AuditStatItem(label = "Weak Passwords", value = "${weakEntries.size}", color = if (weakEntries.isEmpty()) Emerald400 else Rose400)
                        AuditStatItem(label = "Open Networks", value = "${openEntries.size}", color = if (openEntries.isEmpty()) Emerald400 else Amber500)
                    }
                }
            }
        }

        // Actionable Vulnerability List
        if (weakEntries.isNotEmpty() || openEntries.isNotEmpty() || wepEntries.isNotEmpty()) {
            item {
                Text(
                    text = "Vulnerabilities & Recommendations",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Rose400
                )
            }

            items(openEntries) { entry ->
                VulnerabilityCard(
                    title = "Open Network: ${entry.ssid}",
                    subtitle = "Unencrypted network. Traffic can be intercepted without a password.",
                    severityColor = Rose400,
                    onClick = { onSelectEntry(entry) }
                )
            }

            items(wepEntries) { entry ->
                VulnerabilityCard(
                    title = "Obsolete Protocol: ${entry.ssid}",
                    subtitle = "Uses legacy WEP encryption, which can be broken in minutes. Upgrade to WPA2/WPA3.",
                    severityColor = Rose400,
                    onClick = { onSelectEntry(entry) }
                )
            }

            items(weakEntries) { pair ->
                val (entry, issue) = pair
                VulnerabilityCard(
                    title = "Weak Password: ${entry.ssid}",
                    subtitle = issue,
                    severityColor = Amber500,
                    onClick = { onSelectEntry(entry) }
                )
            }
        } else {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Emerald400.copy(alpha = 0.1f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Emerald400,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "All Saved Networks Are Secure!",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Emerald400
                            )
                            Text(
                                text = "No weak passwords or obsolete encryption protocols detected in your vault.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Wi-Fi Best Practices Tips
        item {
            Text(
                text = "Wi-Fi Security Tips",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SecurityTipItem(
                        title = "Use WPA3-SAE or WPA2-AES",
                        desc = "WPA3 provides bulletproof protection against offline dictionary attacks even if the password is simple."
                    )
                    SecurityTipItem(
                        title = "Separate IoT / Smart Home Devices",
                        desc = "Keep smart TVs, bulbs, and cameras on a dedicated 2.4GHz guest VLAN."
                    )
                    SecurityTipItem(
                        title = "Disable WPS PIN on Router",
                        desc = "WPS (Wi-Fi Protected Setup) PIN is susceptible to brute-force attacks within hours."
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AuditStatItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun VulnerabilityCard(
    title: String,
    subtitle: String,
    severityColor: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(severityColor)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.Default.ArrowForward,
                contentDescription = "Fix",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun SecurityTipItem(title: String, desc: String) {
    Column {
        Text(
            text = "• $title",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = Cyan400
        )
        Text(
            text = desc,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 12.dp)
        )
    }
}
