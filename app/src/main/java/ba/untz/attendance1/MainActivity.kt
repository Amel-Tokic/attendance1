package ba.untz.attendance1

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.Role.Companion.Checkbox
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import kotlinx.serialization.Serializable
import ba.untz.attendance1.ui.theme.Attendance1Theme
import kotlin.math.roundToInt
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d("Lab6", "Activity onCreate")
        enableEdgeToEdge()
        setContent {
            Attendance1Theme {
                val authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory)
                val authState by authViewModel.uiState.collectAsStateWithLifecycle()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    if (authState.email == null) {
                        LoginScreen(
                            state = authState,
                            onSignIn = authViewModel::signIn,
                            onRegister = authViewModel::register,
                            modifier = Modifier.padding(innerPadding)
                        )
                    } else {
                        Column(modifier = Modifier.padding(innerPadding)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = authState.email ?: "")
                                TextButton(onClick = authViewModel::signOut) {
                                    Text("Sign out")
                                }
                            }
                            AppNavigation(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d("Lab6", "Activity onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d("Lab6", "Activity onResume")
    }

    override fun onPause() {
        Log.d("Lab6", "Activity onPause")
        super.onPause()
    }

    override fun onStop() {
        Log.d("Lab6", "Activity onStop")
        super.onStop()
    }

    override fun onDestroy() {
        Log.d("Lab6", "Activity onDestroy")
        super.onDestroy()
    }
}


// ===== Navigacija (Dio 0) =====

@Serializable
data object LectureList : NavKey

@Serializable
data class LectureDetail(val lectureId: String) : NavKey

// Lab 7, Zadatak 11
@Serializable
data object Students : NavKey

@Serializable
data object Live : NavKey
@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(LectureList)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        modifier = modifier,
        // Zadatak 6: ViewModel (i rememberSaveable) po ekranu, ne po aktivnosti
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        entryProvider = entryProvider {
            entry<LectureList> {
                LectureListScreen(
                    lectures = sampleLectures,
                    onOpen = { id -> backStack.add(LectureDetail(id)) },
                    onStudents = { backStack.add(Students) },
                    onLive = { backStack.add(Live) }
                )
            }
            entry<LectureDetail> { key ->
                ProfessorRoute(lectureId = key.lectureId)   // Zadatak 4
            }
            entry<Students> { StudentsRoute() }
            entry<Live> { LiveRoute() }
        }
    )
}

@Composable
fun LectureListScreen(
    lectures: List<Lecture>,
    onOpen: (String) -> Unit,
    onStudents: () -> Unit,
    onLive: () ->  Unit,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = "RMAS · Lectures", style = MaterialTheme.typography.titleLarge)
        OutlinedButton(onClick = onStudents) {
            Text(text = "Students")
        }
        OutlinedButton(onClick = onLive) {
            Text(text = "Live check-in")
        }
        lectures.forEach { lecture ->
            Card(modifier = Modifier.fillMaxWidth().clickable { onOpen(lecture.id) }) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Lecture ${lecture.number}",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = lecture.title,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}


@Composable
fun AttendanceSummary(checkIns: List<CheckIn>, modifier: Modifier = Modifier) {
    val onTime = checkIns.count { it.status == CheckInStatus.OnTime }
    val late = checkIns.count { it.status is CheckInStatus.Late }
    val absent = checkIns.count { it.status == CheckInStatus.Absent }

    Text(
        text = "On time: $onTime · Late: $late · Absent: $absent",
        modifier = modifier
    )
}

@Composable
fun Avatar(initials: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            color = MaterialTheme.colorScheme.onPrimary
        )
    }
}

@Composable
fun CheckInStatus.color(): Color = when (this) {
    CheckInStatus.OnTime -> MaterialTheme.colorScheme.primary
    is CheckInStatus.Late -> MaterialTheme.colorScheme.error
    CheckInStatus.Absent -> MaterialTheme.colorScheme.outline
}

@Composable
fun StatusBadge(status: CheckInStatus, modifier: Modifier = Modifier) {
    Text(
        text = status.label(),
        color = status.color(),
        style = MaterialTheme.typography.labelSmall,
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .background(status.color().copy(alpha = 0.12f))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    )
}

@Composable
fun CheckInRow(checkIn: CheckIn, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Zadatak 5: Box oko avatara + crvena tačka kad je status Late
        Box {
            Avatar(initials = checkIn.student.initials())
            if (checkIn.status is CheckInStatus.Late) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.error)
                        .align(Alignment.BottomEnd)
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = checkIn.student.name,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            StatusBadge(status = checkIn.status)
        }

        Text(text = checkIn.timeText())
    }
}

@Composable
fun WindowControls(
    openWindow: Window?,
    onOpen: (Window) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(text = "Open: ${openWindow?.label ?: "none"}")
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Window.entries.forEach { w ->
                Button(
                    onClick = { onOpen(w) },
                    enabled = openWindow != w
                ) {
                    Text(text = w.label)
                }
            }
        }
    }
}

@Composable
fun CheckInCard(checkIn: CheckIn, allCheckIns: List<CheckIn>, modifier: Modifier = Modifier) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    Column(modifier = modifier.clickable { expanded = !expanded }) {
        CheckInRow(checkIn = checkIn)

        if (expanded) {
            val history = allCheckIns.filter { it.student == checkIn.student }
            Column(modifier = Modifier.padding(start = 64.dp, bottom = 8.dp)) {
                history.forEach { h ->
                    Text(
                        text = "${h.window.label}: ${h.status.label()}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

// Zadatak 4: Ruta je jedino mjesto koje zna za ViewModel
@Composable
fun ProfessorRoute(lectureId: String, modifier: Modifier = Modifier) {
    val viewModel: LectureViewModel = viewModel { LectureViewModel(lectureId) }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ProfessorScreen(
        state = state,
        onOpen = viewModel::openWindow,
        onQueryChange = viewModel::setQuery,
        onOnlyLateChange = viewModel::setOnlyLate,
        onSave = viewModel::addCheckIn,
        modifier = modifier
    )
}

// Zadatak 5: stateless ekran, sve dobija kao state i lambde
@Composable
fun ProfessorScreen(
    state: LectureUiState,
    onOpen: (Window) -> Unit,
    onQueryChange: (String) -> Unit,
    onOnlyLateChange: (Boolean) -> Unit,
    onSave: (CheckIn) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Lecture ${state.lecture.number} · ${state.lecture.title}",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(8.dp))

        WindowControls(
            openWindow = state.openWindow,
            onOpen = onOpen
        )

        Spacer(modifier = Modifier.height(16.dp))

        val w = state.openWindow
        if (w == null) {
            Text(text = "Open a window to see check-ins")
        } else {
            AttendanceSummary(checkIns = state.inWindow)
            Spacer(modifier = Modifier.height(8.dp))

            SearchField(
                query = state.query,
                onQueryChange = onQueryChange
            )

            LateOnlySwitch(
                onlyLate = state.onlyLate,
                onOnlyLateChange = onOnlyLateChange
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (state.shown.isEmpty()) {
                Text(text = "No check-ins match the filter")
            } else {
                state.shown.forEach { checkIn ->
                    key(checkIn.student.id) {
                        CheckInCard(checkIn = checkIn, allCheckIns = state.checkIns)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            ManualCheckInForm(
                window = w,
                existing = state.checkIns,
                onSave = onSave
            )
        }
    }
}

@Composable
fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = query,                    // šta se prikazuje
        onValueChange = onQueryChange,    // novi tekst -> javljamo roditelju
        label = { Text("Search student") },
        placeholder = { Text("e.g. Amir") },
        singleLine = true,                // Enter ne pravi novi red
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun LateOnlySwitch(
    onlyLate: Boolean,
    onOnlyLateChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .toggleable(
                value = onlyLate,
                role = Role.Switch,
                onValueChange = onOnlyLateChange
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "Only late", modifier = Modifier.weight(1f))
        Switch(checked = onlyLate, onCheckedChange = null)   // null: klik hvata Row
    }
}

enum class StatusKind(val label: String) {
    ON_TIME("On time"),
    LATE("Late"),
    ABSENT("Absent")
}

fun Window.startMinutes(): Int = when (this) {
    Window.START -> 8 * 60
    Window.MIDDLE -> 10 * 60
    Window.END -> 11 * 60 + 30
}

fun StatusKind.toStatus(lateMinutes: Int): CheckInStatus = when (this) {
    StatusKind.ON_TIME -> CheckInStatus.OnTime
    StatusKind.LATE -> CheckInStatus.Late(lateMinutes)
    StatusKind.ABSENT -> CheckInStatus.Absent
}

@Composable
fun StatusPicker(
    selected: StatusKind,
    onSelect: (StatusKind) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.selectableGroup()) {   // čitač ekrana zna da je ovo jedna grupa
        StatusKind.entries.forEach { kind ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = kind == selected,
                        onClick = { onSelect(kind) },
                        role = Role.RadioButton
                    )
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(selected = kind == selected, onClick = null)   // null: klik hvata Row
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = kind.label)
            }
        }
    }
}

@Composable
fun LateMinutesSlider(
    minutes: Int,
    onMinutesChange: (Int) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(text = if (enabled) "Late: $minutes min" else "Late: –")
        Slider(
            value = minutes.toFloat(),                          // Int -> Float (ulaz)
            onValueChange = { onMinutesChange(it.roundToInt()) }, // Float -> Int (izlaz)
            valueRange = 5f..60f,
            steps = 10,                                         // 5, 10, 15 ... 60
            enabled = enabled                                   // false: posivi i zaključa
        )
    }
}

@Composable
fun ManualCheckInForm(
    window: Window,
    existing: List<CheckIn>,
    onSave: (CheckIn) -> Unit,
    modifier: Modifier = Modifier
) {
    var index by rememberSaveable { mutableStateOf("") }
    var name by rememberSaveable { mutableStateOf("") }
    var kind by rememberSaveable { mutableStateOf(StatusKind.ON_TIME) }
    var lateMinutes by rememberSaveable { mutableStateOf(5) }
    var confirmed by rememberSaveable { mutableStateOf(false) }

    // Validacija se IZRAČUNAVA pri svakom crtanju, ne čuva se u state-u
    val indexValid = Regex("IB\\d{3}").matches(index)
    val nameValid = name.trim().contains(" ")
    val canSave = indexValid && nameValid && confirmed

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Manual check-in · ${window.label}",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = index,
            onValueChange = { index = it.uppercase() },   // slova odmah u velika
            label = { Text("Index") },
            isError = index.isNotEmpty() && !indexValid,
            supportingText = { Text("Format: IB + 3 digits") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("First and last name") },
            isError = name.isNotEmpty() && !nameValid,
            supportingText = { Text("e.g. Tarik Hodžić") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        StatusPicker(selected = kind, onSelect = { kind = it })

        LateMinutesSlider(
            minutes = lateMinutes,
            onMinutesChange = { lateMinutes = it },
            enabled = kind == StatusKind.LATE      // slider radi samo za Late
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = confirmed,
                    role = Role.Checkbox,
                    onValueChange = { confirmed = it }
                )
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = confirmed, onCheckedChange = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Confirmed in person")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            enabled = canSave,
            onClick = {
                val minutes = when (kind) {
                    StatusKind.ON_TIME -> window.startMinutes()
                    StatusKind.LATE -> window.startMinutes() + lateMinutes
                    StatusKind.ABSENT -> 0
                }
                onSave(
                    CheckIn(
                        student = Student(index.trim(), name.trim()),
                        window = window,
                        minutes = minutes,
                        status = kind.toStatus(lateMinutes)
                    )
                )
                index = ""
                name = ""
                kind = StatusKind.ON_TIME
                lateMinutes = 5
                confirmed = false
            }
        ) {
            Text(text = "Add check-in")
        }
    }
}

//================================================================================================
//=========  PREVIEW ============================================================================
//================================================================================================

@Preview(name = "SearchField", showBackground = true)
@Composable
fun SearchFieldPreview() {
    Attendance1Theme {
        SearchField(query = "ami", onQueryChange = {})
    }
}

@Preview(name = "LateOnlySwitch - on", showBackground = true)
@Composable
fun LateOnlySwitchOnPreview() {
    Attendance1Theme {
        LateOnlySwitch(onlyLate = true, onOnlyLateChange = {})
    }
}

@Preview(name = "LateOnlySwitch - off", showBackground = true)
@Composable
fun LateOnlySwitchOffPreview() {
    Attendance1Theme {
        LateOnlySwitch(onlyLate = false, onOnlyLateChange = {})
    }
}

@Preview(name = "StatusPicker", showBackground = true)
@Composable
fun StatusPickerPreview() {
    Attendance1Theme {
        StatusPicker(selected = StatusKind.LATE, onSelect = {})
    }
}

@Preview(name = "LateMinutesSlider - enabled", showBackground = true)
@Composable
fun LateMinutesSliderEnabledPreview() {
    Attendance1Theme {
        LateMinutesSlider(minutes = 15, onMinutesChange = {}, enabled = true)
    }
}

@Preview(name = "LateMinutesSlider - disabled", showBackground = true)
@Composable
fun LateMinutesSliderDisabledPreview() {
    Attendance1Theme {
        LateMinutesSlider(minutes = 15, onMinutesChange = {}, enabled = false)
    }
}

@Preview(name = "ProfessorScreen - no window", showBackground = true)
@Composable
fun ProfessorScreenNoWindowPreview() {
    Attendance1Theme {
        ProfessorScreen(
            state = LectureUiState(
                lecture = sampleLectures.last(),
                checkIns = sampleCheckIns
            ),
            onOpen = {},
            onQueryChange = {},
            onOnlyLateChange = {},
            onSave = {}
        )
    }
}

@Preview(name = "ProfessorScreen - middle, only late", showBackground = true)
@Composable
fun ProfessorScreenMiddleOnlyLatePreview() {
    Attendance1Theme {
        ProfessorScreen(
            state = LectureUiState(
                lecture = sampleLectures.last(),
                openWindow = Window.MIDDLE,
                checkIns = sampleCheckIns,
                onlyLate = true
            ),
            onOpen = {},
            onQueryChange = {},
            onOnlyLateChange = {},
            onSave = {}
        )
    }
}
