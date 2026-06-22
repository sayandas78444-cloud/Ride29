package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.User
import com.example.data.model.Booking
import com.example.data.repository.Ride29Repository
import com.example.data.repository.FareEstimate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.random.Random

sealed class RideScreen {
    object Onboarding : RideScreen()
    object Login : RideScreen()
    object Home : RideScreen()
    data class BookRide(val initialCategory: String = "General") : RideScreen()
    data class BookingConfirmation(val bookingId: String) : RideScreen()
    object MyBookings : RideScreen()
    object DriverRegistration : RideScreen()
    object DriverDashboard : RideScreen()
    object AdminPanel : RideScreen()
}

class Ride29ViewModel(val repository: Ride29Repository) : ViewModel() {

    // --- State Navigation ---
    private val _currentScreen = MutableStateFlow<RideScreen>(RideScreen.Onboarding)
    val currentScreen: StateFlow<RideScreen> = _currentScreen.asStateFlow()

    fun navigateTo(screen: RideScreen) {
        _currentScreen.value = screen
    }

    // --- User Session ---
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    // --- Active Customer Bookings ---
    val customerBookings: StateFlow<List<Booking>> = combine(
        _currentUser,
        repository.getAllBookingsFlow()
    ) { user, bookings ->
        val phone = user?.phone
        if (phone != null) {
            bookings.filter { it.customerPhone == phone }
        } else {
            emptyList()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Active Driver Bookings (Assigned or Available) ---
    val driverBookings: StateFlow<List<Booking>> = combine(
        _currentUser,
        repository.getAllBookingsFlow()
    ) { user, bookings ->
        val phone = user?.phone
        if (phone != null) {
            bookings.filter { it.driverId == phone || it.status == "PENDING" }
        } else {
            emptyList()
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Admins Lists ---
    val allBookings: StateFlow<List<Booking>> = repository.getAllBookingsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsers: StateFlow<List<User>> = repository.getAllUsersFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Suggested Live Fare Estimate ---
    private val _liveEstimate = MutableStateFlow<FareEstimate?>(null)
    val liveEstimate: StateFlow<FareEstimate?> = _liveEstimate.asStateFlow()

    fun calculateLiveFare(
        pickup: String,
        dest: String,
        rideType: String,
        timeOfDay: String,
        category: String,
        passengers: Int
    ) {
        viewModelScope.launch {
            val est = repository.estimateFareRange(pickup, dest, rideType, timeOfDay, category, passengers)
            _liveEstimate.value = est
        }
    }

    fun clearLiveFare() {
        _liveEstimate.value = null
    }

    // --- Authentication Actions ---
    fun login(phone: String, name: String, role: String) {
        if (phone.length < 10) {
            _authError.value = "Please enter a valid 10-digit mobile number."
            return
        }
        _authError.value = null
        viewModelScope.launch {
            val existing = repository.getUserByPhone(phone)
            if (existing != null) {
                // If logging in as an existing user, check role mismatch
                if (existing.role != role && existing.role != "ADMIN") {
                    // Force-switch or login under existing role
                    _currentUser.value = existing
                } else {
                    _currentUser.value = existing
                }
            } else {
                // Create brand new user profile
                val newUser = User(
                    phone = phone,
                    name = name.ifBlank { "User ${phone.takeLast(4)}" },
                    role = role,
                    status = if (role == "DRIVER") "PENDING" else "APPROVED" // Drivers must be verified by admin
                )
                repository.insertUser(newUser)
                _currentUser.value = newUser
            }

            // Route based on role
            val user = _currentUser.value
            if (user != null) {
                if (user.role == "ADMIN") {
                    _currentScreen.value = RideScreen.AdminPanel
                } else if (user.role == "DRIVER") {
                    if (user.status == "APPROVED") {
                        _currentScreen.value = RideScreen.DriverDashboard
                    } else {
                        // Keep driver on registration pending info
                        _currentScreen.value = RideScreen.DriverRegistration
                    }
                } else {
                    _currentScreen.value = RideScreen.Home
                }
            }
        }
    }

    fun logout() {
        _currentUser.value = null
        _currentScreen.value = RideScreen.Login
    }

    // --- Driver Registration Application ---
    fun registerDriver(
        name: String,
        phone: String,
        age: Int,
        address: String,
        aadhar: String,
        vehicleNo: String
    ) {
        viewModelScope.launch {
            val driver = User(
                phone = phone,
                name = name,
                role = "DRIVER",
                status = "PENDING",
                age = age,
                address = address,
                aadharNo = aadhar,
                vehicleNo = vehicleNo,
                driverPhoto = "driver_placeholder",
                vehiclePhoto = "vehicle_toto"
            )
            repository.insertUser(driver)
            _currentUser.value = driver
            _currentScreen.value = RideScreen.DriverRegistration
        }
    }

    // --- Admin Verification Hub ---
    fun approveDriver(driverPhone: String) {
        viewModelScope.launch {
            val driver = repository.getUserByPhone(driverPhone)
            if (driver != null && driver.role == "DRIVER") {
                val updated = driver.copy(status = "APPROVED")
                repository.updateUser(updated)
                // If active driver is currently logged in, update session
                if (_currentUser.value?.phone == driverPhone) {
                    _currentUser.value = updated
                }
            }
        }
    }

    fun rejectDriver(driverPhone: String) {
        viewModelScope.launch {
            val driver = repository.getUserByPhone(driverPhone)
            if (driver != null && driver.role == "DRIVER") {
                val updated = driver.copy(status = "REJECTED")
                repository.updateUser(updated)
                if (_currentUser.value?.phone == driverPhone) {
                    _currentUser.value = updated
                }
            }
        }
    }

    // --- Booking Ride Actions ---
    fun createBooking(
        pickup: String,
        destination: String,
        rideType: String,
        date: String,
        time: String,
        passengers: Int,
        notes: String,
        category: String
    ) {
        viewModelScope.launch {
            val user = _currentUser.value ?: return@launch
            val bId = "R29-${1000 + Random.nextInt(100, 999)}"
            val estimate = repository.estimateFareRange(pickup, destination, rideType, "Normal", category, passengers)
            
            val newBooking = Booking(
                bookingId = bId,
                customerPhone = user.phone,
                customerName = user.name,
                pickupLocation = pickup,
                destination = destination,
                rideType = rideType,
                date = date,
                time = time,
                passengers = passengers,
                notes = notes,
                category = category,
                suggestedFare = estimate.rangeString,
                status = "PENDING"
            )
            repository.insertBooking(newBooking)
            _currentScreen.value = RideScreen.BookingConfirmation(bId)
        }
    }

    // --- Driver Actions ---
    fun acceptBooking(bookingId: String) {
        val driver = _currentUser.value ?: return
        viewModelScope.launch {
            val original = repository.getBookingById(bookingId)
            if (original != null) {
                val updated = original.copy(
                    status = "CONFIRMED",
                    driverId = driver.phone,
                    driverName = driver.name,
                    driverPhone = driver.phone,
                    vehicleDetails = "EV Toto (${driver.vehicleNo})"
                )
                repository.updateBooking(updated)
            }
        }
    }

    fun completeBooking(bookingId: String) {
        viewModelScope.launch {
            val original = repository.getBookingById(bookingId)
            if (original != null) {
                val updated = original.copy(status = "COMPLETED")
                repository.updateBooking(updated)
            }
        }
    }

    fun cancelBooking(bookingId: String) {
        viewModelScope.launch {
            val original = repository.getBookingById(bookingId)
            if (original != null) {
                val updated = original.copy(status = "CANCELLED")
                repository.updateBooking(updated)
            }
        }
    }

    // --- Admin Fare Multiplier Management & Area Seeding (In-Memory Helper) ---
    private val _serviceAreas = MutableStateFlow(
        listOf(
            "Asansol Market", "Chelidanga", "HLG more", "Court More", "sentrum mall",
            "jubilee more", "Burnpur", "Neamatpur", "Sitarampur", "Kulti", "Barakar",
            "Chitra", "Gopalpur", "Fatehpur"
        )
    )
    val serviceAreas: StateFlow<List<String>> = _serviceAreas.asStateFlow()

    fun addServiceArea(area: String) {
        if (area.isNotBlank() && !_serviceAreas.value.contains(area)) {
            _serviceAreas.value = _serviceAreas.value + area
        }
    }
}

class Ride29ViewModelFactory(private val repository: Ride29Repository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(Ride29ViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return Ride29ViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
