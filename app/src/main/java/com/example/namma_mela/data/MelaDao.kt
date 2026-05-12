package com.example.namma_mela.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MelaDao {
    @Query("SELECT * FROM seats WHERE dramaTitle = :dramaTitle ORDER BY id ASC")
    fun getSeatsForDrama(dramaTitle: String): Flow<List<Seat>>

    @Query("SELECT COUNT(*) FROM seats WHERE dramaTitle = :dramaTitle")
    suspend fun getSeatCountForDrama(dramaTitle: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSeats(seats: List<Seat>)

    @Update
    suspend fun updateSeat(seat: Seat)

    @Query("UPDATE seats SET isReserved = 0 WHERE dramaTitle = :dramaTitle")
    suspend fun clearReservationsForDrama(dramaTitle: String)

    @Query("SELECT * FROM comments ORDER BY timestamp DESC")
    fun getAllComments(): Flow<List<FanComment>>

    @Query("SELECT * FROM comments WHERE dramaTitle = :dramaTitle ORDER BY timestamp DESC")
    fun getCommentsForDrama(dramaTitle: String): Flow<List<FanComment>>

    @Insert
    suspend fun insertComment(comment: FanComment)

    @Query("SELECT * FROM dramas ORDER BY date ASC")
    fun getAllDramas(): Flow<List<Drama>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDrama(drama: Drama)

    @Delete
    suspend fun deleteDrama(drama: Drama)

    @Query("DELETE FROM dramas")
    suspend fun deleteAllDramas()

    @Query("DELETE FROM dramas WHERE title = :title")
    suspend fun deleteDramaByTitle(title: String)

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<User>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUser(user: User)

    @Update
    suspend fun updateUser(user: User)
}
