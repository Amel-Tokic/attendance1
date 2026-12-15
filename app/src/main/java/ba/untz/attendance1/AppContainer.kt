package ba.untz.attendance1

import android.content.Context
import com.google.firebase.auth.FirebaseAuth

// PREDVIDI: kad bi u ruti ostalo samo viewModel(), kompajliranje bi PROŠLO, ali aplikacija bi
// PALA čim se otvori Students. Logcat: "Cannot create an instance of class ...StudentsViewModel"
// (NoSuchMethodException: StudentsViewModel.<init> []). Podrazumijevana fabrika zna napraviti
// samo ViewModel bez parametara, a naš traži repozitorije.
class AppContainer(context: Context) {
    private val database = AppDatabase.get(context)
    val settingsRepository = SettingsRepository(context.settingsDataStore)
    val studentsRepository = StudentsRepository(Network.api, database.studentDao())
    val liveRepository: LiveRepository = FakeLiveRepository()
    val authRepository = AuthRepository(FirebaseAuth.getInstance())
}