package ba.untz.attendance1

const val LIVE_LECTURE_ID = "RMAS-9"

// dokument lectures/{lectureId}
data class LiveLecture(
    val id: String = "",
    val ownerUid: String = "",   // ko je otvorio prijavu (profesor)
    val open: Boolean = false,
    val openedAt: Long = 0
)

// dokument lectures/{lectureId}/checkins/{uid}
data class LiveCheckIn(
    val uid: String = "",
    val email: String = "",
    val code: String = "",
    val at: Long = 0
)

fun LiveCheckIn.displayName(): String = email.substringBefore("@")

// Late(minute) ako student stigne 5 ili više minuta nakon otvaranja, inače OnTime
fun LiveCheckIn.status(openedAt: Long): CheckInStatus {
    val minutes = ((at - openedAt) / 60_000).toInt()
    return if (minutes >= 5) CheckInStatus.Late(minutes) else CheckInStatus.OnTime
}