package com.gymtracker.app.data

object DefaultRoutines {

    private fun buildSets(count: Int, weightKg: Double, reps: Int): List<SetEntry> =
        List(count) {
            SetEntry(
                weightKg = weightKg,
                reps = reps,
                completed = false
            )
        }

    fun initialFiveDaySplit(): List<WorkoutDay> = listOf(
        WorkoutDay(
            id = "day_1",
            title = "Día 1",
            subtitle = "Pecho y tríceps",
            exercises = listOf(
                ExerciseEntry(
                    name = "Press de banca con barra",
                    muscleGroup = "Pecho",
                    restSeconds = 120,
                    sets = buildSets(4, 60.0, 8)
                ),
                ExerciseEntry(
                    name = "Press inclinado con mancuernas",
                    muscleGroup = "Pecho",
                    restSeconds = 90,
                    sets = buildSets(3, 22.0, 10)
                ),
                ExerciseEntry(
                    name = "Aperturas en polea",
                    muscleGroup = "Pecho",
                    restSeconds = 60,
                    sets = buildSets(3, 15.0, 12)
                ),
                ExerciseEntry(
                    name = "Fondos en paralelas",
                    muscleGroup = "Tríceps",
                    restSeconds = 90,
                    sets = buildSets(3, 0.0, 10)
                ),
                ExerciseEntry(
                    name = "Extensión de tríceps en polea",
                    muscleGroup = "Tríceps",
                    restSeconds = 60,
                    sets = buildSets(3, 20.0, 12)
                )
            )
        ),
        WorkoutDay(
            id = "day_2",
            title = "Día 2",
            subtitle = "Espalda y bíceps",
            exercises = listOf(
                ExerciseEntry(
                    name = "Jalón al pecho en polea",
                    muscleGroup = "Espalda",
                    restSeconds = 90,
                    sets = buildSets(4, 50.0, 10)
                ),
                ExerciseEntry(
                    name = "Remo con barra",
                    muscleGroup = "Espalda",
                    restSeconds = 120,
                    sets = buildSets(4, 55.0, 8)
                ),
                ExerciseEntry(
                    name = "Remo en polea baja",
                    muscleGroup = "Espalda",
                    restSeconds = 90,
                    sets = buildSets(3, 45.0, 12)
                ),
                ExerciseEntry(
                    name = "Curl con barra Z",
                    muscleGroup = "Bíceps",
                    restSeconds = 60,
                    sets = buildSets(3, 25.0, 10)
                ),
                ExerciseEntry(
                    name = "Curl martillo con mancuernas",
                    muscleGroup = "Bíceps",
                    restSeconds = 60,
                    sets = buildSets(3, 12.0, 12)
                )
            )
        ),
        WorkoutDay(
            id = "day_3",
            title = "Día 3",
            subtitle = "Piernas",
            exercises = listOf(
                ExerciseEntry(
                    name = "Sentadilla con barra",
                    muscleGroup = "Cuádriceps",
                    restSeconds = 150,
                    sets = buildSets(4, 80.0, 8)
                ),
                ExerciseEntry(
                    name = "Prensa inclinada",
                    muscleGroup = "Cuádriceps",
                    restSeconds = 120,
                    sets = buildSets(3, 140.0, 10)
                ),
                ExerciseEntry(
                    name = "Peso muerto rumano",
                    muscleGroup = "Isquiotibiales",
                    restSeconds = 120,
                    sets = buildSets(4, 70.0, 8)
                ),
                ExerciseEntry(
                    name = "Curl femoral tumbado",
                    muscleGroup = "Isquiotibiales",
                    restSeconds = 75,
                    sets = buildSets(3, 35.0, 12)
                ),
                ExerciseEntry(
                    name = "Elevación de talones de pie",
                    muscleGroup = "Gemelos",
                    restSeconds = 60,
                    sets = buildSets(4, 40.0, 15)
                )
            )
        ),
        WorkoutDay(
            id = "day_4",
            title = "Día 4",
            subtitle = "Hombros y abdominales",
            exercises = listOf(
                ExerciseEntry(
                    name = "Press militar con barra",
                    muscleGroup = "Hombros",
                    restSeconds = 120,
                    sets = buildSets(4, 40.0, 8)
                ),
                ExerciseEntry(
                    name = "Elevaciones laterales con mancuernas",
                    muscleGroup = "Hombros",
                    restSeconds = 60,
                    sets = buildSets(4, 10.0, 14)
                ),
                ExerciseEntry(
                    name = "Pájaros en polea o face pull",
                    muscleGroup = "Hombros",
                    restSeconds = 60,
                    sets = buildSets(3, 17.5, 15)
                ),
                ExerciseEntry(
                    name = "Crunch en polea alta",
                    muscleGroup = "Abdominales",
                    restSeconds = 60,
                    sets = buildSets(3, 25.0, 15)
                ),
                ExerciseEntry(
                    name = "Elevación de piernas colgado",
                    muscleGroup = "Abdominales",
                    restSeconds = 60,
                    sets = buildSets(3, 0.0, 12)
                )
            )
        ),
        WorkoutDay(
            id = "day_5",
            title = "Día 5",
            subtitle = "Brazos y torso",
            exercises = listOf(
                ExerciseEntry(
                    name = "Press cerrado con barra",
                    muscleGroup = "Tríceps",
                    restSeconds = 90,
                    sets = buildSets(3, 50.0, 10)
                ),
                ExerciseEntry(
                    name = "Curl inclinado con mancuernas",
                    muscleGroup = "Bíceps",
                    restSeconds = 75,
                    sets = buildSets(3, 12.0, 10)
                ),
                ExerciseEntry(
                    name = "Press francés con barra Z",
                    muscleGroup = "Tríceps",
                    restSeconds = 75,
                    sets = buildSets(3, 25.0, 12)
                ),
                ExerciseEntry(
                    name = "Flexiones lastradas o clásicas",
                    muscleGroup = "Torso",
                    restSeconds = 60,
                    sets = buildSets(3, 0.0, 15)
                ),
                ExerciseEntry(
                    name = "Rueda abdominal o plancha",
                    muscleGroup = "Torso",
                    restSeconds = 60,
                    sets = buildSets(3, 0.0, 12)
                )
            )
        )
    )
}
