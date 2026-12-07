package ba.untz.attendance1

import android.util.Log
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class StudentsRepository(
    private val api: StudentsApi,
    private val dao: StudentDao
) {
    // Ekran čita samo iz baze; Flow šalje novu listu kad se tabela promijeni
    val students: Flow<List<StudentDto>> =
        dao.observeAll().map { list -> list.map { it.toDto() } }

    // PREDVIDI: ako api.getStudents() u refresh() baci IOException, izuzetak izlazi iz funkcije
    // prije upsertAll. U bazi se ništa ne mijenja: ostaje zadnja dobra lista (ili je prazna
    // ako se nikad nije uspjelo preuzeti). Zato se ekran i bez mreže može prikazati iz baze.
    suspend fun refresh() {
        val fresh = api.getStudents()
        dao.upsertAll(fresh.map { it.toEntity() })
        Log.d("Lab8", "Saved ${fresh.size} students, in database: ${dao.count()}")
    }
}