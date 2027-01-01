package com.gymtracker.app.data

import java.util.UUID

data class SetEntry(
    val id: String = UUID.randomUUID().toString(),
    val weightKg: Double,
    val reps: Int,
    val completed: Boolean = false
)

data class ExerciseEntry(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val muscleGroup: String,
    val restSeconds: Int = 90,
    val sets: List<SetEntry>
)

data class WorkoutDay(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val subtitle: String,
    val exercises: List<ExerciseEntry>
)

data class CompletedSetLog(
    val weightKg: Double,
    val reps: Int
)

data class CompletedExerciseLog(
    val name: String,
    val muscleGroup: String,
    val sets: List<CompletedSetLog>
)

data class WorkoutHistoryEntry(
    val id: String = UUID.randomUUID().toString(),
    val dayTitle: String,
    val timestampMillis: Long,
    val durationSeconds: Int,
    val exercises: List<CompletedExerciseLog>
) {
    val totalVolumeKg: Double
        get() = exercises.sumOf { ex -> ex.sets.sumOf { it.weightKg * it.reps } }

    val totalCompletedSets: Int
        get() = exercises.sumOf { it.sets.size }
}

data class PersonalRecord(
    val exerciseName: String,
    val maxWeightKg: Double,
    val repsAtMaxWeight: Int,
    val bestEstimated1RM: Double,
    val bestSetVolumeKg: Double
)
