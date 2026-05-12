package com.example.namma_mela.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

@Entity(tableName = "seats", primaryKeys = ["id", "dramaTitle"])
data class Seat(
    val id: String, // e.g., "A1"
    val dramaTitle: String, // Which play this seat belongs to
    val row: Int,
    val column: Int,
    val isReserved: Boolean = false
)

@Entity(tableName = "dramas")
data class Drama(
    @PrimaryKey val title: String,
    val posterUrl: String,
    val duration: String,
    val description: String,
    val date: String = "",
    val cast: List<CastMember> = emptyList()
)

data class CastMember(
    val name: String,
    val role: String,
    val imageUrl: String
)

@Entity(tableName = "comments")
data class FanComment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val dramaTitle: String, // Linked to specific play
    val author: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "users")
data class User(
    @PrimaryKey val email: String,
    val password: String
)

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromCastList(value: List<CastMember>?): String {
        return gson.toJson(value)
    }

    @TypeConverter
    fun toCastList(value: String): List<CastMember> {
        val listType = object : TypeToken<List<CastMember>>() {}.type
        return gson.fromJson(value, listType)
    }
}
