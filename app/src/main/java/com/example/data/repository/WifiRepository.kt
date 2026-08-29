package com.example.data.repository

import com.example.data.db.WifiDao
import com.example.data.model.WifiEntry
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

class WifiRepository(private val wifiDao: WifiDao) {

    val allEntries: Flow<List<WifiEntry>> = wifiDao.getAllEntries()
    val favoriteEntries: Flow<List<WifiEntry>> = wifiDao.getFavoriteEntries()

    fun searchEntries(query: String): Flow<List<WifiEntry>> = wifiDao.searchEntries(query)
    fun getEntriesByCategory(category: String): Flow<List<WifiEntry>> = wifiDao.getEntriesByCategory(category)
    fun getEntryById(id: Long): Flow<WifiEntry?> = wifiDao.getEntryById(id)

    suspend fun insert(entry: WifiEntry): Long = wifiDao.insert(entry)
    suspend fun insertAll(entries: List<WifiEntry>) = wifiDao.insertAll(entries)
    suspend fun update(entry: WifiEntry) = wifiDao.update(entry)
    suspend fun delete(entry: WifiEntry) = wifiDao.delete(entry)
    suspend fun deleteById(id: Long) = wifiDao.deleteById(id)

    fun exportToJson(entries: List<WifiEntry>): String {
        val jsonArray = JSONArray()
        for (entry in entries) {
            val obj = JSONObject().apply {
                put("ssid", entry.ssid)
                put("password", entry.password)
                put("securityType", entry.securityType)
                put("category", entry.category)
                put("band", entry.band)
                put("notes", entry.notes)
                put("isFavorite", entry.isFavorite)
                put("isHidden", entry.isHidden)
                put("routerAdminIp", entry.routerAdminIp)
                put("routerAdminPassword", entry.routerAdminPassword)
                put("pinWps", entry.pinWps)
                put("createdAt", entry.createdAt)
                put("updatedAt", entry.updatedAt)
            }
            jsonArray.put(obj)
        }
        return jsonArray.toString(2)
    }

    fun parseFromJson(jsonString: String): List<WifiEntry> {
        val result = mutableListOf<WifiEntry>()
        val array = JSONArray(jsonString)
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val entry = WifiEntry(
                ssid = obj.optString("ssid", "Unknown Network"),
                password = obj.optString("password", ""),
                securityType = obj.optString("securityType", "WPA2-PSK"),
                category = obj.optString("category", "Home"),
                band = obj.optString("band", "Dual Band (2.4/5 GHz)"),
                notes = obj.optString("notes", ""),
                isFavorite = obj.optBoolean("isFavorite", false),
                isHidden = obj.optBoolean("isHidden", false),
                routerAdminIp = obj.optString("routerAdminIp", "192.168.1.1"),
                routerAdminPassword = obj.optString("routerAdminPassword", ""),
                pinWps = obj.optString("pinWps", ""),
                createdAt = obj.optLong("createdAt", System.currentTimeMillis()),
                updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
            )
            result.add(entry)
        }
        return result
    }
}
