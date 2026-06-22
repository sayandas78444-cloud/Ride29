package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val phone: String,
    val name: String,
    val role: String, // "CUSTOMER", "DRIVER", "ADMIN"
    val status: String = "APPROVED", // "PENDING", "APPROVED", "REJECTED" (for drivers)
    val age: Int = 0,
    val address: String = "",
    val aadharNo: String = "",
    val vehicleNo: String = "",
    val driverPhoto: String = "",
    val vehiclePhoto: String = ""
)

@Entity(tableName = "bookings")
data class Booking(
    @PrimaryKey val bookingId: String,
    val customerPhone: String,
    val customerName: String,
    val pickupLocation: String,
    val destination: String,
    val rideType: String, // "One Way", "Round Trip", "Wait & Return"
    val date: String,
    val time: String,
    val passengers: Int,
    val notes: String = "",
    val category: String, // "General", "Hospital", "Wedding", "Station"
    val suggestedFare: String,
    val status: String, // "PENDING", "CONFIRMED", "COMPLETED", "CANCELLED"
    val driverId: String? = null,
    val driverName: String? = null,
    val driverPhone: String? = null,
    val vehicleDetails: String? = null
)
