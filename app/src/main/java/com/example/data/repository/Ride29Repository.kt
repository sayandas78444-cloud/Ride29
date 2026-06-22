package com.example.data.repository

import com.example.data.dao.Ride29Dao
import com.example.data.model.User
import com.example.data.model.Booking
import kotlinx.coroutines.flow.Flow
import kotlin.math.sqrt
import kotlin.math.roundToInt

class Ride29Repository(private val dao: Ride29Dao) {

    // --- Database Operations ---
    suspend fun getUserByPhone(phone: String): User? = dao.getUserByPhone(phone)
    fun getAllUsersFlow(): Flow<List<User>> = dao.getAllUsersFlow()
    fun getAllDriversFlow(): Flow<List<User>> = dao.getAllDriversFlow()
    suspend fun insertUser(user: User) = dao.insertUser(user)
    suspend fun updateUser(user: User) = dao.updateUser(user)

    fun getAllBookingsFlow(): Flow<List<Booking>> = dao.getAllBookingsFlow()
    fun getBookingsByCustomer(customerPhone: String): Flow<List<Booking>> = dao.getBookingsByCustomer(customerPhone)
    fun getBookingsForDriver(driverId: String): Flow<List<Booking>> = dao.getBookingsForDriver(driverId)
    suspend fun getBookingById(bookingId: String): Booking? = dao.getBookingById(bookingId)
    suspend fun insertBooking(booking: Booking) = dao.insertBooking(booking)
    suspend fun updateBooking(booking: Booking) = dao.updateBooking(booking)

    // --- Accurate Area Coordinate Map (Asansol & Nearby Areas) ---
    private val locationCoordinates = mapOf(
        "Asansol Market" to Pair(0.0, 0.0),
        "Chelidanga" to Pair(1.0, 1.0),
        "HLG more" to Pair(2.5, 0.5),
        "Court More" to Pair(1.8, 2.2),
        "sentrum mall" to Pair(3.2, 3.2),
        "jubilee more" to Pair(0.5, 4.0),
        "Burnpur" to Pair(1.5, -4.5),
        "Neamatpur" to Pair(-8.0, 1.5),
        "Sitarampur" to Pair(-6.2, 2.5),
        "Kulti" to Pair(-10.5, 3.5),
        "Barakar" to Pair(-14.2, 4.2),
        "Chitra" to Pair(1.2, 3.0),
        "Gopalpur" to Pair(-2.2, -3.2),
        "Fatehpur" to Pair(3.5, -2.5)
    )

    // --- Smart Fare Estimation Logic ---
    fun estimateFareRange(
        pickup: String,
        dest: String,
        rideType: String,
        timeOfDay: String, // "06:00 AM - 12:00 PM", "12:00 PM - 04:00 PM", "04:00 PM - 08:00 PM", "08:00 PM - 06:00 AM" (Night)
        category: String, // "General", "Hospital", "Wedding", "Station"
        passengers: Int
    ): FareEstimate {
        val pCoord = locationCoordinates[pickup] ?: Pair(0.0, 0.0)
        val dCoord = locationCoordinates[dest] ?: Pair(1.2, 1.2) // default offset if manual entry

        // Calculate straight line distance with a factor of 1.4 for driving winding roads
        val rawDist = sqrt(Math.pow(pCoord.first - dCoord.first, 2.0) + Math.pow(pCoord.second - dCoord.second, 2.0))
        val distanceKm = if (rawDist < 0.1) 1.5 else rawDist * 1.38

        // EV Rickshaw / Toto Fare Matrix (Offline Smart Rate)
        val baseFare = 40.0
        val perKmRate = 12.0

        var rideTypeMultiplier = 1.0
        when (rideType) {
            "One Way" -> rideTypeMultiplier = 1.0
            "Round Trip" -> rideTypeMultiplier = 1.70 // Discounted return
            "Wait & Return" -> rideTypeMultiplier = 2.10 // Includes driver idle waiting time
        }

        var timeMultiplier = 1.0
        if (timeOfDay.contains("08:00 PM") || timeOfDay.contains("Night")) {
            timeMultiplier = 1.25 // Night allowance surcharge for drivers
        } else if (timeOfDay.contains("04:00 PM") || timeOfDay.contains("08:00 PM")) {
            timeMultiplier = 1.10 // Evening peak hour traffic multiplier
        }

        var categorySurcharge = 0.0
        var categoryDiscount = 1.0
        when (category) {
            "Wedding" -> {
                categorySurcharge = 150.0 // Special booking coordination and priority decoration prep
            }
            "Hospital" -> {
                categoryDiscount = 0.90 // 10% Care discount for emergency medical rides (Corporate Social Responsibility)
            }
            "Station" -> {
                categorySurcharge = 30.0 // Platform luggage convenience fee
            }
        }

        // Apply capacity factor if passenger count is high for EV load
        val passengerFactor = if (passengers > 4) 1.15 else 1.0

        val computedFare = ((baseFare + (distanceKm * perKmRate)) * rideTypeMultiplier * timeMultiplier * passengerFactor * categoryDiscount) + categorySurcharge
        
        // Suggested Range (e.g., -10% and +15% of estimation for flex pricing)
        val minRangeValue = (computedFare * 0.9).roundToInt()
        val maxRangeValue = (computedFare * 1.15).roundToInt()

        // Formatting double to 1 decimal place
        val roundedDistance = (distanceKm * 10).roundToInt() / 10.0

        return FareEstimate(
            distanceKm = roundedDistance,
            minFare = minRangeValue,
            maxFare = maxRangeValue,
            rangeString = "₹$minRangeValue - ₹$maxRangeValue"
        )
    }
}

data class FareEstimate(
    val distanceKm: Double,
    val minFare: Int,
    val maxFare: Int,
    val rangeString: String
)
