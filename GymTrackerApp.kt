package com.gymtracker.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gymtracker.app.data.CompletedExerciseLog
import com.gymtracker.app.data.CompletedSetLog
import com.gymtracker.app.data.ExerciseEntry
import com.gymtracker.app.data.LocalStorage
import com.gymtracker.app.data.PersonalRecord
import com.gymtracker.app.data.SetEntry
import com.gymtracker.app.data.WorkoutDay
import com.gymtracker.app.data.WorkoutHistoryEntry
import com.gymtracker.app.ui.theme.AccentAmber
import com.gymtracker.app.ui.theme.AccentBlue
import com.gymtracker.app.ui.theme.AccentGreen
import com.gymtracker.app.ui.theme.BgDark
import com.gymtracker.app.ui.theme.BorderSubtle
import com.gymtracker.app.ui.theme.DangerRed
import com.gymtracker.app.ui.theme.SurfaceDark
import com.gymtracker.app.ui.theme.SurfaceElevated
import com.gymtracker.app.ui.theme.TextPrimary
import com.gymtracker.app.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private enum class BottomTab(val label: String) {
    WORKOUT("Rutina"),
    HISTORY("Historial"),
    STATS("Récords")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GymTrackerApp() {
    val context = LocalContext.current
    val storage = remember { LocalStorage(context) }

    var routines by remember { mutableStateOf(storage.loadRoutines()) }
    var history by remember { mutableStateOf(storage.loadHistory()) }
    var selectedTab by remember { mutableStateOf(BottomTab.WORKOUT) }
    var selectedDayIndex by remember { mutableIntStateOf(0) }

    var restSecondsLeft by remember { mutableIntStateOf(0) }
    var restTimerRunning by remember { mutableStateOf(false) }

    var sessionElapsedSeconds by remember { mutableIntStateOf(0) }
    var sessionActive by remember { mutableStateOf(false) }

    var showAddExerciseDialog by remember { mutableStateOf(false) }
    var editingExercise by remember { mutableStateOf<ExerciseEntry?>(null) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(restTimerRunning, restSecondsLeft) {
        if (restTimerRunning && restSecondsLeft > 0) {
            delay(1000L)
            restSecondsLeft -= 1
            if (restSecondsLeft == 0) {
                restTimerRunning = false
                statusBanner = "Descanso terminado. Siguiente serie."
            }
        }
    }

    LaunchedEffect(sessionActive) {
        while (sessionActive) {
            delay(1000L)
            sessionElapsedSeconds += 1
        }
    }

    LaunchedEffect(statusBanner) {
        if (statusBanner != null) {
            delay(3500L)
            statusBanner = null
        }
    }

    fun updateRoutines(updated: List<WorkoutDay>) {
        routines = updated
        storage.saveRoutines(updated)
    }

    fun updateHistory(updated: List<WorkoutHistoryEntry>) {
        history = updated
        storage.saveHistory(updated)
    }

    val currentDay = routines.getOrNull(selectedDayIndex) ?: routines.first()

    Scaffold(
        containerColor = BgDark,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceDark,
                    titleContentColor = TextPrimary
                ),
                title = {
                    Column {
                        Text(
                            text = "GymTracker",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                        Text(
                            text = "Sin conexión · 100% gratis",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                },
                actions = {
                    if (sessionActive) {
                        Surface(
                            color = SurfaceElevated,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Text(
                                text = formatClock(sessionElapsedSeconds),
                                color = AccentGreen,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceDark,
                tonalElevation = 0.dp
            ) {
                NavigationBarItem(
                    selected = selectedTab == BottomTab.WORKOUT,
                    onClick = { selectedTab = BottomTab.WORKOUT },
                    icon = { Icon(Icons.Default.FitnessCenter, contentDescription = null) },
                    label = { Text(BottomTab.WORKOUT.label) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AccentBlue,
                        selectedTextColor = AccentBlue,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = SurfaceElevated
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == BottomTab.HISTORY,
                    onClick = { selectedTab = BottomTab.HISTORY },
                    icon = { Icon(Icons.Default.History, contentDescription = null) },
                    label = { Text(BottomTab.HISTORY.label) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AccentBlue,
                        selectedTextColor = AccentBlue,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = SurfaceElevated
                    )
                )
                NavigationBarItem(
                    selected = selectedTab == BottomTab.STATS,
                    onClick = { selectedTab = BottomTab.STATS },
                    icon = { Icon(Icons.Default.BarChart, contentDescription = null) },
                    label = { Text(BottomTab.STATS.label) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AccentBlue,
                        selectedTextColor = AccentBlue,
                        unselectedIconColor = TextSecondary,
                        unselectedTextColor = TextSecondary,
                        indicatorColor = SurfaceElevated
                    )
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (restTimerRunning || restSecondsLeft > 0) {
                RestTimerBar(
                    secondsLeft = restSecondsLeft,
                    onAdd15 = { restSecondsLeft += 15 },
                    onSubtract15 = { restSecondsLeft = (restSecondsLeft - 15).coerceAtLeast(0) },
                    onStop = {
                        restTimerRunning = false
                        restSecondsLeft = 0
                    }
                )
            }

            if (statusBanner != null) {
                Surface(
                    color = AccentBlue.copy(alpha = 0.18f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = statusBanner.orEmpty(),
                        color = TextPrimary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
            }

            when (selectedTab) {
                BottomTab.WORKOUT -> {
                    WorkoutScreen(
                        routines = routines,
                        selectedDayIndex = selectedDayIndex,
                        currentDay = currentDay,
                        onSelectDay = { selectedDayIndex = it },
                        onToggleSet = { exerciseId, setId ->
                            sessionActive = true
                            var triggeredRest = 0
                            val updated = routines.map { day ->
                                if (day.id != currentDay.id) day
                                else day.copy(
                                    exercises = day.exercises.map { ex ->
                                        if (ex.id != exerciseId) ex
                                        else ex.copy(
                                            sets = ex.sets.map { set ->
                                                if (set.id != setId) set
                                                else {
                                                    val nowDone = !set.completed
                                                    if (nowDone) triggeredRest = ex.restSeconds
                                                    set.copy(completed = nowDone)
                                                }
                                            }
                                        )
                                    }
                                )
                            }
                            updateRoutines(updated)
                            if (triggeredRest > 0) {
                                restSecondsLeft = triggeredRest
                                restTimerRunning = true
                            }
                        },
                        onUpdateSetValues = { exerciseId, setId, newWeight, newReps ->
                            val updated = routines.map { day ->
                                if (day.id != currentDay.id) day
                                else day.copy(
                                    exercises = day.exercises.map { ex ->
                                        if (ex.id != exerciseId) ex
                                        else ex.copy(
                                            sets = ex.sets.map { set ->
                                                if (set.id != setId) set
                                                else set.copy(weightKg = newWeight, reps = newReps)
                                            }
                                        )
                                    }
                                )
                            }
                            updateRoutines(updated)
                        },
                        onAddSet = { exerciseId ->
                            val updated = routines.map { day ->
                                if (day.id != currentDay.id) day
                                else day.copy(
                                    exercises = day.exercises.map { ex ->
                                        if (ex.id != exerciseId) ex
                                        else {
                                            val last = ex.sets.lastOrNull()
                                            val extra = SetEntry(
                                                weightKg = last?.weightKg ?: 20.0,
                                                reps = last?.reps ?: 10,
                                                completed = false
                                            )
                                            ex.copy(sets = ex.sets + extra)
                                        }
                                    }
                                )
                            }
                            updateRoutines(updated)
                        },
                        onRemoveLastSet = { exerciseId ->
                            val updated = routines.map { day ->
                                if (day.id != currentDay.id) day
                                else day.copy(
                                    exercises = day.exercises.map { ex ->
                                        if (ex.id != exerciseId || ex.sets.size <= 1) ex
                                        else ex.copy(sets = ex.sets.dropLast(1))
                                    }
                                )
                            }
                            updateRoutines(updated)
                        },
                        onEditExercise = { editingExercise = it },
                        onDeleteExercise = { exerciseId ->
                            val updated = routines.map { day ->
                                if (day.id != currentDay.id) day
                                else day.copy(exercises = day.exercises.filterNot { it.id == exerciseId })
                            }
                            updateRoutines(updated)
                        },
                        onOpenAddExercise = { showAddExerciseDialog = true },
                        onFinishWorkout = {
                            val completedExercises = currentDay.exercises.mapNotNull { ex ->
                                val doneSets = ex.sets.filter { it.completed }.map {
                                    CompletedSetLog(weightKg = it.weightKg, reps = it.reps)
                                }
                                if (doneSets.isEmpty()) null
                                else CompletedExerciseLog(
                                    name = ex.name,
                                    muscleGroup = ex.muscleGroup,
                                    sets = doneSets
                                )
                            }
                            if (completedExercises.isEmpty()) {
                                statusBanner = "Marca al menos una serie como completada antes de guardar."
                            } else {
                                val entry = WorkoutHistoryEntry(
                                    dayTitle = "${currentDay.title}: ${currentDay.subtitle}",
                                    timestampMillis = System.currentTimeMillis(),
                                    durationSeconds = sessionElapsedSeconds,
                                    exercises = completedExercises
                                )
                                updateHistory(listOf(entry) + history)
                                val resetDayRoutines = routines.map { day ->
                                    if (day.id != currentDay.id) day
                                    else day.copy(
                                        exercises = day.exercises.map { ex ->
                                            ex.copy(sets = ex.sets.map { it.copy(completed = false) })
                                        }
                                    )
                                }
                                updateRoutines(resetDayRoutines)
                                sessionActive = false
                                sessionElapsedSeconds = 0
                                restTimerRunning = false
                                restSecondsLeft = 0
                                statusBanner = "Entrenamiento guardado en el historial."
                            }
                        }
                    )
                }

                BottomTab.HISTORY -> {
                    HistoryScreen(
                        history = history,
                        onDeleteEntry = { entryId ->
                            updateHistory(history.filterNot { it.id == entryId })
                        }
                    )
                }

                BottomTab.STATS -> {
                    StatsScreen(history = history)
                }
            }
        }
    }

    if (showAddExerciseDialog) {
        ExerciseEditorDialog(
            title = "Añadir ejercicio",
            initialName = "",
            initialMuscle = currentDay.subtitle,
            initialRestSeconds = 90,
            onDismiss = { showAddExerciseDialog = false },
            onSave = { name, muscle, rest ->
                val newExercise = ExerciseEntry(
                    name = name,
                    muscleGroup = muscle,
                    restSeconds = rest,
                    sets = List(3) { SetEntry(weightKg = 20.0, reps = 10) }
                )
                val updated = routines.map { day ->
                    if (day.id != currentDay.id) day
                    else day.copy(exercises = day.exercises + newExercise)
                }
                updateRoutines(updated)
                showAddExerciseDialog = false
            }
        )
    }

    editingExercise?.let { target ->
        ExerciseEditorDialog(
            title = "Modificar ejercicio",
            initialName = target.name,
            initialMuscle = target.muscleGroup,
            initialRestSeconds = target.restSeconds,
            onDismiss = { editingExercise = null },
            onSave = { name, muscle, rest ->
                val updated = routines.map { day ->
                    if (day.id != currentDay.id) day
                    else day.copy(
                        exercises = day.exercises.map { ex ->
                            if (ex.id != target.id) ex
                            else ex.copy(name = name, muscleGroup = muscle, restSeconds = rest)
                        }
                    )
                }
                updateRoutines(updated)
                editingExercise = null
            }
        )
    }
}

@Composable
private fun RestTimerBar(
    secondsLeft: Int,
    onAdd15: () -> Unit,
    onSubtract15: () -> Unit,
    onStop: () -> Unit
) {
    Surface(
        color = SurfaceElevated,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, AccentBlue.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Timer,
                    contentDescription = null,
                    tint = AccentBlue,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Descanso ${formatClock(secondsLeft)}",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(onClick = onSubtract15, contentPadding = PaddingValues(horizontal = 8.dp)) {
                    Text("-15s", color = TextSecondary, fontSize = 12.sp)
                }
                TextButton(onClick = onAdd15, contentPadding = PaddingValues(horizontal = 8.dp)) {
                    Text("+15s", color = AccentBlue, fontSize = 12.sp)
                }
                TextButton(onClick = onStop, contentPadding = PaddingValues(horizontal = 8.dp)) {
                    Text("Omitir", color = DangerRed, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun WorkoutScreen(
    routines: List<WorkoutDay>,
    selectedDayIndex: Int,
    currentDay: WorkoutDay,
    onSelectDay: (Int) -> Unit,
    onToggleSet: (String, String) -> Unit,
    onUpdateSetValues: (String, String, Double, Int) -> Unit,
    onAddSet: (String) -> Unit,
    onRemoveLastSet: (String) -> Unit,
    onEditExercise: (ExerciseEntry) -> Unit,
    onDeleteExercise: (String) -> Unit,
    onOpenAddExercise: () -> Unit,
    onFinishWorkout: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(routines.size) { index ->
                    val day = routines[index]
                    FilterChip(
                        selected = index == selectedDayIndex,
                        onClick = { onSelectDay(index) },
                        label = {
                            Text(
                                text = day.title,
                                fontWeight = if (index == selectedDayIndex) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AccentBlue,
                            selectedLabelColor = Color.White,
                            containerColor = SurfaceDark,
                            labelColor = TextSecondary
                        )
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${currentDay.title}: ${currentDay.subtitle}",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp
                    )
                    Text(
                        text = "${currentDay.exercises.size} ejercicios configurados",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
                Button(
                    onClick = onFinishWorkout,
                    colors = ButtonDefaults.buttonColors(containerColor = AccentGreen),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Finalizar", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            }
        }

        items(currentDay.exercises, key = { it.id }) { exercise ->
            ExerciseCard(
                exercise = exercise,
                onToggleSet = { setId -> onToggleSet(exercise.id, setId) },
                onUpdateSetValues = { setId, w, r -> onUpdateSetValues(exercise.id, setId, w, r) },
                onAddSet = { onAddSet(exercise.id) },
                onRemoveLastSet = { onRemoveLastSet(exercise.id) },
                onEdit = { onEditExercise(exercise) },
                onDelete = { onDeleteExercise(exercise.id) }
            )
        }

        item {
            OutlinedButton(
                onClick = onOpenAddExercise,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = null, tint = AccentBlue)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Añadir ejercicio a ${currentDay.title}", color = AccentBlue)
            }
        }
    }
}

@Composable
private fun ExerciseCard(
    exercise: ExerciseEntry,
    onToggleSet: (String) -> Unit,
    onUpdateSetValues: (String, Double, Int) -> Unit,
    onAddSet: () -> Unit,
    onRemoveLastSet: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = exercise.name,
                        color = AccentBlue,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = "${exercise.muscleGroup} · Descanso ${exercise.restSeconds}s",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Editar",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Eliminar",
                            tint = DangerRed.copy(alpha = 0.85f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("SERIE", color = TextSecondary, fontSize = 11.sp, modifier = Modifier.width(46.dp))
                Text("KG", color = TextSecondary, fontSize = 11.sp, modifier = Modifier.weight(1f))
                Text("REPS", color = TextSecondary, fontSize = 11.sp, modifier = Modifier.weight(1f))
                Text("OK", color = TextSecondary, fontSize = 11.sp, modifier = Modifier.width(38.dp))
            }

            Spacer(modifier = Modifier.height(4.dp))

            exercise.sets.forEachIndexed { index, set ->
                SetRow(
                    number = index + 1,
                    set = set,
                    onToggle = { onToggleSet(set.id) },
                    onUpdate = { w, r -> onUpdateSetValues(set.id, w, r) }
                )
                Spacer(modifier = Modifier.height(6.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TextButton(
                    onClick = onAddSet,
                    modifier = Modifier
                        .weight(1f)
                        .background(SurfaceElevated, RoundedCornerShape(8.dp))
                ) {
                    Text("+ Serie", color = TextPrimary, fontSize = 13.sp)
                }
                if (exercise.sets.size > 1) {
                    TextButton(
                        onClick = onRemoveLastSet,
                        modifier = Modifier
                            .weight(1f)
                            .background(SurfaceElevated, RoundedCornerShape(8.dp))
                    ) {
                        Text("- Serie", color = TextSecondary, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SetRow(
    number: Int,
    set: SetEntry,
    onToggle: () -> Unit,
    onUpdate: (Double, Int) -> Unit
) {
    var weightText by remember(set.id, set.weightKg) {
        mutableStateOf(formatWeight(set.weightKg))
    }
    var repsText by remember(set.id, set.reps) {
        mutableStateOf(set.reps.toString())
    }

    val rowBg = if (set.completed) AccentGreen.copy(alpha = 0.14f) else SurfaceElevated

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(rowBg)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = number.toString(),
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(34.dp)
        )
        OutlinedTextField(
            value = weightText,
            onValueChange = { value ->
                weightText = value
                val parsed = value.replace(',', '.').toDoubleOrNull()
                if (parsed != null && parsed >= 0.0) {
                    onUpdate(parsed, set.reps)
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.weight(1f)
        )
        OutlinedTextField(
            value = repsText,
            onValueChange = { value ->
                repsText = value
                val parsed = value.toIntOrNull()
                if (parsed != null && parsed >= 0) {
                    onUpdate(set.weightKg, parsed)
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f)
        )
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(if (set.completed) AccentGreen else BorderSubtle)
                .clickable { onToggle() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Completar serie",
                tint = if (set.completed) Color.Black else TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun HistoryScreen(
    history: List<WorkoutHistoryEntry>,
    onDeleteEntry: (String) -> Unit
) {
    val formatter = remember { SimpleDateFormat("dd MMM yyyy · HH:mm", Locale("es", "ES")) }

    if (history.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Aún no has guardado entrenamientos.",
                color = TextSecondary,
                fontSize = 15.sp
            )
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(history, key = { it.id }) { entry ->
            Card(
                colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.dayTitle,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = formatter.format(Date(entry.timestampMillis)),
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                        IconButton(onClick = { onDeleteEntry(entry.id) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Borrar sesión",
                                tint = DangerRed.copy(alpha = 0.8f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Duración: ${formatClock(entry.durationSeconds)} · Series: ${entry.totalCompletedSets} · Volumen: ${formatWeight(entry.totalVolumeKg)} kg",
                        color = AccentGreen,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    entry.exercises.forEach { ex ->
                        val summary = ex.sets.joinToString(", ") {
                            "${formatWeight(it.weightKg)}kg×${it.reps}"
                        }
                        Text(
                            text = "• ${ex.name}: $summary",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatsScreen(history: List<WorkoutHistoryEntry>) {
    val totalSessions = history.size
    val totalVolume = history.sumOf { it.totalVolumeKg }
    val totalSets = history.sumOf { it.totalCompletedSets }

    val records = remember(history) {
        val grouped = mutableMapOf<String, MutableList<CompletedSetLog>>()
        history.forEach { session ->
            session.exercises.forEach { ex ->
                grouped.getOrPut(ex.name) { mutableListOf() }.addAll(ex.sets)
            }
        }
        grouped.map { (name, sets) ->
            val maxSet = sets.maxByOrNull { it.weightKg } ?: CompletedSetLog(0.0, 0)
            val best1RM = sets.maxOfOrNull { it.weightKg * (1.0 + it.reps / 30.0) } ?: 0.0
            val bestVolume = sets.maxOfOrNull { it.weightKg * it.reps } ?: 0.0
            PersonalRecord(
                exerciseName = name,
                maxWeightKg = maxSet.weightKg,
                repsAtMaxWeight = maxSet.reps,
                bestEstimated1RM = best1RM,
                bestSetVolumeKg = bestVolume
            )
        }.sortedByDescending { it.maxWeightKg }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SummaryStatCard("Sesiones", totalSessions.toString(), AccentBlue, Modifier.weight(1f))
                SummaryStatCard("Series", totalSets.toString(), AccentGreen, Modifier.weight(1f))
                SummaryStatCard("Volumen", "${totalVolume.roundToInt()} kg", AccentAmber, Modifier.weight(1f))
            }
        }

        item {
            Text(
                text = "Récords personales (PR)",
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        }

        if (records.isEmpty()) {
            item {
                Text(
                    text = "Completa y guarda tu primer entrenamiento para calcular tus récords.",
                    color = TextSecondary,
                    fontSize = 14.sp
                )
            }
        } else {
            items(records, key = { it.exerciseName }) { pr ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = pr.exerciseName,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Peso máximo: ${formatWeight(pr.maxWeightKg)} kg (${pr.repsAtMaxWeight} reps)",
                            color = AccentAmber,
                            fontSize = 13.sp
                        )
                        Text(
                            text = "1RM estimado (Epley): ${formatWeight(pr.bestEstimated1RM)} kg · Mejor serie: ${formatWeight(pr.bestSetVolumeKg)} kg",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryStatCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, color = TextSecondary, fontSize = 11.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, color = accent, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Composable
private fun ExerciseEditorDialog(
    title: String,
    initialName: String,
    initialMuscle: String,
    initialRestSeconds: Int,
    onDismiss: () -> Unit,
    onSave: (String, String, Int) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var muscle by remember { mutableStateOf(initialMuscle) }
    var rest by remember { mutableStateOf(initialRestSeconds.toString()) }

    AlertDialog(
        containerColor = SurfaceDark,
        onDismissRequest = onDismiss,
        title = { Text(title, color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre del ejercicio") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = muscle,
                    onValueChange = { muscle = it },
                    label = { Text("Grupo muscular") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = rest,
                    onValueChange = { rest = it },
                    label = { Text("Descanso (segundos)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanName = name.trim()
                    if (cleanName.isNotEmpty()) {
                        onSave(
                            cleanName,
                            muscle.trim().ifEmpty { "General" },
                            (rest.toIntOrNull() ?: 90).coerceIn(15, 600)
                        )
                    }
                }
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TextSecondary)
            }
        }
    )
}

private fun formatClock(totalSeconds: Int): String {
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}

private fun formatWeight(value: Double): String {
    return if (value % 1.0 == 0.0) value.toInt().toString()
    else String.format(Locale.US, "%.1f", value)
}
