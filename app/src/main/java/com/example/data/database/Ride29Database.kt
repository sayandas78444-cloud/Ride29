package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.Ride29Dao
import com.example.data.model.User
import com.example.data.model.Booking
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [User::class, Booking::class], version = 1, exportSchema = false)
abstract class Ride29Database : RoomDatabase() {
    abstract fun ride29Dao(): Ride29Dao

    companion object {
        @Volatile
        private var INSTANCE: Ride29Database? = null

        fun getDatabase(context: Context, scope: CoroutineScope): Ride29Database {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    Ride29Database::class.java,
                    "ride29_database"
                )
                .addCallback(Ride29DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class Ride29DatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    val dao = database.ride29Dao()
                    
                    // 1. Seed Admin User
                    dao.insertUser(
                        User(
                            phone = "9999999999",
                            name = "Admin Owner",
                            role = "ADMIN",
                            status = "APPROVED"
                        )
                    )

                    // 2. Seed Customer User
                    dao.insertUser(
                        User(
                            phone = "1234567890",
                            name = "Sayan Das",
                            role = "CUSTOMER",
                            status = "APPROVED"
                        )
                    )

                    // 3. Seed Approved Driver
                    dao.insertUser(
                        User(
                            phone = "8888888888",
                            name = "Rajesh Gupta",
                            role = "DRIVER",
                            status = "APPROVED",
                            age = 32,
                            address = "Chelidanga, Asansol",
                            aadharNo = "4839-2910-4820",
                            vehicleNo = "WB-38-EV-2910",
                            driverPhoto = "driver_1",
                            vehiclePhoto = "toto_red"
                        )
                    )

                    // 4. Seed Pending Driver Request (For verification tests)
                    dao.insertUser(
                        User(
                            phone = "7777777777",
                            name = "Amit Mahato",
                            role = "DRIVER",
                            status = "PENDING",
                            age = 29,
                            address = "Gopalpur, Asansol",
                            aadharNo = "9201-4820-4100",
                            vehicleNo = "WB-38-EV-7777",
                            driverPhoto = "driver_2",
                            vehiclePhoto = "toto_green"
                        )
                    )

                    // 5. Seed Test Bookings
                    dao.insertBooking(
                        Booking(
                            bookingId = "R29-1001",
                            customerPhone = "1234567890",
                            customerName = "Sayan Das",
                            pickupLocation = "Asansol Market",
                            destination = "sentrum mall",
                            rideType = "Round Trip",
                            date = "2026-06-25",
                            time = "10:30 AM",
                            passengers = 3,
                            notes = "Wedding guest drop off, please pick up on time.",
                            category = "Wedding",
                            suggestedFare = "₹450 - ₹600",
                            status = "PENDING"
                        )
                    )

                    dao.insertBooking(
                        Booking(
                            bookingId = "R29-1002",
                            customerPhone = "1234567890",
                            customerName = "Sayan Das",
                            pickupLocation = "HLG more",
                            destination = "Court More",
                            rideType = "One Way",
                            date = "2026-06-24",
                            time = "09:00 AM",
                            passengers = 2,
                            notes = "Senior citizen travel, please drive slowly.",
                            category = "Hospital",
                            suggestedFare = "₹180 - ₹240",
                            status = "CONFIRMED",
                            driverId = "8888888888",
                            driverName = "Rajesh Gupta",
                            driverPhone = "8888888888",
                            vehicleDetails = "Red EV Toto (WB-38-EV-2910)"
                        )
                    )

                    dao.insertBooking(
                        Booking(
                            bookingId = "R29-1003",
                            customerPhone = "1234567890",
                            customerName = "Sayan Das",
                            pickupLocation = "Asansol Station",
                            destination = "Burnpur",
                            rideType = "Wait & Return",
                            date = "2026-06-20",
                            time = "05:15 PM",
                            passengers = 4,
                            notes = "Pick up family from station.",
                            category = "Station",
                            suggestedFare = "₹400 - ₹550",
                            status = "COMPLETED",
                            driverId = "8888888888",
                            driverName = "Rajesh Gupta",
                            driverPhone = "8888888888",
                            vehicleDetails = "Red EV Toto (WB-38-EV-2910)"
                        )
                    )
                }
            }
        }
    }
}
