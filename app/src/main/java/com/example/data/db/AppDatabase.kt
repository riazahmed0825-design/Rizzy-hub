package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.WifiEntry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [WifiEntry::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun wifiDao(): WifiDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "wifi_dictionary_db"
                )
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateInitialDictionary(database.wifiDao())
                    }
                }
            }
        }

        private suspend fun populateInitialDictionary(dao: WifiDao) {
            val initialList = listOf(
                WifiEntry(
                    ssid = "Home_Fiber_Ultra_5G",
                    password = "Sky#Falcon9@HyperNet",
                    securityType = "WPA3-SAE",
                    category = "Home",
                    band = "5 GHz",
                    notes = "Main living room router. Gigabit speed. IPv6 enabled.",
                    isFavorite = true,
                    isHidden = false,
                    routerAdminIp = "192.168.1.1",
                    routerAdminPassword = "admin_super_pass",
                    pinWps = "83749201"
                ),
                WifiEntry(
                    ssid = "Nomad_Coffee_Roasters_Guest",
                    password = "FreshBrew2024!",
                    securityType = "WPA2-PSK",
                    category = "Coffee Shop",
                    band = "Dual Band (2.4/5 GHz)",
                    notes = "Corner seat next to power outlets. 120 Mbps download.",
                    isFavorite = true,
                    isHidden = false,
                    routerAdminIp = "192.168.0.1",
                    routerAdminPassword = "",
                    pinWps = ""
                ),
                WifiEntry(
                    ssid = "CyberCorp_Secure_HQ",
                    password = "Vortex!Shield#9824$",
                    securityType = "WPA2-PSK",
                    category = "Work",
                    band = "6 GHz (Wi-Fi 6E)",
                    notes = "Building 4, 3rd floor office. VPN required for internal servers.",
                    isFavorite = false,
                    isHidden = false,
                    routerAdminIp = "10.0.0.1",
                    routerAdminPassword = "",
                    pinWps = ""
                ),
                WifiEntry(
                    ssid = "IoT_Smart_Automation",
                    password = "bulb_sensor_gate_88",
                    securityType = "WPA2-PSK",
                    category = "IoT",
                    band = "2.4 GHz",
                    notes = "Dedicated 2.4GHz VLAN for smart bulbs, robot vacuum & cameras.",
                    isFavorite = false,
                    isHidden = true,
                    routerAdminIp = "192.168.1.254",
                    routerAdminPassword = "admin",
                    pinWps = ""
                ),
                WifiEntry(
                    ssid = "Metro_Airport_Free_WiFi",
                    password = "",
                    securityType = "Open",
                    category = "Public",
                    band = "Dual Band (2.4/5 GHz)",
                    notes = "Captive portal login. Valid for 2 hours per session.",
                    isFavorite = false,
                    isHidden = false,
                    routerAdminIp = "192.168.50.1",
                    routerAdminPassword = "",
                    pinWps = ""
                )
            )
            dao.insertAll(initialList)
        }
    }
}
