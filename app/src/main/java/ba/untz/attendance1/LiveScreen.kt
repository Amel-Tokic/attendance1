package ba.untz.attendance1

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ba.untz.attendance1.ui.theme.Attendance1Theme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// PREDVIDI a) Kod 4821 + Open: lista "Checked in" se puni jedan po jedan svakih 1,5 s (6 studenata,
//   oko 9 s). Amina, Amir i Faris su "On time", a Hedija (6 min), Selma (8) i Elma (10) dobiju "late".
// PREDVIDI b) Rotacija: ViewModel preživi, simulacija NE kreće ispočetka. Back, 10 s, povratak:
//   LiveViewModel se uništi (ekran je skinut sa stacka), a FakeLiveRepository živi u AppContaineru,
//   pa predavanje ostaje otvoreno, ali se lista prijava puni ispočetka (novi ViewModel, novi flow).
// PREDVIDI c) Student, kod 1111, Check in: "Wrong code." (predavanje je otvoreno sa 4821).

@Composable
fun LiveRoute(modifier: Modifier = Modifier) {
    val vm: LiveViewModel = viewModel(factory = LiveViewModel.Factory)
    val state by vm.uiState.collectAsStateWithLifecycle()
    LiveScreen(
        state = state,
        onOpen = vm::open,
        onClose = vm::close,
        onCheckIn = vm::checkIn,
        modifier = modifier
    )
}

private enum class LiveTab { PROFESSOR, STUDENT }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveScreen(
    state: LiveUiState,
    onOpen: (String) -> Unit,
    onClose: () -> Unit,
    onCheckIn: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var tab by rememberSaveable { mutableStateOf(LiveTab.PROFESSOR) }
    var code by rememberSaveable { mutableStateOf("") }
    val isOpen = state.lecture?.open == true

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Live check-in · $LIVE_LECTURE_ID",
            style = MaterialTheme.typography.titleLarge
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = tab == LiveTab.PROFESSOR,
                onClick = { tab = LiveTab.PROFESSOR },
                label = { Text("Professor") }
            )
            FilterChip(
                selected = tab == LiveTab.STUDENT,
                onClick = { tab = LiveTab.STUDENT },
                label = { Text("Student") }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = if (isOpen) "Check-in is OPEN" else "Check-in is closed",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = code,
            onValueChange = { code = it.filter(Char::isDigit).take(4) },
            label = { Text("Code (4 digits)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (tab == LiveTab.PROFESSOR) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onOpen(code) },
                    enabled = code.length == 4 && !state.busy
                ) { Text("Open") }
                OutlinedButton(
                    onClick = onClose,
                    enabled = isOpen && !state.busy
                ) { Text("Close") }
            }
        } else {
            Button(
                onClick = { onCheckIn(code) },
                enabled = code.length == 4 && !state.busy
            ) { Text("Check in") }
        }

        if (state.busy) {
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        state.message?.let { message ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = message, style = MaterialTheme.typography.bodyMedium)
        }

        if (tab == LiveTab.PROFESSOR) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Checked in: ${state.checkIns.size}",
                style = MaterialTheme.typography.titleMedium
            )
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(state.checkIns, key = { it.uid }) { checkIn ->
                    LiveCheckInRow(checkIn = checkIn, openedAt = state.lecture?.openedAt ?: 0L)
                }
            }
        }
    }
}

@Composable
private fun LiveCheckInRow(checkIn: LiveCheckIn, openedAt: Long) {
    val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(checkIn.at))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = checkIn.displayName(),
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.weight(1f)
        )
        Text(text = "$time · ${checkIn.status(openedAt).label()}")
    }
}

@Preview(name = "Live - professor, open", showBackground = true)
@Composable
fun LiveOpenPreview() {
    Attendance1Theme {
        LiveScreen(
            state = LiveUiState(
                lecture = LiveLecture("RMAS-9", "me", true, 1_765_100_000_000L),
                isHost = true,
                checkIns = listOf(
                    LiveCheckIn("1", "amina@rmas.test", "4821", 1_765_100_000_000L),
                    LiveCheckIn("2", "hedija@rmas.test", "4821", 1_765_100_360_000L)
                ),
                message = "Check-in is open."
            ),
            onOpen = {}, onClose = {}, onCheckIn = {}
        )
    }
}

@Preview(name = "Live - closed", showBackground = true)
@Composable
fun LiveClosedPreview() {
    Attendance1Theme {
        LiveScreen(state = LiveUiState(), onOpen = {}, onClose = {}, onCheckIn = {})
    }
}