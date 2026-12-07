package ba.untz.attendance1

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ba.untz.attendance1.ui.theme.Attendance1Theme
import coil3.compose.AsyncImage

// PREDVIDI (a): rotacija telefona -> "Loaded N students" se pojavi samo JEDNOM. ViewModel
//   preživi rotaciju (vezan je za ekran u back stacku), pa se zahtjev ne šalje ponovo.
// PREDVIDI (b): Back na listu predavanja -> ekran Students se skida sa back stacka, njegov
//   ViewModel se čisti: "StudentsViewModel cleared". Kad opet otvorim Students pravi se NOVI
//   ViewModel: "StudentsViewModel created" pa opet "Loaded N students", jer stari ne postoji.
// PREDVIDI (c): Airplane mode -> kratko spinner, pa poruka "No internet or the server is not
//   responding." i dugme Try again (UnknownHostException je IOException). Kad isključim
//   Airplane mode i kliknem Try again, učita se lista.
@Composable
fun StudentsRoute(modifier: Modifier = Modifier) {
    val viewModel: StudentsViewModel = viewModel { StudentsViewModel() }
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    StudentsScreen(
        state = state,
        onRetry = viewModel::load,
        modifier = modifier
    )
}

@Composable
fun StudentsScreen(
    state: StudentsUiState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (state) {
        StudentsUiState.Loading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is StudentsUiState.Error -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = state.message,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = onRetry) {
                    Text(text = "Try again")
                }
            }
        }

        is StudentsUiState.Success -> {
            LazyColumn(
                modifier = modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        text = "Students (${state.students.size})",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                items(state.students, key = { it.id }) { student ->
                    StudentRow(student = student)
                }
            }
        }
    }
}

@Composable
fun StudentRow(student: StudentDto, modifier: Modifier = Modifier) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = student.photoUrl,                          // link iz JSON-a
                contentDescription = student.name,
                placeholder = ColorPainter(Color.LightGray),       // dok se slika preuzima
                error = ColorPainter(Color(0xFFE57373)),           // ako slika ne stigne
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = student.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${student.index} · year ${student.year}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Preview(name = "Students - Loading", showBackground = true)
@Composable
fun StudentsLoadingPreview() {
    Attendance1Theme {
        StudentsScreen(state = StudentsUiState.Loading, onRetry = {})
    }
}

@Preview(name = "Students - Success", showBackground = true)
@Composable
fun StudentsSuccessPreview() {
    Attendance1Theme {
        StudentsScreen(
            state = StudentsUiState.Success(
                listOf(
                    StudentDto(1, "Amina Bajrektarević", "IB101", 2, "https://example.com/a.png"),
                    StudentDto(2, "Tarik Hodžić", "IB102", 2, "https://example.com/b.png"),
                    StudentDto(3, "Lejla Kovačević", "IB103", 1, "https://example.com/c.png")
                )
            ),
            onRetry = {}
        )
    }
}

@Preview(name = "Students - Error", showBackground = true)
@Composable
fun StudentsErrorPreview() {
    Attendance1Theme {
        StudentsScreen(
            state = StudentsUiState.Error("No internet or the server is not responding."),
            onRetry = {}
        )
    }
}