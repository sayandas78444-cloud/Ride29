package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.User
import com.example.data.model.Booking
import kotlinx.coroutines.flow.Flow

@Dao
interface Ride29Dao {
    // User Queries
    @Query("SELECT * FROM users WHERE phone = :phone LIMIT 1")
    suspend fun getUserByPhone(phone: String): User?

    @Query("SELECT * FROM users")
    fun getAllUsersFlow(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE role = 'DRIVER'")
    fun getAllDriversFlow(): Flow<List<User>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User)

    @Update
    suspend fun updateUser(user: User)

    // Booking Queries
    @Query("SELECT * FROM bookings ORDER BY bookingId DESC")
    fun getAllBookingsFlow(): Flow<List<Booking>>

    @Query("SELECT * FROM bookings WHERE customerPhone = :customerPhone ORDER BY bookingId DESC")
    fun getBookingsByCustomer(customerPhone: String): Flow<List<Booking>>

    @Query("SELECT * FROM bookings WHERE driverId = :driverId OR status = 'PENDING' ORDER BY bookingId DESC")
    fun getBookingsForDriver(driverId: String): Flow<List<Booking>>

    @Query("SELECT * FROM bookings WHERE bookingId = :bookingId")
    suspend fun getBookingById(bookingId: String): Booking?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: Booking)

    @Update
    suspend fun updateBooking(booking: Booking)
}
