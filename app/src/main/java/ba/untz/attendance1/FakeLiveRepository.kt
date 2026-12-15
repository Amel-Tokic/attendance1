package ba.untz.attendance1

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow

class FakeLiveRepository : LiveRepository {

    override val currentUid: String = "me"

    private val lecture = MutableStateFlow<LiveLecture?>(null)
    private var code = ""

    override fun observeLecture(lectureId: String): Flow<LiveLecture?> = lecture

    // Simulirani studenti stižu jedan po jedan, svakih 1,5 s.
    // Vrijeme prijave je pomjereno po 2 minute, da neki kasne.
    override fun observeCheckIns(lectureId: String): Flow<List<LiveCheckIn>> = flow {
        val openedAt = lecture.value?.openedAt ?: System.currentTimeMillis()
        val arrived = mutableListOf<LiveCheckIn>()
        emit(emptyList())
        for ((i, name) in listOf("amina", "amir", "faris", "hedija", "selma", "elma").withIndex()) {
            delay(1_500)
            arrived += LiveCheckIn("fake-$i", "$name@rmas.test", code, openedAt + i * 2 * 60_000L)
            emit(arrived.toList())
        }
    }

    override suspend fun openLecture(lectureId: String, code: String) {
        this.code = code
        lecture.value = LiveLecture(
            id = lectureId,
            ownerUid = currentUid,
            open = true,
            openedAt = System.currentTimeMillis()
        )
    }

    override suspend fun closeLecture(lectureId: String) {
        lecture.value = lecture.value?.copy(open = false)
    }

    override suspend fun checkIn(lectureId: String, code: String): String? {
        val current = lecture.value
        return when {
            current == null || !current.open -> "Check-in is closed."
            code != this.code -> "Wrong code."
            else -> null
        }
    }
}