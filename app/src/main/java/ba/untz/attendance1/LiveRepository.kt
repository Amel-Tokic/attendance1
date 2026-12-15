package ba.untz.attendance1

import kotlinx.coroutines.flow.Flow

interface LiveRepository {
    val currentUid: String?
    fun observeLecture(lectureId: String): Flow<LiveLecture?>
    fun observeCheckIns(lectureId: String): Flow<List<LiveCheckIn>>
    suspend fun openLecture(lectureId: String, code: String)
    suspend fun closeLecture(lectureId: String)

    /** null = uspjeh, inače poruka za korisnika */
    suspend fun checkIn(lectureId: String, code: String): String?
}