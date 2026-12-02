/*
 * LumaNest — All-in-One Offline Baby Companion
 * Copyright (c) Official Melock (https://officialmelock.github.io/)
 */
package io.github.officialmelock.lumanest.core

import android.content.Context
import android.net.Uri
import io.github.officialmelock.lumanest.data.local.CareLogEntity
import io.github.officialmelock.lumanest.data.local.CheckupRecordEntity
import io.github.officialmelock.lumanest.data.local.ChildEntity
import io.github.officialmelock.lumanest.data.local.FeedingEntryEntity
import io.github.officialmelock.lumanest.data.local.GrowthEntryEntity
import io.github.officialmelock.lumanest.data.local.HealthLogEntity
import io.github.officialmelock.lumanest.data.local.IllnessEpisodeEntity
import io.github.officialmelock.lumanest.data.local.LumaNestDatabase
import io.github.officialmelock.lumanest.data.local.ToothRecordEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

/**
 * 100% offline JSON backup & restore via Android Storage Access Framework (SAF).
 */
object BackupManager {

    suspend fun exportToUri(context: Context, db: LumaNestDatabase, uri: Uri): Result<Int> =
        withContext(Dispatchers.IO) {
            runCatching {
                val children = db.childDao().getAll()
                val root = JSONObject().apply {
                    put("app", BrandIdentity.APP_NAME)
                    put("copyright", BrandIdentity.COPYRIGHT_SHORT)
                    put("schemaVersion", 1)
                    put("exportedAtMillis", System.currentTimeMillis())

                    put("children", JSONArray().apply {
                        children.forEach { c ->
                            put(JSONObject().apply {
                                put("id", c.id)
                                put("name", c.name)
                                put("birthDateEpochDay", c.birthDateEpochDay)
                                put("birthTimeMinutes", c.birthTimeMinutes)
                                put("gender", c.gender)
                                put("birthWeightGrams", c.birthWeightGrams)
                                put("birthHeightCm", c.birthHeightCm.toDouble())
                                put("birthHeadCm", c.birthHeadCm.toDouble())
                                put("bloodType", c.bloodType)
                                put("allergies", c.allergies)
                                put("pediatricianName", c.pediatricianName)
                                put("pediatricianPhone", c.pediatricianPhone)
                                put("pediatricianAddress", c.pediatricianAddress)
                                put("notes", c.notes)
                                put("accentStyle", c.accentStyle)
                                put("photoPath", c.photoPath)
                                put("createdAtMillis", c.createdAtMillis)
                            })
                        }
                    })

                    put("growth", JSONArray().apply {
                        db.growthDao().getAll().forEach { g ->
                            put(JSONObject().apply {
                                put("childId", g.childId)
                                put("dateEpochDay", g.dateEpochDay)
                                if (g.weightGrams != null) put("weightGrams", g.weightGrams)
                                if (g.heightCm != null) put("heightCm", g.heightCm.toDouble())
                                if (g.headCircumferenceCm != null) put("headCircumferenceCm", g.headCircumferenceCm.toDouble())
                                put("note", g.note)
                            })
                        }
                    })

                    put("episodes", JSONArray().apply {
                        db.healthDao().getAllEpisodes().forEach { e ->
                            put(JSONObject().apply {
                                put("childId", e.childId)
                                put("title", e.title)
                                put("symptoms", e.symptoms)
                                put("startTimeMillis", e.startTimeMillis)
                                if (e.endTimeMillis != null) put("endTimeMillis", e.endTimeMillis)
                                put("severity", e.severity)
                                put("notes", e.notes)
                            })
                        }
                    })

                    put("healthLogs", JSONArray().apply {
                        db.healthDao().getAllLogs().forEach { h ->
                            put(JSONObject().apply {
                                put("childId", h.childId)
                                put("timestampMillis", h.timestampMillis)
                                put("type", h.type)
                                if (h.temperatureCelsius != null) put("temperatureCelsius", h.temperatureCelsius.toDouble())
                                put("medicationName", h.medicationName)
                                put("activeIngredient", h.activeIngredient)
                                put("dosageAmount", h.dosageAmount)
                                put("dosageUnit", h.dosageUnit)
                                if (h.nextDoseTimeMillis != null) put("nextDoseTimeMillis", h.nextDoseTimeMillis)
                                put("notes", h.notes)
                            })
                        }
                    })

                    put("feedings", JSONArray().apply {
                        db.feedingDao().getAll().forEach { f ->
                            put(JSONObject().apply {
                                put("childId", f.childId)
                                put("timestampMillis", f.timestampMillis)
                                put("type", f.type)
                                put("durationSeconds", f.durationSeconds)
                                put("amountMl", f.amountMl)
                                put("foodItems", f.foodItems)
                                put("reaction", f.reaction)
                                put("notes", f.notes)
                            })
                        }
                    })

                    put("careLogs", JSONArray().apply {
                        db.careLogDao().getAll().forEach { cl ->
                            put(JSONObject().apply {
                                put("childId", cl.childId)
                                put("startTimeMillis", cl.startTimeMillis)
                                if (cl.endTimeMillis != null) put("endTimeMillis", cl.endTimeMillis)
                                put("kind", cl.kind)
                                put("detail", cl.detail)
                                put("notes", cl.notes)
                            })
                        }
                    })

                    put("checkups", JSONArray().apply {
                        db.checkupDao().getAll().forEach { ch ->
                            put(JSONObject().apply {
                                put("childId", ch.childId)
                                put("scheduleCode", ch.scheduleCode)
                                put("category", ch.category)
                                put("status", ch.status)
                                if (ch.scheduledDateEpochDay != null) put("scheduledDateEpochDay", ch.scheduledDateEpochDay)
                                if (ch.completedDateEpochDay != null) put("completedDateEpochDay", ch.completedDateEpochDay)
                                put("doctorName", ch.doctorName)
                                put("batchNumber", ch.batchNumber)
                                put("notes", ch.notes)
                            })
                        }
                    })

                    put("teeth", JSONArray().apply {
                        db.toothDao().getAll().forEach { t ->
                            put(JSONObject().apply {
                                put("childId", t.childId)
                                put("toothCode", t.toothCode)
                                put("eruptedDateEpochDay", t.eruptedDateEpochDay)
                                put("notes", t.notes)
                            })
                        }
                    })
                }

                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(root.toString(2).toByteArray(Charsets.UTF_8))
                } ?: error("Could not open backup output stream")
                children.size
            }
        }

    suspend fun importFromUri(context: Context, db: LumaNestDatabase, uri: Uri): Result<Int> =
        withContext(Dispatchers.IO) {
            runCatching {
                val jsonStr = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    ?: error("Could not open backup file")
                val root = JSONObject(jsonStr)
                val childrenArr = root.optJSONArray("children") ?: JSONArray()
                val idMap = mutableMapOf<Long, Long>()

                for (i in 0 until childrenArr.length()) {
                    val o = childrenArr.getJSONObject(i)
                    val oldId = o.optLong("id", i.toLong())
                    val newId = db.childDao().insert(
                        ChildEntity(
                            name = o.optString("name", "Baby"),
                            birthDateEpochDay = o.optLong("birthDateEpochDay"),
                            birthTimeMinutes = o.optInt("birthTimeMinutes", 480),
                            gender = o.optString("gender", "NEUTRAL"),
                            birthWeightGrams = o.optInt("birthWeightGrams", 3400),
                            birthHeightCm = o.optDouble("birthHeightCm", 51.0).toFloat(),
                            birthHeadCm = o.optDouble("birthHeadCm", 35.0).toFloat(),
                            bloodType = o.optString("bloodType", ""),
                            allergies = o.optString("allergies", ""),
                            pediatricianName = o.optString("pediatricianName", ""),
                            pediatricianPhone = o.optString("pediatricianPhone", ""),
                            pediatricianAddress = o.optString("pediatricianAddress", ""),
                            notes = o.optString("notes", ""),
                            accentStyle = o.optString("accentStyle", "SAGE"),
                            photoPath = o.optString("photoPath", "").takeIf { it.isNotBlank() && java.io.File(it).exists() } ?: "",
                            createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis())
                        )
                    )
                    idMap[oldId] = newId
                }

                val growthArr = root.optJSONArray("growth") ?: JSONArray()
                for (i in 0 until growthArr.length()) {
                    val o = growthArr.getJSONObject(i)
                    val newChildId = idMap[o.optLong("childId")] ?: continue
                    db.growthDao().insert(
                        GrowthEntryEntity(
                            childId = newChildId,
                            dateEpochDay = o.optLong("dateEpochDay"),
                            weightGrams = if (o.has("weightGrams")) o.optInt("weightGrams") else null,
                            heightCm = if (o.has("heightCm")) o.optDouble("heightCm").toFloat() else null,
                            headCircumferenceCm = if (o.has("headCircumferenceCm")) o.optDouble("headCircumferenceCm").toFloat() else null,
                            note = o.optString("note", "")
                        )
                    )
                }

                val epArr = root.optJSONArray("episodes") ?: JSONArray()
                for (i in 0 until epArr.length()) {
                    val o = epArr.getJSONObject(i)
                    val newChildId = idMap[o.optLong("childId")] ?: continue
                    db.healthDao().insertEpisode(
                        IllnessEpisodeEntity(
                            childId = newChildId,
                            title = o.optString("title", ""),
                            symptoms = o.optString("symptoms", ""),
                            startTimeMillis = o.optLong("startTimeMillis"),
                            endTimeMillis = if (o.has("endTimeMillis")) o.optLong("endTimeMillis") else null,
                            severity = o.optString("severity", "MODERATE"),
                            notes = o.optString("notes", "")
                        )
                    )
                }

                val logsArr = root.optJSONArray("healthLogs") ?: JSONArray()
                for (i in 0 until logsArr.length()) {
                    val o = logsArr.getJSONObject(i)
                    val newChildId = idMap[o.optLong("childId")] ?: continue
                    db.healthDao().insertLog(
                        HealthLogEntity(
                            childId = newChildId,
                            timestampMillis = o.optLong("timestampMillis"),
                            type = o.optString("type", "SYMPTOM"),
                            temperatureCelsius = if (o.has("temperatureCelsius")) o.optDouble("temperatureCelsius").toFloat() else null,
                            medicationName = o.optString("medicationName", ""),
                            activeIngredient = o.optString("activeIngredient", ""),
                            dosageAmount = o.optString("dosageAmount", ""),
                            dosageUnit = o.optString("dosageUnit", "ml"),
                            nextDoseTimeMillis = if (o.has("nextDoseTimeMillis")) o.optLong("nextDoseTimeMillis") else null,
                            notes = o.optString("notes", "")
                        )
                    )
                }

                val feedArr = root.optJSONArray("feedings") ?: JSONArray()
                for (i in 0 until feedArr.length()) {
                    val o = feedArr.getJSONObject(i)
                    val newChildId = idMap[o.optLong("childId")] ?: continue
                    db.feedingDao().insert(
                        FeedingEntryEntity(
                            childId = newChildId,
                            timestampMillis = o.optLong("timestampMillis"),
                            type = o.optString("type", "BOTTLE_FORMULA"),
                            durationSeconds = o.optInt("durationSeconds", 0),
                            amountMl = o.optInt("amountMl", 0),
                            foodItems = o.optString("foodItems", ""),
                            reaction = o.optString("reaction", "NONE"),
                            notes = o.optString("notes", "")
                        )
                    )
                }

                val careArr = root.optJSONArray("careLogs") ?: JSONArray()
                for (i in 0 until careArr.length()) {
                    val o = careArr.getJSONObject(i)
                    val newChildId = idMap[o.optLong("childId")] ?: continue
                    db.careLogDao().insert(
                        CareLogEntity(
                            childId = newChildId,
                            startTimeMillis = o.optLong("startTimeMillis"),
                            endTimeMillis = if (o.has("endTimeMillis")) o.optLong("endTimeMillis") else null,
                            kind = o.optString("kind", "DIAPER_WET"),
                            detail = o.optString("detail", ""),
                            notes = o.optString("notes", "")
                        )
                    )
                }

                val checkArr = root.optJSONArray("checkups") ?: JSONArray()
                for (i in 0 until checkArr.length()) {
                    val o = checkArr.getJSONObject(i)
                    val newChildId = idMap[o.optLong("childId")] ?: continue
                    db.checkupDao().upsert(
                        CheckupRecordEntity(
                            childId = newChildId,
                            scheduleCode = o.optString("scheduleCode"),
                            category = o.optString("category", "U_CHECKUP"),
                            status = o.optString("status", "DONE"),
                            scheduledDateEpochDay = if (o.has("scheduledDateEpochDay")) o.optLong("scheduledDateEpochDay") else null,
                            completedDateEpochDay = if (o.has("completedDateEpochDay")) o.optLong("completedDateEpochDay") else null,
                            doctorName = o.optString("doctorName", ""),
                            batchNumber = o.optString("batchNumber", ""),
                            notes = o.optString("notes", "")
                        )
                    )
                }

                val teethArr = root.optJSONArray("teeth") ?: JSONArray()
                for (i in 0 until teethArr.length()) {
                    val o = teethArr.getJSONObject(i)
                    val newChildId = idMap[o.optLong("childId")] ?: continue
                    db.toothDao().upsert(
                        ToothRecordEntity(
                            childId = newChildId,
                            toothCode = o.optString("toothCode"),
                            eruptedDateEpochDay = o.optLong("eruptedDateEpochDay"),
                            notes = o.optString("notes", "")
                        )
                    )
                }

                idMap.size
            }
        }
}
