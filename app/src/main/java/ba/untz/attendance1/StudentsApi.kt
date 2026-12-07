package ba.untz.attendance1

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET

// Putanja do fajla, relativno na BASE_URL. U Dijelu 5 mijenjate samo ovo.
const val STUDENTS_PATH = "api/students.json"
private const val BASE_URL = "https://raw.githubusercontent.com/Amel-Tokic/rmas-api/main/"
val json = Json { ignoreUnknownKeys = true }
interface StudentsApi {
    @GET(STUDENTS_PATH)
    suspend fun getStudents(): List<StudentDto>
}

object Network {
    private const val BASE_URL = "https://raw.githubusercontent.com/Amel-Tokic/rmas-api/main/"

    val json = Json { }

    val api: StudentsApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(StudentsApi::class.java)
}

/*
 * PREDVIDI Zadatak 3 a) Link s /blob/ vraća cijelu GitHub HTML stranicu, a ne sirovi JSON.
 *   Parsiranje bi palo sa SerializationException.
 * PREDVIDI Zadatak 3 b) Za privatan repozitorij raw link vraća 404 Not Found (HttpException 404).
 * PREDVIDI Zadatak 6 Bez INTERNET dozvole aplikacija PADNE kod prvog zahtjeva (nema try/catch).
 *   U Logcatu: SecurityException "Permission denied (missing INTERNET permission?)".
 */