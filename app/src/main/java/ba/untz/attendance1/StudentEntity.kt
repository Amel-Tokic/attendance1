package ba.untz.attendance1

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey val id: Int,
    val name: String,
    @ColumnInfo(name = "student_index") val index: String,   // "index" je SQL riječ
    val year: Int,
    val photoUrl: String?
)

fun StudentDto.toEntity(): StudentEntity =
    StudentEntity(id = id, name = name, index = index, year = year, photoUrl = photoUrl)

fun StudentEntity.toDto(): StudentDto =
    StudentDto(id = id, name = name, index = index, year = year, photoUrl = photoUrl)