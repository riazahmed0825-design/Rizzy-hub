package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wifi_entries")
data class WifiEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val ssid: String,
    val password: String,
    val securityType: String = "WPA2-PSK", // WPA3-SAE, WPA2-PSK, WPA/WPA2, WEP, Open
    val category: String = "Home", // Home, Work, Coffee Shop, Travel, Friends, IoT, Public, Other
    val band: String = "Dual Band (2.4/5 GHz)", // 2.4 GHz, 5 GHz, 6 GHz (Wi-Fi 6E), Dual Band, Other
    val notes: String = "",
    val isFavorite: Boolean = false,
    val isHidden: Boolean = false,
    val routerAdminIp: String = "192.168.1.1",
    val routerAdminPassword: String = "",
    val pinWps: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
