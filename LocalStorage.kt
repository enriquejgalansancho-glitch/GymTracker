package com.gymtracker.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class LocalStorage(context: Context) {

    private val prefs = context.getSharedPreferences("gymtracker_offline_db", Context.MODE_PRIVATE)

    fun loadRoutines(): List<WorkoutDay> {
        val raw = prefs.getString(KEY_ROUTINES, null)
        if (raw.isNullOrBlank()) {
            val defaults = DefaultRoutines.initialFiveDaySplit()
            saveRoutines(defaults)
            return defaults
        }
        return runCatching {
            val array = JSONArray(raw)
            List(array.length()) { i ->
                val dayObj = array.getJSONObject(i)
                val exArray = dayObj.getJSONArray("exercises")
                val exercises = List(exArray.length()) { j ->
                    val exObj = exArray.getJSONObject(j)
                    val setArray = exObj.getJSONArray("sets")
                    val sets = List(setArray.length()) { k ->
                        val sObj = setArray.getJSONObject(k)
                        SetEntry(
                            id = sObj.getString("id"),
                            weightKg = sObj.getDouble("weightKg"),
                            reps = sObj.getInt("reps"),
                            completed = sObj.getBoolean("completed")
                        )
                    }
                    ExerciseEntry(
                        id = exObj.getString("id"),
                        name = exObj.getString("name"),
                        muscleGroup = exObj.getString("muscleGroup"),
                        restSeconds = exObj.optInt("restSeconds", 90),
                        sets = sets
                    )
                }
                WorkoutDay(
                    id = dayObj.getString("id"),
                    title = dayObj.getString("title"),
                    subtitle = dayObj.getString("subtitle"),
                    exercises = exercises
                )
            }
        }.getOrElse {
            val defaults = DefaultRoutines.initialFiveDaySplit()
            saveRoutines(defaults)
            defaults
        }
    }

    fun saveRoutines(routines: List<WorkoutDay>) {
        val array = JSONArray()
        routines.forEach { day ->
            val dayObj = JSONObject()
                .put("id", day.id)
                .put("title", day.title)
                .put("subtitle", day.subtitle)
            val exArray = JSONArray()
            day.exercises.forEach { ex ->
                val exObj = JSONObject()
                    .put("id", ex.id)
                    .put("name", ex.name)
                    .put("muscleGroup", ex.muscleGroup)
                    .put("restSeconds", ex.restSeconds)
                val setArray = JSONArray()
                ex.sets.forEach { set ->
                    setArray.put(
                        JSONObject()
                            .put("id", set.id)
                            .put("weightKg", set.weightKg)
                            .put("reps", set.reps)
                            .put("completed", set.completed)
                    )
                }
                exObj.put("sets", setArray)
                exArray.put(exObj)
            }
            dayObj.put("exercises", exArray)
            array.put(dayObj)
        }
        prefs.edit().putString(KEY_ROUTINES, array.toString()).apply()
    }

    fun loadHistory(): List<WorkoutHistoryEntry> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            List(array.length()) { i ->
                val obj = array.getJSONObject(i)
                val exArray = obj.getJSONArray("exercises")
                val exercises = List(exArray.length()) { j ->
                    val exObj = exArray.getJSONObject(j)
                    val setArray = exObj.getJSONArray("sets")
                    val sets = List(setArray.length()) { k ->
                        val sObj = setArray.getJSONObject(k)
                        CompletedSetLog(
                            weightKg = sObj.getDouble("weightKg"),
                            reps = sObj.getInt("reps")
                        )
                    }
                    CompletedExerciseLog(
                        name = exObj.getString("name"),
                        muscleGroup = exObj.getString("muscleGroup"),
                        sets = sets
                    )
                }
                WorkoutHistoryEntry(
                    id = obj.getString("id"),
                    dayTitle = obj.getString("dayTitle"),
                    timestampMillis = obj.getLong("timestampMillis"),
                    durationSeconds = obj.getInt("durationSeconds"),
                    exercises = exercises
                )
            }
        }.getOrDefault(emptyList())
    }

    fun saveHistory(history: List<WorkoutHistoryEntry>) {
        val array = JSONArray()
        history.forEach { entry ->
            val obj = JSONObject()
                .put("id", entry.id)
                .put("dayTitle", entry.dayTitle)
                .put("timestampMillis", entry.timestampMillis)
                .put("durationSeconds", entry.durationSeconds)
            val exArray = JSONArray()
            entry.exercises.forEach { ex ->
                val exObj = JSONObject()
                    .put("name", ex.name)
                    .put("muscleGroup", ex.muscleGroup)
                val setArray = JSONArray()
                ex.sets.forEach { s ->
                    setArray.put(
                        JSONObject()
                            .put("weightKg", s.weightKg)
                            .put("reps", s.reps)
                    )
                }
                exObj.put("sets", setArray)
                exArray.put(exObj)
            }
            obj.put("exercises", exArray)
            array.put(obj)
        }
        prefs.edit().putString(KEY_HISTORY, array.toString()).apply()
    }

    companion object {
        private const val KEY_ROUTINES = "routines_json_v1"
        private const val KEY_HISTORY = "history_json_v1"
    }
}
