package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.IpaDownloadRecord
import com.example.model.IpaDownloadStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

private val Context.ipaVaultDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "idroid_ipa_vault"
)

class IpaVaultRepository(private val context: Context) {

    private object Keys {
        val RECORDS_JSON = stringPreferencesKey("ipa_records_json")
    }

    val recordsFlow: Flow<List<IpaDownloadRecord>> = context.ipaVaultDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            decodeRecords(prefs[Keys.RECORDS_JSON].orEmpty())
        }

    suspend fun upsertRecord(record: IpaDownloadRecord) {
        context.ipaVaultDataStore.edit { prefs ->
            val list = decodeRecords(prefs[Keys.RECORDS_JSON].orEmpty()).toMutableList()
            val index = list.indexOfFirst { it.id == record.id }
            if (index >= 0) {
                list[index] = record
            } else {
                list.add(0, record)
            }
            prefs[Keys.RECORDS_JSON] = encodeRecords(list)
        }
    }

    suspend fun updateRecords(transform: (List<IpaDownloadRecord>) -> List<IpaDownloadRecord>) {
        context.ipaVaultDataStore.edit { prefs ->
            val current = decodeRecords(prefs[Keys.RECORDS_JSON].orEmpty())
            prefs[Keys.RECORDS_JSON] = encodeRecords(transform(current))
        }
    }

    suspend fun removeRecord(id: String) {
        context.ipaVaultDataStore.edit { prefs ->
            val filtered = decodeRecords(prefs[Keys.RECORDS_JSON].orEmpty()).filterNot { it.id == id }
            prefs[Keys.RECORDS_JSON] = encodeRecords(filtered)
        }
    }

    private fun encodeRecords(records: List<IpaDownloadRecord>): String {
        val array = JSONArray()
        records.forEach { rec ->
            val obj = JSONObject().apply {
                put("id", rec.id)
                put("fileName", rec.fileName)
                put("sourceUrl", rec.sourceUrl)
                put("downloadManagerId", rec.downloadManagerId)
                put("status", rec.status.name)
                put("bytesDownloaded", rec.bytesDownloaded)
                put("totalBytes", rec.totalBytes)
                put("bundleId", rec.bundleId ?: "")
                put("version", rec.version ?: "")
                put("appDisplayName", rec.appDisplayName ?: "")
                put("createdAtMillis", rec.createdAtMillis)
            }
            array.put(obj)
        }
        return array.toString()
    }

    private fun decodeRecords(raw: String): List<IpaDownloadRecord> {
        if (raw.isBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    val statusName = obj.optString("status", IpaDownloadStatus.PENDING.name)
                    val status = IpaDownloadStatus.entries.firstOrNull { it.name == statusName }
                        ?: IpaDownloadStatus.PENDING
                    add(
                        IpaDownloadRecord(
                            id = obj.optString("id"),
                            fileName = obj.optString("fileName"),
                            sourceUrl = obj.optString("sourceUrl"),
                            downloadManagerId = obj.optLong("downloadManagerId", -1L),
                            status = status,
                            bytesDownloaded = obj.optLong("bytesDownloaded", 0L),
                            totalBytes = obj.optLong("totalBytes", -1L),
                            bundleId = obj.optString("bundleId").ifBlank { null },
                            version = obj.optString("version").ifBlank { null },
                            appDisplayName = obj.optString("appDisplayName").ifBlank { null },
                            createdAtMillis = obj.optLong("createdAtMillis", System.currentTimeMillis()),
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
