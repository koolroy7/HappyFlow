package com.example.data

import com.example.backup.BackupCrypto
import com.example.data.db.DailyLogDao
import com.example.data.db.DailyLogEntity
import com.example.domain.BloodGroup
import com.example.domain.CycleConfig
import com.example.domain.CycleDate
import com.example.domain.DailyLog
import com.example.domain.FlowLevel
import com.example.domain.MoodTag
import com.example.domain.SymptomTag
import com.example.domain.UserProfile
import com.example.security.CryptoManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * Single source of truth mediating between Room (encrypted ciphertext blobs),
 * Android Keystore AES-256-GCM encryption, and DataStore preferences.
 */
class CycleRepository(
    private val dao: DailyLogDao,
    private val crypto: CryptoManager,
    val prefs: PreferencesStore
) {
    val logsFlow: Flow<List<DailyLog>> = dao.observeAll()
        .map { entities -> entities.mapNotNull { decryptEntity(it) } }
        .catch { emit(emptyList()) }
        .flowOn(Dispatchers.IO)

    suspend fun saveLog(log: DailyLog) = withContext(Dispatchers.IO) {
        if (!log.hasContent) {
            dao.deleteByEpochDay(log.date.toEpochDay())
        } else {
            dao.upsert(encryptLog(log))
        }
    }

    suspend fun savePeriodStart(startDate: CycleDate, periodLength: Int) = withContext(Dispatchers.IO) {
        val count = periodLength.coerceIn(1, 10)
        val entities = (0 until count).map { offset ->
            val date = startDate.plusDays(offset)
            val defaultFlow = when {
                offset == 0 -> FlowLevel.MEDIUM
                offset == 1 && count >= 3 -> FlowLevel.HEAVY
                offset >= count - 1 -> FlowLevel.LIGHT
                else -> FlowLevel.MEDIUM
            }
            val existing = dao.getByEpochDay(date.toEpochDay())?.let { decryptEntity(it) }
            val preservedFlow = if (existing?.flow?.isPeriodBleeding == true) {
                existing.flow
            } else {
                defaultFlow
            }
            val updated = (existing ?: DailyLog(date = date)).copy(
                flow = preservedFlow,
                updatedAtMillis = System.currentTimeMillis()
            )
            encryptLog(updated)
        }
        dao.upsertAll(entities)
    }

    suspend fun incrementWater(date: CycleDate, delta: Int = 1) = withContext(Dispatchers.IO) {
        val existing = dao.getByEpochDay(date.toEpochDay())?.let { decryptEntity(it) }
        val base = existing ?: DailyLog(date = date)
        val nextWater = (base.waterGlasses + delta).coerceIn(0, 20)
        saveLog(base.copy(waterGlasses = nextWater, updatedAtMillis = System.currentTimeMillis()))
    }

    suspend fun deleteLog(date: CycleDate) = withContext(Dispatchers.IO) {
        dao.deleteByEpochDay(date.toEpochDay())
    }

    suspend fun togglePeriodDay(date: CycleDate, defaultFlow: FlowLevel = FlowLevel.MEDIUM) =
        withContext(Dispatchers.IO) {
            val existing = dao.getByEpochDay(date.toEpochDay())?.let { decryptEntity(it) }
            val nextLog = if (existing == null) {
                DailyLog(date = date, flow = defaultFlow)
            } else {
                val toggledFlow = if (existing.flow.isPeriodBleeding) FlowLevel.NONE else defaultFlow
                existing.copy(flow = toggledFlow, updatedAtMillis = System.currentTimeMillis())
            }
            saveLog(nextLog)
        }

    suspend fun exportJson(
        config: CycleConfig,
        displayName: String = "",
        profile: UserProfile? = null
    ): String = withContext(Dispatchers.Default) {
        val entities = dao.getAllOnce()
        val logs = entities.mapNotNull { decryptEntity(it) }
        val resolvedName = profile?.name?.takeIf { it.isNotBlank() } ?: displayName
        val root = JSONObject().apply {
            put("app", "MoonPhase")
            put("schemaVersion", 3)
            put("exportedAtMillis", System.currentTimeMillis())
            if (resolvedName.isNotBlank()) {
                put("displayName", resolvedName.trim().take(48))
            }
            if (profile != null) {
                put("profile", JSONObject().apply {
                    put("name", resolvedName.trim().take(48))
                    if (profile.ageYears != null) put("ageYears", profile.ageYears)
                    if (profile.dateOfBirthIso.isNotBlank()) put("dateOfBirthIso", profile.dateOfBirthIso)
                    if (profile.heightCm != null) put("heightCm", profile.heightCm.toDouble())
                    if (profile.weightKg != null) put("weightKg", profile.weightKg.toDouble())
                    put("bloodGroup", profile.bloodGroup.name)
                    put("dailyWaterGoal", profile.dailyWaterGoal)
                    put("medicalNotes", profile.medicalNotes)
                    put("useGooglePhoto", profile.useGooglePhoto)
                })
            }
            put("cycleConfig", JSONObject().apply {
                put("defaultCycleLength", config.defaultCycleLength)
                put("defaultPeriodLength", config.defaultPeriodLength)
                put("lutealPhaseLength", config.lutealPhaseLength)
            })
            val logsArray = JSONArray()
            logs.forEach { log ->
                logsArray.put(JSONObject().apply {
                    put("date", log.date.toIso())
                    put("flow", log.flow.name)
                    put("moods", JSONArray(log.moods.map { it.name }))
                    put("symptoms", JSONArray(log.symptoms.map { it.name }))
                    put("waterGlasses", log.waterGlasses)
                    put("sleepHours", log.sleepHours.toDouble())
                    if (log.basalTempCelsius != null) {
                        put("basalTempCelsius", log.basalTempCelsius.toDouble())
                    }
                    put("notes", log.notes)
                    put("updatedAtMillis", log.updatedAtMillis)
                })
            }
            put("logs", logsArray)
        }
        root.toString(2)
    }

    suspend fun exportJsonWithCount(
        config: CycleConfig,
        displayName: String = "",
        profile: UserProfile? = null
    ): Pair<String, Int> = withContext(Dispatchers.Default) {
        val count = dao.getAllOnce().size
        exportJson(config, displayName, profile) to count
    }

    suspend fun exportEncryptedBackup(
        config: CycleConfig,
        displayName: String,
        passphrase: String,
        profile: UserProfile? = null
    ): Pair<String, Int> = withContext(Dispatchers.Default) {
        val count = dao.getAllOnce().size
        val plaintext = exportJson(config, displayName, profile)
        val encrypted = BackupCrypto.encryptBackup(
            plaintextJson = plaintext,
            passphrase = passphrase,
            entryCount = count
        )
        encrypted to count
    }

    suspend fun importJson(jsonString: String): Int = withContext(Dispatchers.IO) {
        val cleaned = jsonString.trimStart('\uFEFF').trim()
        val root = JSONObject(cleaned)
        val logsArray = root.optJSONArray("logs")
            ?: throw IllegalArgumentException("Unrecognized MoonPhase backup format")
        val existingPrefs = prefs.preferences.first()
        val profileObj = root.optJSONObject("profile")
        if (profileObj != null) {
            val rawName = profileObj.optString("name", root.optString("displayName", "")).trim()
            val profileName = rawName.ifBlank { existingPrefs.displayName }
            val age = if (profileObj.has("ageYears") && !profileObj.isNull("ageYears")) {
                profileObj.optInt("ageYears").takeIf { it in 10..120 }
            } else null
            val heightCm = if (profileObj.has("heightCm") && !profileObj.isNull("heightCm")) {
                profileObj.optDouble("heightCm").toFloat().takeIf { it in 80f..250f }
            } else null
            val weightKg = if (profileObj.has("weightKg") && !profileObj.isNull("weightKg")) {
                profileObj.optDouble("weightKg").toFloat().takeIf { it in 20f..300f }
            } else null
            prefs.updateProfile(
                UserProfile(
                    name = profileName,
                    ageYears = age,
                    dateOfBirthIso = profileObj.optString("dateOfBirthIso", ""),
                    heightCm = heightCm,
                    weightKg = weightKg,
                    bloodGroup = BloodGroup.fromName(profileObj.optString("bloodGroup")),
                    dailyWaterGoal = profileObj.optInt("dailyWaterGoal", 8).coerceIn(4, 16),
                    medicalNotes = profileObj.optString("medicalNotes", "").take(500),
                    useGooglePhoto = profileObj.optBoolean("useGooglePhoto", false)
                )
            )
        } else {
            val restoredName = root.optString("displayName", "").trim()
            if (restoredName.isNotBlank()) {
                prefs.setDisplayName(restoredName)
            }
        }
        val configObj = root.optJSONObject("cycleConfig")
        if (configObj != null) {
            prefs.updateCycleConfig(
                CycleConfig(
                    defaultCycleLength = configObj.optInt("defaultCycleLength", 28).coerceIn(21, 45),
                    defaultPeriodLength = configObj.optInt("defaultPeriodLength", 5).coerceIn(2, 10),
                    lutealPhaseLength = configObj.optInt("lutealPhaseLength", 14).coerceIn(10, 16)
                )
            )
        }
        val imported = mutableListOf<DailyLogEntity>()
        for (i in 0 until logsArray.length()) {
            val obj = logsArray.optJSONObject(i) ?: continue
            val date = CycleDate.parseIso(obj.optString("date")) ?: continue
            val flow = FlowLevel.fromName(obj.optString("flow"))
            val moodList = obj.optJSONArray("moods")?.toStringList().orEmpty()
            val symptomList = obj.optJSONArray("symptoms")?.toStringList().orEmpty()
            val temp = if (obj.has("basalTempCelsius") && !obj.isNull("basalTempCelsius")) {
                obj.optDouble("basalTempCelsius").toFloat().takeIf { it in 34.0f..42.0f }
            } else null

            val log = DailyLog(
                date = date,
                flow = flow,
                moods = MoodTag.fromNames(moodList),
                symptoms = SymptomTag.fromNames(symptomList),
                waterGlasses = obj.optInt("waterGlasses", 0).coerceIn(0, 20),
                sleepHours = obj.optDouble("sleepHours", 0.0).toFloat().coerceIn(0f, 24f),
                basalTempCelsius = temp,
                notes = obj.optString("notes", "").take(2000),
                updatedAtMillis = obj.optLong("updatedAtMillis", System.currentTimeMillis())
            )
            if (log.hasContent) {
                imported.add(encryptLog(log))
            }
        }
        if (imported.isNotEmpty()) {
            dao.upsertAll(imported)
        }
        imported.size
    }

    suspend fun wipeAllDataAndDestroyKey() = withContext(Dispatchers.IO) {
        dao.deleteAll()
        prefs.clearAll()
        crypto.destroyKeyAndRegenerate()
    }

    private fun encryptLog(log: DailyLog): DailyLogEntity {
        val moodsJson = JSONArray(log.moods.map { it.name }).toString()
        val symptomsJson = JSONArray(log.symptoms.map { it.name }).toString()
        val wellnessJson = JSONObject().apply {
            put("water", log.waterGlasses)
            put("sleep", log.sleepHours.toDouble())
            if (log.basalTempCelsius != null) put("bbt", log.basalTempCelsius.toDouble())
        }.toString()

        return DailyLogEntity(
            epochDay = log.date.toEpochDay(),
            flowCipher = crypto.encrypt(log.flow.name),
            moodsCipher = crypto.encrypt(moodsJson),
            symptomsCipher = crypto.encrypt(symptomsJson),
            wellnessCipher = crypto.encrypt(wellnessJson),
            notesCipher = crypto.encrypt(log.notes),
            updatedAtMillis = log.updatedAtMillis
        )
    }

    private fun decryptEntity(entity: DailyLogEntity): DailyLog? {
        val flowPlain = crypto.decrypt(entity.flowCipher) ?: return null
        val moodsPlain = crypto.decrypt(entity.moodsCipher) ?: "[]"
        val symptomsPlain = crypto.decrypt(entity.symptomsCipher) ?: "[]"
        val wellnessPlain = crypto.decrypt(entity.wellnessCipher) ?: "{}"
        val notesPlain = crypto.decrypt(entity.notesCipher) ?: ""

        val moods = runCatching { JSONArray(moodsPlain).toStringList() }.getOrDefault(emptyList())
        val symptoms = runCatching { JSONArray(symptomsPlain).toStringList() }.getOrDefault(emptyList())
        val wellnessObj = runCatching { JSONObject(wellnessPlain) }.getOrNull()
        val water = wellnessObj?.optInt("water", 0) ?: 0
        val sleep = wellnessObj?.optDouble("sleep", 0.0)?.toFloat() ?: 0f
        val bbt = if (wellnessObj != null && wellnessObj.has("bbt") && !wellnessObj.isNull("bbt")) {
            wellnessObj.optDouble("bbt").toFloat()
        } else null

        return DailyLog(
            date = CycleDate.fromEpochDay(entity.epochDay),
            flow = FlowLevel.fromName(flowPlain),
            moods = MoodTag.fromNames(moods),
            symptoms = SymptomTag.fromNames(symptoms),
            waterGlasses = water,
            sleepHours = sleep,
            basalTempCelsius = bbt,
            notes = notesPlain,
            updatedAtMillis = entity.updatedAtMillis
        )
    }

    private fun JSONArray.toStringList(): List<String> = buildList {
        for (i in 0 until length()) {
            val value = optString(i)
            if (value.isNotBlank()) add(value)
        }
    }
}
