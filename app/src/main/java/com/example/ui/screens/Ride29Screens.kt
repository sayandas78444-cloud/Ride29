package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.border
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Booking
import com.example.data.model.User
import com.example.ui.theme.*
import com.example.ui.viewmodel.Ride29ViewModel
import com.example.ui.viewmodel.RideScreen
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Ride29AppContent(viewModel: Ride29ViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    Scaffold(
        containerColor = BackgroundPureBlack,
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
                },
                label = "ScreenTransition"
            ) { screen ->
                when (screen) {
                    is RideScreen.Onboarding -> OnboardingScreen(
                        onGetStarted = { viewModel.navigateTo(RideScreen.Login) }
                    )
                    is RideScreen.Login -> LoginScreen(viewModel)
                    is RideScreen.Home -> HomeScreen(viewModel)
                    is RideScreen.BookRide -> BookRideScreen(viewModel, screen.initialCategory)
                    is RideScreen.BookingConfirmation -> BookingConfirmationScreen(viewModel, screen.bookingId)
                    is RideScreen.MyBookings -> MyBookingsScreen(viewModel)
                    is RideScreen.DriverRegistration -> DriverRegistrationScreen(viewModel)
                    is RideScreen.DriverDashboard -> DriverDashboardScreen(viewModel)
                    is RideScreen.AdminPanel -> AdminPanelScreen(viewModel)
                }
            }
        }
    }
}

// ==========================================
// 1. ONBOARDING SCREEN
// ==========================================
@Composable
fun OnboardingScreen(onGetStarted: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundPureBlack)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // Premium glowing central wheel/electric logo representation
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(220.dp)
                .drawBehind {
                    drawCircle(
                        Brush.radialGradient(
                            colors = listOf(RideRedPrimary.copy(alpha = 0.35f), Color.Transparent),
                            center = center,
                            radius = size.width / 1.3f
                        )
                    )
                }
        ) {
            Surface(
                modifier = Modifier.size(160.dp),
                shape = CircleShape,
                color = SurfaceDarkBlack,
                border = BorderStroke(2.dp, RideRedPrimary)
            ) {
                Column(
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.ElectricRickshaw,
                        contentDescription = "EV Ride icon",
                        tint = RideRedLight,
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "R29",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 28.sp,
                        color = Color.White,
                        fontFamily = FontFamily.SansSerif
                    )
                }
            }
        }

        // Branding and slogans
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "RIDE 29",
                fontWeight = FontWeight.Black,
                fontSize = 42.sp,
                color = Color.White,
                letterSpacing = 4.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "\"Go Anywhere. Return Assured.\"",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = RideRedLight,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Asansol's premier electric ride reservation platform. Focused on advance bookings, wedding caravans, hospital priority transport, and safe return journeys.",
                color = TextLightGray,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Onboarding Features Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            FeatureChip(icon = Icons.Outlined.EventAvailable, text = "Advance Book")
            FeatureChip(icon = Icons.Outlined.KeyboardBackspace, text = "Return Assured")
            FeatureChip(icon = Icons.Outlined.HealthAndSafety, text = "Priority EV")
        }

        // Action CTA
        Button(
            onClick = onGetStarted,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("get_started_button"),
            colors = ButtonDefaults.buttonColors(containerColor = RideRedPrimary),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "GET STARTED",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color.White
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next")
        }
    }
}

@Composable
fun FeatureChip(icon: ImageVector, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(SurfaceCardBlack)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .border(1.dp, SurfaceBorderRed, RoundedCornerShape(20.dp))
    ) {
        Icon(icon, contentDescription = text, tint = RideRedLight, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = text, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = TextLightGray)
    }
}

// ==========================================
// 2. LOGIN & REGISTRATION
// ==========================================
@Composable
fun LoginScreen(viewModel: Ride29ViewModel) {
    var phone by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("CUSTOMER") } // "CUSTOMER" or "DRIVER" or "ADMIN"
    val error by viewModel.authError.collectAsState()

    var showOtpDialog by remember { mutableStateOf(false) }
    var dummyOtp by remember { mutableStateOf("") }
    var userOtpInput by remember { mutableStateOf("") }

    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundPureBlack)
            .padding(24.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.height(24.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.ElectricRickshaw,
                    contentDescription = "Ride29",
                    tint = RideRedLight,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "RIDE29",
                    fontWeight = FontWeight.Black,
                    fontSize = 24.sp,
                    color = Color.White,
                    letterSpacing = 2.sp
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Enter your details to register or access your dashboard.",
                color = TextMutedGray,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Role selection
            Text("I am a:", color = TextLightGray, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("CUSTOMER", "DRIVER", "ADMIN").forEach { role ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selectedRole == role) RideRedPrimary else SurfaceCardBlack)
                            .clickable { selectedRole = role }
                            .border(1.dp, if (selectedRole == role) RideRedLight else SurfaceBorderRed, RoundedCornerShape(8.dp))
                    ) {
                        Text(
                            text = role,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Text Inputs
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Your Name") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("name_input"),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = RideRedPrimary,
                    unfocusedBorderColor = SurfaceBorderRed,
                    focusedLabelColor = RideRedLight,
                    unfocusedLabelColor = TextMutedGray
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = phone,
                onValueChange = { if (it.length <= 10) phone = it },
                label = { Text("10-Digit Phone Number") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("phone_input"),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = RideRedPrimary,
                    unfocusedBorderColor = SurfaceBorderRed,
                    focusedLabelColor = RideRedLight,
                    unfocusedLabelColor = TextMutedGray
                )
            )

            if (error != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(error!!, color = RideRedLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Visual Credentials Hint Card
        Column(modifier = Modifier.fillMaxWidth()) {
            Surface(
                color = SurfaceDarkBlack,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, SurfaceBorderRed),
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Demo Accounts to Quick-Test:", color = RideRedLight, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    DemoCredentialsRow(role = "Customer", phone = "1234567890", name = "Sayan Das")
                    DemoCredentialsRow(role = "Driver (Approved)", phone = "8888888888", name = "Rajesh Gupta")
                    DemoCredentialsRow(role = "Driver (Pending)", phone = "7777777777", name = "Amit Mahato")
                    DemoCredentialsRow(role = "Admin Manager", phone = "9999999999", name = "Admin Owner")
                }
            }

            // Verify button
            Button(
                onClick = {
                    if (phone.length == 10) {
                        dummyOtp = (1000 + kotlin.random.Random.nextInt(9000)).toString()
                        showOtpDialog = true
                    } else {
                        viewModel.login(phone, name, selectedRole)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("login_button"),
                colors = ButtonDefaults.buttonColors(containerColor = RideRedPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("VERIFY & LOG IN", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
            }
        }
    }

    if (showOtpDialog) {
        AlertDialog(
            onDismissRequest = { showOtpDialog = false },
            containerColor = SurfaceDarkBlack,
            title = {
                Text("Verify Mobile OTP", color = Color.White, fontWeight = FontWeight.Bold)
            },
            text = {
                Column {
                    Text(
                        text = "Ride29 has simulated an OTP request for +91 $phone.",
                        color = TextLightGray,
                        fontSize = 13.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SurfaceCardBlack),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("SIMULATED OTP SMS CODE", color = TextMutedGray, fontSize = 10.sp)
                            Text(
                                text = dummyOtp,
                                color = RideRedLight,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 4.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = userOtpInput,
                        onValueChange = { userOtpInput = it },
                        placeholder = { Text("Enter 4-digit code", color = TextMutedGray) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = RideRedPrimary,
                            unfocusedBorderColor = SurfaceBorderRed
                        )
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showOtpDialog = false
                        viewModel.login(phone, name, selectedRole)
                    }
                ) {
                    Text("CONFIRM", color = RideRedLight, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showOtpDialog = false }) {
                    Text("CANCEL", color = TextMutedGray)
                }
            }
        )
    }
}

@Composable
fun DemoCredentialsRow(role: String, phone: String, name: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(role, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text(name, color = TextMutedGray, fontSize = 10.sp)
        }
        Text(phone, color = TextLightGray, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold)
    }
}

// ==========================================
// 3. HOME SCREEN
// ==========================================
@Composable
fun HomeScreen(viewModel: Ride29ViewModel) {
    val user by viewModel.currentUser.collectAsState()
    val activeBookings by viewModel.customerBookings.collectAsState()
    val areas by viewModel.serviceAreas.collectAsState()
    
    val pendingBooking = activeBookings.firstOrNull { it.status == "PENDING" || it.status == "CONFIRMED" }

    // Fare Estimator UI States
    var calcPickup by remember { mutableStateOf(areas.firstOrNull() ?: "Asansol Market") }
    var calcDest by remember { mutableStateOf(areas.getOrNull(2) ?: "HLG more") }
    var calcRideType by remember { mutableStateOf("One Way") }
    var calcCategory by remember { mutableStateOf("General") }

    val estimatedFare = remember(calcPickup, calcDest, calcRideType, calcCategory) {
        viewModel.repository.estimateFareRange(
            pickup = calcPickup,
            dest = calcDest,
            rideType = calcRideType,
            timeOfDay = "10:00 AM",
            category = calcCategory,
            passengers = 1
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundPureBlack)
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top branding row
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.ElectricRickshaw,
                        contentDescription = "Ride29 logo",
                        tint = RideRedLight,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("RIDE29", fontWeight = FontWeight.Black, fontSize = 20.sp, color = Color.White)
                        Text("\"Go Anywhere. Return Assured.\"", fontSize = 9.sp, color = RideRedLight, fontWeight = FontWeight.Bold)
                    }
                }

                // Profile action card
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(SurfaceDarkBlack)
                        .clickable { viewModel.logout() }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .border(1.dp, SurfaceBorderRed, RoundedCornerShape(20.dp))
                ) {
                    Icon(Icons.Filled.Logout, contentDescription = "Logout", tint = RideRedLight, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Exit", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = SurfaceBorderRed, thickness = 1.dp)
            Spacer(modifier = Modifier.height(16.dp))

            // Welcome greeting
            Text(
                text = "Hello, ${user?.name ?: "Rider"} 👋",
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color.Green)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Asansol & Burnpur Premium EV Totos active", color = TextMutedGray, fontSize = 12.sp)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Big Urgent Promo/Identity Screen Banner (Prevents "AI Slop")
            Card(
                colors = CardDefaults.cardColors(containerColor = RideRedPrimary),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(0.6f)) {
                        Text(
                            text = "Trusted planned journeys only",
                            fontWeight = FontWeight.Light,
                            fontSize = 11.sp,
                            color = TextLightGray
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Assured Return Rides",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "We avoid random shared street-hail trips to prioritize safety, clean cabins, and family wedding bookings.",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 10.sp,
                            lineHeight = 15.sp
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(0.4f)
                            .height(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ElectricRickshaw,
                            contentDescription = "EV Rickshaw icon",
                            tint = Color.White,
                            modifier = Modifier.size(80.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // QUICK FARE ESTIMATOR CARD TOOL
            Surface(
                color = SurfaceCardBlack,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, RideRedPrimary.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth().testTag("fare_estimator_card")
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Calculate,
                                contentDescription = "Calculator",
                                tint = RideRedLight,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Live EV Fare Estimator",
                                color = Color.White,
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp
                            )
                        }
                        Text(
                            "DIRECT PRICE",
                            color = RideRedLight,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(RideRedPrimary.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // PICKUP SELECTOR ROW
                    Text("Starting Point:", color = TextLightGray, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    var expandedPickup by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedCard(
                            onClick = { expandedPickup = true },
                            colors = CardDefaults.outlinedCardColors(containerColor = SurfaceDarkBlack),
                            border = BorderStroke(1.dp, SurfaceBorderRed),
                            modifier = Modifier.fillMaxWidth().testTag("calc_pickup_selector")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(calcPickup, color = Color.White, fontSize = 13.sp, maxLines = 1)
                                Icon(Icons.Filled.ArrowDropDown, contentDescription = "Dropdown", tint = Color.White)
                            }
                        }
                        DropdownMenu(
                            expanded = expandedPickup,
                            onDismissRequest = { expandedPickup = false },
                            modifier = Modifier.background(SurfaceDarkBlack)
                        ) {
                            areas.forEach { area ->
                                DropdownMenuItem(
                                    text = { Text(area, color = Color.White, fontSize = 13.sp) },
                                    onClick = {
                                        calcPickup = area
                                        expandedPickup = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // DESTINATION SELECTOR ROW
                    Text("Destination Point:", color = TextLightGray, fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    var expandedDest by remember { mutableStateOf(false) }
                    Box(modifier = Modifier.fillMaxWidth()) {
                        OutlinedCard(
                            onClick = { expandedDest = true },
                            colors = CardDefaults.outlinedCardColors(containerColor = SurfaceDarkBlack),
                            border = BorderStroke(1.dp, SurfaceBorderRed),
                            modifier = Modifier.fillMaxWidth().testTag("calc_destination_selector")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(calcDest, color = Color.White, fontSize = 13.sp, maxLines = 1)
                                Icon(Icons.Filled.ArrowDropDown, contentDescription = "Dropdown", tint = Color.White)
                            }
                        }
                        DropdownMenu(
                            expanded = expandedDest,
                            onDismissRequest = { expandedDest = false },
                            modifier = Modifier.background(SurfaceDarkBlack)
                        ) {
                            areas.forEach { area ->
                                DropdownMenuItem(
                                    text = { Text(area, color = Color.White, fontSize = 13.sp) },
                                    onClick = {
                                        calcDest = area
                                        expandedDest = false
                                    }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // QUICK STRATEGY SELECTION
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Trip Strategy:", color = TextLightGray, fontSize = 10.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(32.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(SurfaceDarkBlack)
                                    .border(1.dp, SurfaceBorderRed, RoundedCornerShape(6.dp))
                            ) {
                                listOf("One Way", "Round Trip").forEach { type ->
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .background(if (calcRideType == type) RideRedPrimary else Color.Transparent)
                                            .clickable { calcRideType = type }
                                    ) {
                                        Text(type, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text("Category Adjuster:", color = TextLightGray, fontSize = 10.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(32.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(SurfaceDarkBlack)
                                    .border(1.dp, SurfaceBorderRed, RoundedCornerShape(6.dp))
                            ) {
                                listOf("General", "Hospital").forEach { cat ->
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .background(if (calcCategory == cat) RideRedPrimary else Color.Transparent)
                                            .clickable { calcCategory = cat }
                                    ) {
                                        Text(cat, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    HorizontalDivider(color = SurfaceBorderRed.copy(alpha = 0.4f), thickness = 1.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Estimated Distance", color = TextMutedGray, fontSize = 11.sp)
                            Text("${estimatedFare.distanceKm} km", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text("Suggested Direct Fare", color = TextMutedGray, fontSize = 11.sp)
                            Text(
                                text = estimatedFare.rangeString,
                                color = Color.Green,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                modifier = Modifier.testTag("calc_estimated_fare_text")
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Booking categories
            Text("E-Toto Specializations:", color = TextLightGray, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CategoryButton(
                    modifier = Modifier.weight(1f),
                    title = "Hospital Ride",
                    icon = Icons.Filled.LocalHospital,
                    description = "Emergency care disc.",
                    onClick = { viewModel.navigateTo(RideScreen.BookRide("Hospital")) }
                )
                CategoryButton(
                    modifier = Modifier.weight(1f),
                    title = "Wedding Transport",
                    icon = Icons.Filled.VolunteerActivism,
                    description = "Family fleet reservation",
                    onClick = { viewModel.navigateTo(RideScreen.BookRide("Wedding")) }
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CategoryButton(
                    modifier = Modifier.weight(1f),
                    title = "Station Pickup",
                    icon = Icons.Filled.DirectionsTransit,
                    description = "Avoid station over-charges",
                    onClick = { viewModel.navigateTo(RideScreen.BookRide("Station")) }
                )
                CategoryButton(
                    modifier = Modifier.weight(1f),
                    title = "Normal Advance",
                    icon = Icons.Filled.Timelapse,
                    description = "Planned local travels",
                    onClick = { viewModel.navigateTo(RideScreen.BookRide("General")) }
                )
            }
        }

        // Active booking progress widget / Book Now triggers at the bottom
        Column(modifier = Modifier.fillMaxWidth()) {
            if (pendingBooking != null) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = SurfaceCardBlack),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, if (pendingBooking.status == "CONFIRMED") StatusConfirmed.copy(alpha = 0.5f) else StatusPending.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .clickable { viewModel.navigateTo(RideScreen.BookingConfirmation(pendingBooking.bookingId)) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (pendingBooking.status == "CONFIRMED") StatusConfirmed.copy(alpha = 0.15f) else StatusPending.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (pendingBooking.status == "CONFIRMED") Icons.Filled.CheckCircle else Icons.Filled.HourglassEmpty,
                                contentDescription = "Active ride status",
                                tint = if (pendingBooking.status == "CONFIRMED") StatusConfirmed else StatusPending
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Active Reserved Ride • ${pendingBooking.bookingId}", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("${pendingBooking.pickupLocation} ➔ ${pendingBooking.destination}", color = TextLightGray, fontSize = 10.sp)
                        }
                        Text(
                            text = pendingBooking.status,
                            color = if (pendingBooking.status == "CONFIRMED") StatusConfirmed else StatusPending,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { viewModel.navigateTo(RideScreen.MyBookings) },
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("home_bookings_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = SurfaceDarkBlack),
                    border = BorderStroke(1.dp, SurfaceBorderRed),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Filled.Book, contentDescription = "Bookings list", tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("BOOKINGS", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                }

                Button(
                    onClick = { viewModel.navigateTo(RideScreen.BookRide("General")) },
                    modifier = Modifier
                        .weight(1.3f)
                        .height(54.dp)
                        .testTag("book_ride_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = RideRedPrimary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Filled.AddLocation, contentDescription = "Book", tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("RESERVE NOW", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
fun CategoryButton(
    modifier: Modifier = Modifier,
    title: String,
    icon: ImageVector,
    description: String,
    onClick: () -> Unit
) {
    Surface(
        color = SurfaceCardBlack,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, SurfaceBorderRed),
        modifier = modifier.clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(RideRedPrimary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = RideRedLight, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(2.dp))
                Text(description, color = TextMutedGray, fontSize = 9.sp, lineHeight = 11.sp)
            }
        }
    }
}

// ==========================================
// 4. BOOK RIDE SCREEN
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookRideScreen(viewModel: Ride29ViewModel, category: String) {
    val areas by viewModel.serviceAreas.collectAsState()
    val estimate by viewModel.liveEstimate.collectAsState()

    var pickup by remember { mutableStateOf(areas.first()) }
    var destination by remember { mutableStateOf(areas[2]) }
    var pickupManual by remember { mutableStateOf("") }
    var destManual by remember { mutableStateOf("") }
    var isManualPickup by remember { mutableStateOf(false) }
    var isManualDest by remember { mutableStateOf(false) }

    var rideType by remember { mutableStateOf("One Way") } // "One Way", "Round Trip", "Wait & Return"
    var date by remember { mutableStateOf("2026-06-25") }
    var time by remember { mutableStateOf("10:00 AM") }
    var passengers by remember { mutableStateOf(1) }
    var notes by remember { mutableStateOf("") }

    // Dropdown States
    var showPickupDropdown by remember { mutableStateOf(false) }
    var showDestDropdown by remember { mutableStateOf(false) }

    // Live Auto-recalculation
    LaunchedEffect(pickup, destination, isManualPickup, isManualDest, pickupManual, destManual, rideType, date, time, passengers) {
        val finalP = if (isManualPickup) pickupManual else pickup
        val finalD = if (isManualDest) destManual else destination
        viewModel.calculateLiveFare(
            pickup = finalP,
            dest = finalD,
            rideType = rideType,
            timeOfDay = time,
            category = category,
            passengers = passengers
        )
    }

    DisposableEffect(Unit) {
        onDispose { viewModel.clearLiveFare() }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundPureBlack)
            .padding(16.dp)
    ) {
        // App bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewModel.navigateTo(RideScreen.Home) }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Request EV Reservation",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 18.sp
                )
            }
            Text(
                text = "$category Ride",
                color = RideRedLight,
                fontWeight = FontWeight.Black,
                fontSize = 11.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(RideRedPrimary.copy(alpha = 0.2f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // PICKUP DETAILS
            item {
                Surface(
                    color = SurfaceDarkBlack,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SurfaceBorderRed)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("1. Pickup Location", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            
                            // Map Selector Toggle
                            TextButton(onClick = { isManualPickup = !isManualPickup }) {
                                Text(if (isManualPickup) "Use List" else "Enter Manually", color = RideRedLight, fontSize = 11.sp)
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))

                        if (isManualPickup) {
                            OutlinedTextField(
                                value = pickupManual,
                                onValueChange = { pickupManual = it },
                                placeholder = { Text("Enter manual address/landmark", color = TextMutedGray) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = RideRedPrimary,
                                    unfocusedBorderColor = SurfaceBorderRed
                                )
                            )
                        } else {
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.weight(1f)) {
                                    OutlinedCard(
                                        onClick = { showPickupDropdown = true },
                                        colors = CardDefaults.outlinedCardColors(containerColor = SurfaceCardBlack),
                                        border = BorderStroke(1.dp, SurfaceBorderRed),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .padding(12.dp)
                                                .fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(pickup, color = Color.White, fontSize = 14.sp)
                                            Icon(Icons.Filled.ArrowDropDown, contentDescription = "Dropdown", tint = Color.White)
                                        }
                                    }
                                    DropdownMenu(
                                        expanded = showPickupDropdown,
                                        onDismissRequest = { showPickupDropdown = false },
                                        modifier = Modifier.background(SurfaceDarkBlack)
                                    ) {
                                        areas.forEach { area ->
                                            DropdownMenuItem(
                                                text = { Text(area, color = Color.White) },
                                                onClick = {
                                                    pickup = area
                                                    showPickupDropdown = false
                                                }
                                            )
                                        }
                                    }
                                }
                                
                                Spacer(modifier = Modifier.width(8.dp))

                                // Current Location simulator
                                IconButton(
                                    onClick = {
                                        pickup = "Asansol Market" // simulation
                                        isManualPickup = false
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(RideRedPrimary.copy(alpha = 0.15f))
                                ) {
                                    Icon(Icons.Filled.MyLocation, contentDescription = "Set Current Location", tint = RideRedLight)
                                }
                            }
                        }
                    }
                }
            }

            // DESTINATION DETAILS
            item {
                Surface(
                    color = SurfaceDarkBlack,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SurfaceBorderRed)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("2. Destination", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            TextButton(onClick = { isManualDest = !isManualDest }) {
                                Text(if (isManualDest) "Use List" else "Enter Manually", color = RideRedLight, fontSize = 11.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        if (isManualDest) {
                            OutlinedTextField(
                                value = destManual,
                                onValueChange = { destManual = it },
                                placeholder = { Text("Enter manual destination address", color = TextMutedGray) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = RideRedPrimary,
                                    unfocusedBorderColor = SurfaceBorderRed
                                )
                            )
                        } else {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                OutlinedCard(
                                    onClick = { showDestDropdown = true },
                                    colors = CardDefaults.outlinedCardColors(containerColor = SurfaceCardBlack),
                                    border = BorderStroke(1.dp, SurfaceBorderRed),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .padding(12.dp)
                                            .fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(destination, color = Color.White, fontSize = 14.sp)
                                        Icon(Icons.Filled.ArrowDropDown, contentDescription = "Dropdown", tint = Color.White)
                                    }
                                }
                                DropdownMenu(
                                    expanded = showDestDropdown,
                                    onDismissRequest = { showDestDropdown = false },
                                    modifier = Modifier.background(SurfaceDarkBlack)
                                ) {
                                    areas.forEach { area ->
                                        DropdownMenuItem(
                                            text = { Text(area, color = Color.White) },
                                            onClick = {
                                                destination = area
                                                showDestDropdown = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // RIDE CONFIGURATION (Type, Date, Passengers)
            item {
                Surface(
                    color = SurfaceDarkBlack,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SurfaceBorderRed)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("3. Reservation Parameters", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        
                        Spacer(modifier = Modifier.height(14.dp))

                        // Ride Type segmented picker
                        Text("Booking Trip Strategy:", color = TextLightGray, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("One Way", "Round Trip", "Wait & Return").forEach { type ->
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(40.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (rideType == type) RideRedPrimary else SurfaceCardBlack)
                                        .clickable { rideType = type }
                                        .border(1.dp, if (rideType == type) RideRedLight else SurfaceBorderRed, RoundedCornerShape(6.dp))
                                ) {
                                    Text(type, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Date & Time quick select
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Reserve Date:", color = TextLightGray, fontSize = 11.sp)
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedCard(
                                    colors = CardDefaults.outlinedCardColors(containerColor = SurfaceCardBlack),
                                    border = BorderStroke(1.dp, SurfaceBorderRed),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(date, color = Color.White, fontSize = 12.sp, modifier = Modifier.padding(12.dp))
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Starting Time:", color = TextLightGray, fontSize = 11.sp)
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedCard(
                                    colors = CardDefaults.outlinedCardColors(containerColor = SurfaceCardBlack),
                                    border = BorderStroke(1.dp, SurfaceBorderRed),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(time, color = Color.White, fontSize = 12.sp, modifier = Modifier.padding(12.dp))
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Passengers
                        Text("Expected Passengers (Max 6 for E-Toto):", color = TextLightGray, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("$passengers Passenger(s)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { if (passengers > 1) passengers-- },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(SurfaceCardBlack)
                                ) {
                                    Icon(Icons.Filled.Remove, contentDescription = "Fewer", tint = Color.White)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                IconButton(
                                    onClick = { if (passengers < 6) passengers++ },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(SurfaceCardBlack)
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = "More", tint = Color.White)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Notes for drivers
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text("Special notes for E-Toto Pilot", fontSize = 11.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = false,
                            maxLines = 2,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = RideRedPrimary,
                                unfocusedBorderColor = SurfaceBorderRed,
                                focusedLabelColor = RideRedLight,
                                unfocusedLabelColor = TextMutedGray
                            )
                        )
                    }
                }
            }

            // SMART FARE ESTIMATOR CARD
            item {
                Surface(
                    color = Color(0xFF0F0707), // Very premium matching dark red tint
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, RideRedPrimary.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Calculate, contentDescription = "Fare Estimate", tint = RideRedLight)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Smart Fare Estimate", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                            }
                            Text(
                                "M3 Dynamic Tolls",
                                color = RideRedLight,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (estimate != null) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text("Est. Travel Distance", color = TextMutedGray, fontSize = 11.sp)
                                    Text("${estimate!!.distanceKm} km", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Suggested Fare Range", color = TextMutedGray, fontSize = 11.sp)
                                    Text(
                                        text = estimate!!.rangeString,
                                        color = Color.Green,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 20.sp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "*Suggested price serves as a direct negotiation bracket for advance drivers. Ride29 guarantees zero platform комиссии/surge-gouging.",
                                color = TextMutedGray,
                                fontSize = 9.sp,
                                lineHeight = 13.sp
                            )
                        } else {
                            Text("Calculating best local rate range...", color = TextMutedGray, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Book Button
        Button(
            onClick = {
                val finalP = if (isManualPickup) pickupManual.ifBlank { "Manual pickup" } else pickup
                val finalD = if (isManualDest) destManual.ifBlank { "Manual destination" } else destination
                viewModel.createBooking(
                    pickup = finalP,
                    destination = finalD,
                    rideType = rideType,
                    date = date,
                    time = time,
                    passengers = passengers,
                    notes = notes,
                    category = category
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("confirm_booking_button"),
            colors = ButtonDefaults.buttonColors(containerColor = RideRedPrimary),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                "BOOK ASSURED EV RIDE",
                fontWeight = FontWeight.Black,
                fontSize = 15.sp,
                letterSpacing = 1.sp,
                color = Color.White
            )
        }
    }
}

// ==========================================
// 5. BOOKING CONFIRMATION SCREEN
// ==========================================
@Composable
fun BookingConfirmationScreen(viewModel: Ride29ViewModel, bookingId: String) {
    val allBookings by viewModel.allBookings.collectAsState()
    val booking = allBookings.firstOrNull { it.bookingId == bookingId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundPureBlack)
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(modifier = Modifier.height(16.dp))
            Surface(
                modifier = Modifier.size(72.dp),
                shape = CircleShape,
                color = if (booking?.status == "CONFIRMED") StatusConfirmed.copy(alpha = 0.15f) else StatusPending.copy(alpha = 0.15f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (booking?.status == "CONFIRMED") Icons.Filled.CheckCircle else Icons.Filled.HourglassTop,
                        contentDescription = "Success",
                        tint = if (booking?.status == "CONFIRMED") StatusConfirmed else StatusPending,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (booking?.status == "CONFIRMED") "Reservation Confirmed!" else "Reservation Requested!",
                fontWeight = FontWeight.Black,
                color = Color.White,
                fontSize = 22.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Booking ID: ${booking?.bookingId ?: bookingId}",
                color = RideRedLight,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Booking summary specs card
            Surface(
                color = SurfaceDarkBlack,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, SurfaceBorderRed),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("RESERVATION SUMMARY", color = TextMutedGray, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    SummaryDetailRow(label = "Category", value = "${booking?.category} Travel")
                    SummaryDetailRow(label = "Pickup", value = booking?.pickupLocation ?: "Loading")
                    SummaryDetailRow(label = "Destination", value = booking?.destination ?: "Loading")
                    SummaryDetailRow(label = "Trip Strategy", value = booking?.rideType ?: "Loading")
                    SummaryDetailRow(label = "Scheduled", value = "${booking?.date} at ${booking?.time}")
                    SummaryDetailRow(label = "Passengers", value = "${booking?.passengers} Traveler(s)")
                    if (!booking?.notes.isNullOrBlank()) {
                        SummaryDetailRow(label = "Driver Notes", value = booking!!.notes)
                    }
                    SummaryDetailRow(label = "Suggested Fare", value = booking?.suggestedFare ?: "Calculated", valueColor = Color.Green)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // DRIVER CARD HUB
            if (booking != null) {
                if (booking.status == "PENDING") {
                    Surface(
                        color = SurfaceCardBlack,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, SurfaceBorderRed)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "COMPILING DRIVER MATCH",
                                color = StatusPending,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            CircularProgressIndicator(
                                color = RideRedLight,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                "Matching your advance reservation with pre-screened trusted drivers in Asansol. You'll receive prompt driver call verification shortly.",
                                color = TextMutedGray,
                                fontSize = 10.sp,
                                textAlign = TextAlign.Center,
                                lineHeight = 14.sp
                            )
                        }
                    }
                } else if (booking.status == "CONFIRMED") {
                    Surface(
                        color = SurfaceCardBlack,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, StatusConfirmed.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("YOUR ASSIGNED PILOT", color = StatusConfirmed, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(RideRedPrimary.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Person, contentDescription = "Driver pic", tint = Color.White, modifier = Modifier.size(28.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(booking.driverName ?: "Rajesh Gupta", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Star, contentDescription = "Rating", tint = StatusPending, modifier = Modifier.size(12.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("4.9 Rated Trusted Driver", color = TextMutedGray, fontSize = 11.sp)
                                    }
                                }
                                IconButton(
                                    onClick = { /* call sim */ },
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(StatusConfirmed.copy(alpha = 0.15f))
                                ) {
                                    Icon(Icons.Filled.Phone, contentDescription = "Call Pilot", tint = StatusConfirmed)
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = SurfaceBorderRed, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Column {
                                    Text("EV Vehicle Details", color = TextMutedGray, fontSize = 10.sp)
                                    Text(booking.vehicleDetails ?: "EV Toto", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Contact Driver", color = TextMutedGray, fontSize = 10.sp)
                                    Text(booking.driverPhone ?: "+91 88888 88888", color = RideRedLight, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Action Hub
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (booking?.status == "PENDING" || booking?.status == "CONFIRMED") {
                    Button(
                        onClick = {
                            viewModel.cancelBooking(bookingId)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SurfaceDarkBlack),
                        border = BorderStroke(1.dp, RideRedPrimary),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("CANCEL TRIP", color = RideRedLight, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }

                Button(
                    onClick = { viewModel.navigateTo(RideScreen.Home) },
                    colors = ButtonDefaults.buttonColors(containerColor = RideRedPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1.2f)
                ) {
                    Text("BACK TO HOME", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun SummaryDetailRow(label: String, value: String, valueColor: Color = Color.White) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = TextMutedGray, fontSize = 12.sp)
        Text(value, color = valueColor, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, textAlign = TextAlign.End, modifier = Modifier.widthIn(max = 200.dp))
    }
}

// ==========================================
// 6. MY BOOKINGS SCREEN
// ==========================================
@Composable
fun MyBookingsScreen(viewModel: Ride29ViewModel) {
    val bookings by viewModel.customerBookings.collectAsState()
    var selectedTab by remember { mutableStateOf("Upcoming") } // "Upcoming", "Completed", "Cancelled"

    val filteredList = when (selectedTab) {
        "Upcoming" -> bookings.filter { it.status == "PENDING" || it.status == "CONFIRMED" }
        "Completed" -> bookings.filter { it.status == "COMPLETED" }
        else -> bookings.filter { it.status == "CANCELLED" }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundPureBlack)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { viewModel.navigateTo(RideScreen.Home) }) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text("My Bookings History", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Toggle Tabs
        TabRow(
            selectedTabIndex = when (selectedTab) {
                "Upcoming" -> 0
                "Completed" -> 1
                else -> 2
            },
            containerColor = SurfaceDarkBlack,
            contentColor = RideRedLight,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[if (selectedTab == "Upcoming") 0 else if (selectedTab == "Completed") 1 else 2]),
                    color = RideRedPrimary
                )
            }
        ) {
            Tab(selected = selectedTab == "Upcoming", onClick = { selectedTab = "Upcoming" }) {
                Text("Upcoming", color = Color.White, modifier = Modifier.padding(12.dp), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Tab(selected = selectedTab == "Completed", onClick = { selectedTab = "Completed" }) {
                Text("Completed", color = Color.White, modifier = Modifier.padding(12.dp), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
            Tab(selected = selectedTab == "Cancelled", onClick = { selectedTab = "Cancelled" }) {
                Text("Cancelled", color = Color.White, modifier = Modifier.padding(12.dp), fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (filteredList.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Outlined.BookOnline, contentDescription = "Empty", tint = TextMutedGray, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No bookings found in this category.", color = TextMutedGray, fontSize = 14.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredList) { b ->
                    Surface(
                        color = SurfaceDarkBlack,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SurfaceBorderRed),
                        modifier = Modifier.fillMaxWidth().clickable {
                            viewModel.navigateTo(RideScreen.BookingConfirmation(b.bookingId))
                        }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = when (b.category) {
                                            "Hospital" -> Icons.Filled.LocalHospital
                                            "Wedding" -> Icons.Filled.VolunteerActivism
                                            "Station" -> Icons.Filled.DirectionsTransit
                                            else -> Icons.Filled.ElectricRickshaw
                                        },
                                        contentDescription = "Event",
                                        tint = RideRedLight,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "${b.category} Journey",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                                Text(
                                    text = b.bookingId,
                                    color = TextMutedGray,
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            
                            Text(
                                text = "${b.pickupLocation} ➔ ${b.destination}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )

                            Spacer(modifier = Modifier.height(4.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Scheduled: ${b.date} • ${b.time}",
                                    color = TextLightGray,
                                    fontSize = 11.sp
                                )
                                Text(
                                    text = b.suggestedFare,
                                    color = Color.Green,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 7. DRIVER REGISTRATION / APPLY SCREEN
// ==========================================
@Composable
fun DriverRegistrationScreen(viewModel: Ride29ViewModel) {
    val driver by viewModel.currentUser.collectAsState()

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var aadhar by remember { mutableStateOf("") }
    var vehicleNo by remember { mutableStateOf("") }

    var isDocUploaded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundPureBlack)
            .padding(20.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewModel.logout() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text("E-Toto Partner Suite", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Check if application is already pending
            if (driver?.status == "PENDING") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.0f)
                        .padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Filled.VerifiedUser, contentDescription = "Verification Pending", tint = StatusPending, modifier = Modifier.size(80.dp))
                    Spacer(modifier = Modifier.height(18.dp))
                    Text("Partner Application Under Review", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Thank you, ${driver?.name}. Your driver profile details and Aadhaar credentials for vehicle ${driver?.vehicleNo} have been registered securely.",
                        color = TextLightGray,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Card(colors = CardDefaults.cardColors(containerColor = SurfaceCardBlack), border = BorderStroke(1.dp, SurfaceBorderRed)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Registered Details Checked:", color = RideRedLight, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Aadhaar Number: ${driver?.aadharNo}", color = TextMutedGray, fontSize = 12.sp)
                            Text("License Plate: ${driver?.vehicleNo}", color = TextMutedGray, fontSize = 12.sp)
                            Text("Local Depot Sector: Asansol Core", color = TextMutedGray, fontSize = 12.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Text("*Verification takes up to 24 hours. Ride29 admins will review and authorize shortly.", color = StatusPending, fontSize = 11.sp, textAlign = TextAlign.Center)
                }
            } else if (driver?.status == "REJECTED") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.0f)
                        .padding(horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Filled.Cancel, contentDescription = "Rejected", tint = RideRedLight, modifier = Modifier.size(80.dp))
                    Spacer(modifier = Modifier.height(18.dp))
                    Text("Application Disapproved", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "We are sorry, your credentials could not be verified by our administrative desk at this time. Please contact Asansol Hub to dispute.",
                        color = TextMutedGray,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                // Application Form
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Text(
                            "Register as a Certified Ride29 Driver Pilot to accept weddings, hospital, and station reserved routes.",
                            color = TextLightGray,
                            fontSize = 12.sp
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Full Name") },
                            modifier = Modifier.fillMaxWidth().testTag("driver_name_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = RideRedPrimary,
                                unfocusedBorderColor = SurfaceBorderRed
                            )
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Active Phone Number") },
                            modifier = Modifier.fillMaxWidth().testTag("driver_phone_input"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = RideRedPrimary,
                                unfocusedBorderColor = SurfaceBorderRed
                            )
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = age,
                            onValueChange = { age = it },
                            label = { Text("Age (Must be over 18)") },
                            modifier = Modifier.fillMaxWidth().testTag("driver_age_input"),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = RideRedPrimary,
                                unfocusedBorderColor = SurfaceBorderRed
                            )
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text("Residential Address in Asansol Area") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = RideRedPrimary,
                                unfocusedBorderColor = SurfaceBorderRed
                            )
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = aadhar,
                            onValueChange = { aadhar = it },
                            label = { Text("Aadhaar Card Number") },
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = RideRedPrimary,
                                unfocusedBorderColor = SurfaceBorderRed
                            )
                        )
                    }

                    item {
                        OutlinedTextField(
                            value = vehicleNo,
                            onValueChange = { vehicleNo = it },
                            label = { Text("Vehicle Registration No. (e.g. WB-38-EV-XXXX)") },
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = RideRedPrimary,
                                unfocusedBorderColor = SurfaceBorderRed
                            )
                        )
                    }

                    // Simulated File upload interface
                    item {
                        Surface(
                            color = SurfaceDarkBlack,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, SurfaceBorderRed),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isDocUploaded = true }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.UploadFile, contentDescription = "Upload doc", tint = RideRedLight)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text("Upload Driver & Vehicle Photos", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        Text(if (isDocUploaded) "Documents Attached Successfully" else "Tap to upload photos of Aadhaar & Toto", color = if (isDocUploaded) Color.Green else TextMutedGray, fontSize = 10.sp)
                                    }
                                }
                                Icon(
                                    imageVector = if (isDocUploaded) Icons.Filled.CheckCircle else Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Done",
                                    tint = if (isDocUploaded) Color.Green else Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        if (driver?.status != "PENDING" && driver?.status != "REJECTED") {
            Button(
                onClick = {
                    if (name.isNotBlank() && phone.isNotBlank()) {
                        val parsedAge = age.toIntOrNull() ?: 25
                        viewModel.registerDriver(name, phone, parsedAge, address, aadhar, vehicleNo)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("driver_submit_button"),
                colors = ButtonDefaults.buttonColors(containerColor = RideRedPrimary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("SUBMIT PARTNER APPLICATION", fontWeight = FontWeight.Bold, color = Color.White)
            }
        } else {
            Button(
                onClick = { viewModel.logout() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SurfaceDarkBlack),
                border = BorderStroke(1.dp, SurfaceBorderRed),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("DISMISS AND EXIT", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ==========================================
// 8. DRIVER DASHBOARD SCREEN
// ==========================================
@Composable
fun DriverDashboardScreen(viewModel: Ride29ViewModel) {
    val driver by viewModel.currentUser.collectAsState()
    val bookings by viewModel.driverBookings.collectAsState()

    var activeViewType by remember { mutableStateOf("JOBS") } // "JOBS" or "HISTORY"

    val jobsList = bookings.filter { it.status == "PENDING" || (it.status == "CONFIRMED" && it.driverId == driver?.phone) }
    val historyList = bookings.filter { it.status == "COMPLETED" || it.status == "CANCELLED" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundPureBlack)
            .padding(16.dp)
    ) {
        // Core header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.ElectricRickshaw, contentDescription = "EV logo", tint = RideRedLight, modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Driver Terminal", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                    Text(driver?.name ?: "Pilot", color = TextLightGray, fontSize = 12.sp)
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Duty Alert",
                    color = Color.Green,
                    fontSize = 10.sp,
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.Green.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )

                Spacer(modifier = Modifier.width(10.dp))
                IconButton(onClick = { viewModel.logout() }) {
                    Icon(Icons.Filled.Logout, contentDescription = "Log out", tint = RideRedLight)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Driver statistics overview row
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DriverStatCard(modifier = Modifier.weight(1f), label = "Earning Est.", value = "₹4,250", icon = Icons.Filled.Payments)
            DriverStatCard(modifier = Modifier.weight(1f), label = "Accepted", value = "${jobsList.size} Active", icon = Icons.Filled.AssignmentTurnedIn)
            DriverStatCard(modifier = Modifier.weight(1f), label = "Trips Finished", value = "${historyList.size}", icon = Icons.Filled.TaskAlt)
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Content Segment Toggles
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (activeViewType == "JOBS") RideRedPrimary else SurfaceCardBlack)
                    .border(1.dp, if (activeViewType == "JOBS") RideRedLight else SurfaceBorderRed, RoundedCornerShape(8.dp))
                    .clickable { activeViewType = "JOBS" }
            ) {
                Text("RESERVATIONS MARKET", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (activeViewType == "HISTORY") RideRedPrimary else SurfaceCardBlack)
                    .border(1.dp, if (activeViewType == "HISTORY") RideRedLight else SurfaceBorderRed, RoundedCornerShape(8.dp))
                    .clickable { activeViewType = "HISTORY" }
            ) {
                Text("COMPLETED JOBS", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        val displayedList = if (activeViewType == "JOBS") jobsList else historyList

        if (displayedList.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.DriveFileRenameOutline, contentDescription = "None", tint = TextMutedGray, modifier = Modifier.size(56.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        if (activeViewType == "JOBS") "No reserved jobs available in Asansol. Keep terminal active." else "No historical trips recorded.",
                        color = TextMutedGray,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(displayedList) { job ->
                    Surface(
                        color = SurfaceDarkBlack,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (job.driverId == driver?.phone) StatusConfirmed.copy(alpha = 0.5f) else SurfaceBorderRed)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            // Category & Fare Row
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = when (job.category) {
                                            "Hospital" -> Icons.Filled.LocalHospital
                                            "Wedding" -> Icons.Filled.VolunteerActivism
                                            "Station" -> Icons.Filled.DirectionsTransit
                                            else -> Icons.Filled.ElectricRickshaw
                                        },
                                        contentDescription = "Cat",
                                        tint = RideRedLight,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("${job.category} Transport", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                Text(job.suggestedFare, color = Color.Green, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            HorizontalDivider(color = SurfaceBorderRed, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(8.dp))

                            // Route
                            Text("ROUTE:", color = TextMutedGray, fontSize = 9.sp)
                            Text("${job.pickupLocation} ➔ ${job.destination}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column {
                                    Text("RIDER:", color = TextMutedGray, fontSize = 9.sp)
                                    Text(job.customerName, color = TextLightGray, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("STRATEGY:", color = TextMutedGray, fontSize = 9.sp)
                                    Text(job.rideType, color = TextLightGray, fontSize = 11.sp)
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Scheduled: ${job.date} • ${job.time}", color = RideRedLight, fontSize = 11.sp, fontWeight = FontWeight.Medium)

                            if (!job.notes.blankOrNull()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(color = SurfaceCardBlack, shape = RoundedCornerShape(4.dp)) {
                                    Text(job.notes, color = TextMutedGray, fontSize = 10.sp, modifier = Modifier.padding(8.dp))
                                }
                            }

                            // Dynamic Actions depending on job status
                            Spacer(modifier = Modifier.height(14.dp))
                            if (job.status == "PENDING") {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { viewModel.acceptBooking(job.bookingId) },
                                        colors = ButtonDefaults.buttonColors(containerColor = RideRedPrimary),
                                        modifier = Modifier.weight(1f).testTag("accept_ride_button"),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("ACCEPT RESERVATION", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            } else if (job.status == "CONFIRMED" && job.driverId == driver?.phone) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { /* call customer simulation */ },
                                        colors = ButtonDefaults.buttonColors(containerColor = SurfaceDarkBlack),
                                        border = BorderStroke(1.dp, SurfaceBorderRed),
                                        modifier = Modifier.weight(0.8f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Filled.Phone, contentDescription = "Call Client", tint = StatusConfirmed, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Call Rider", color = Color.White, fontSize = 11.sp)
                                    }

                                    Button(
                                        onClick = { viewModel.completeBooking(job.bookingId) },
                                        colors = ButtonDefaults.buttonColors(containerColor = StatusConfirmed),
                                        modifier = Modifier.weight(1.2f),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text("COMPLETE TRIP", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    }
                                }
                            } else {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("STATUS", color = TextMutedGray, fontSize = 10.sp)
                                    Text(
                                        text = job.status,
                                        color = if (job.status == "COMPLETED") Color.Green else RideRedLight,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DriverStatCard(modifier: Modifier = Modifier, label: String, value: String, icon: ImageVector) {
    Surface(
        color = SurfaceDarkBlack,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, SurfaceBorderRed),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Icon(icon, contentDescription = label, tint = RideRedLight, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(label, color = TextMutedGray, fontSize = 9.sp)
        }
    }
}

// ==========================================
// 9. ADMIN PANEL SCREEN
// ==========================================
@Composable
fun AdminPanelScreen(viewModel: Ride29ViewModel) {
    val allUsers by viewModel.allUsers.collectAsState()
    val allBookings by viewModel.allBookings.collectAsState()

    var activeAdminTab by remember { mutableStateOf("PENDING_DRIVERS") } // "PENDING_DRIVERS", "BOOKINGS", "CUSTOMERS"

    val driversList = allUsers.filter { it.role == "DRIVER" }
    val pendingDrivers = driversList.filter { it.status == "PENDING" }
    val customersList = allUsers.filter { it.role == "CUSTOMER" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundPureBlack)
            .padding(16.dp)
    ) {
        // Stats Overview panel header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.AdminPanelSettings, contentDescription = "Admin", tint = RideRedLight, modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Ride29 HQ Desk", fontWeight = FontWeight.Black, color = Color.White, fontSize = 16.sp)
            }
            IconButton(onClick = { viewModel.logout() }) {
                Icon(Icons.Filled.Logout, contentDescription = "Quit Desk", tint = RideRedLight)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Large stats deck
        Surface(color = SurfaceDarkBlack, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, SurfaceBorderRed)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                AdminMetricBlock(label = "Total Trips", count = "${allBookings.size}", color = Color.White)
                AdminMetricBlock(label = "Applicants", count = "${pendingDrivers.size} New", color = StatusPending)
                AdminMetricBlock(label = "Total Riders", count = "${customersList.size}", color = Color.Green)
                AdminMetricBlock(label = "Active Pilots", count = "${driversList.filter { it.status == "APPROVED" }.size}", color = RideRedLight)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Panel Switchers
        TabRow(
            selectedTabIndex = when (activeAdminTab) {
                "PENDING_DRIVERS" -> 0
                "BOOKINGS" -> 1
                else -> 2
            },
            containerColor = SurfaceDarkBlack,
            contentColor = RideRedLight
        ) {
            Tab(selected = activeAdminTab == "PENDING_DRIVERS", onClick = { activeAdminTab = "PENDING_DRIVERS" }) {
                Text("Drivers", color = Color.White, modifier = Modifier.padding(12.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Tab(selected = activeAdminTab == "BOOKINGS", onClick = { activeAdminTab = "BOOKINGS" }) {
                Text("Bookings", color = Color.White, modifier = Modifier.padding(12.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Tab(selected = activeAdminTab == "CUSTOMERS", onClick = { activeAdminTab = "CUSTOMERS" }) {
                Text("Riders", color = Color.White, modifier = Modifier.padding(12.dp), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Switchable Content Box
        when (activeAdminTab) {
            "PENDING_DRIVERS" -> {
                if (driversList.isEmpty()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("No drivers registered.", color = TextMutedGray)
                    }
                } else {
                    LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(driversList) { driver ->
                            Surface(
                                color = SurfaceDarkBlack,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, SurfaceBorderRed)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(driver.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text(
                                            text = driver.status,
                                            color = when (driver.status) {
                                                "APPROVED" -> Color.Green
                                                "PENDING" -> StatusPending
                                                else -> RideRedLight
                                            },
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 10.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Phone: ${driver.phone} • Age: ${driver.age}", color = TextLightGray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                    Text("License: ${driver.vehicleNo}", color = TextMutedGray, fontSize = 11.sp)
                                    Text("Aadhaar: ${driver.aadharNo}", color = TextMutedGray, fontSize = 11.sp)
                                    Text("Address: ${driver.address}", color = TextMutedGray, fontSize = 11.sp)

                                    if (driver.status == "PENDING") {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Button(
                                                onClick = { viewModel.rejectDriver(driver.phone) },
                                                colors = ButtonDefaults.buttonColors(containerColor = SurfaceCardBlack),
                                                border = BorderStroke(1.dp, RideRedLight),
                                                shape = RoundedCornerShape(6.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("Disapprove", color = RideRedLight, fontSize = 11.sp)
                                            }
                                            Button(
                                                onClick = { viewModel.approveDriver(driver.phone) },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color.Green),
                                                shape = RoundedCornerShape(6.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("Approve Pilot", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "BOOKINGS" -> {
                if (allBookings.isEmpty()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("No reservations logged yet.", color = TextMutedGray)
                    }
                } else {
                    LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(allBookings) { booking ->
                            Surface(
                                color = SurfaceDarkBlack,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, SurfaceBorderRed)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(booking.bookingId, color = RideRedLight, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        Text(booking.status, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("${booking.pickupLocation} ➔ ${booking.destination}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text("Rider: ${booking.customerName} (${booking.customerPhone})", color = TextLightGray, fontSize = 11.sp)
                                    Text("Pilot: ${booking.driverName ?: "None"} (${booking.driverPhone ?: "Unassigned"})", color = TextMutedGray, fontSize = 11.sp)
                                    Text("Category: ${booking.category} • Date: ${booking.date} at ${booking.time}", color = TextMutedGray, fontSize = 11.sp)
                                    Spacer(modifier = Modifier.height(6.dp))

                                    if (booking.status == "PENDING" || booking.status == "CONFIRMED") {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            Button(
                                                onClick = { viewModel.cancelBooking(booking.bookingId) },
                                                colors = ButtonDefaults.buttonColors(containerColor = RideRedPrimary),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text("Revoke Trip", color = Color.White, fontSize = 10.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "CUSTOMERS" -> {
                if (customersList.isEmpty()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("No customers registered.", color = TextMutedGray)
                    }
                } else {
                    LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(customersList) { cust ->
                            Surface(
                                color = SurfaceDarkBlack,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, SurfaceBorderRed)
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp).fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(cust.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text(cust.phone, color = TextMutedGray, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color.Green.copy(alpha = 0.15f))
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text("VERIFIED", color = Color.Green, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminMetricBlock(label: String, count: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(count, color = color, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(2.dp))
        Text(label, color = TextMutedGray, fontSize = 8.sp)
    }
}

// Helpers
fun String?.blankOrNull(): Boolean = this == null || this.trim().isEmpty()

// Backwards compatibility or alternative implementation of mutableStateOf to avoid textfield value resets
@Composable
fun rememberTextFieldValue(initial: String = ""): MutableState<TextFieldValue> {
    return remember { mutableStateOf(TextFieldValue(initial)) }
}

data class TextFieldValue(val text: String)

@Composable
fun mutableStateFlow(initial: TextFieldValue): MutableState<TextFieldValue> {
    return remember { mutableStateOf(initial) }
}
