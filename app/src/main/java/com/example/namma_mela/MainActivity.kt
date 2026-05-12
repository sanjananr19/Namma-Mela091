package com.example.namma_mela

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Patterns
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.example.namma_mela.data.*
import com.example.namma_mela.ui.BookingTicket
import com.example.namma_mela.ui.MelaViewModel
import com.example.namma_mela.ui.theme.NammaMelaTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.OutputStream

enum class Screen {
    Splash, Auth, Schedule, Details, Booking, Manager, Applause
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NammaMelaTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFF121212)
                ) {
                    NammaMelaApp()
                }
            }
        }
    }
}

@Composable
fun NammaMelaApp(viewModel: MelaViewModel = viewModel()) {
    var currentScreen by remember { mutableStateOf(Screen.Splash) }
    var isAdmin by remember { mutableStateOf(false) }

    when (currentScreen) {
        Screen.Splash -> NammaMelaSplash(onEnter = { currentScreen = Screen.Auth })
        Screen.Auth -> LoginRegisterScreen(
            viewModel = viewModel,
            onAuthSuccess = { email, password -> 
                val normalizedEmail = email.trim().lowercase()
                isAdmin = normalizedEmail == "admin@mela.com" && password == "admin123"
                currentScreen = Screen.Schedule 
            }
        )
        Screen.Schedule -> ScheduleScreen(
            viewModel = viewModel,
            isAdmin = isAdmin,
            onDramaSelected = { drama ->
                viewModel.selectDrama(drama)
                currentScreen = Screen.Details
            },
            onManageClick = { currentScreen = Screen.Manager }
        )
        Screen.Details -> DetailsScreen(
            viewModel = viewModel,
            onBack = { currentScreen = Screen.Schedule },
            onGoToBooking = { currentScreen = Screen.Booking }
        )
        Screen.Booking -> BookingScreen(
            viewModel = viewModel,
            onBack = { currentScreen = Screen.Details },
            onConfirmed = { currentScreen = Screen.Applause }
        )
        Screen.Manager -> ManagerScreen(
            viewModel = viewModel,
            onBack = { currentScreen = Screen.Schedule }
        )
        Screen.Applause -> ApplauseScreen(
            viewModel = viewModel,
            onFinish = { currentScreen = Screen.Schedule }
        )
    }
}

@Composable
fun NammaMelaSplash(onEnter: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "NAMMA MELA",
                style = MaterialTheme.typography.displayMedium,
                color = Color(0xFFFFD700),
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 8.sp
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Experience the Magic of Folk Theatre",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.LightGray
            )
            Spacer(modifier = Modifier.height(48.dp))
            Button(
                onClick = onEnter,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B0000)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.width(240.dp).height(60.dp)
            ) {
                Text("ENTER THE THEATRE", fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            }
        }
    }
}

@Composable
fun LoginRegisterScreen(viewModel: MelaViewModel, onAuthSuccess: (String, String) -> Unit) {
    var isLogin by remember { mutableStateOf(true) }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var showForgotPassword by remember { mutableStateOf(false) }
    
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(2.dp, Color(0xFF8B0000))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = if (isLogin) "LOGIN" else "REGISTER",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color(0xFFFFD700),
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email ID") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = Color(0xFFFFD700)) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFFFD700),
                        unfocusedBorderColor = Color.Gray,
                        focusedLabelColor = Color(0xFFFFD700),
                        unfocusedTextColor = Color.White,
                        focusedTextColor = Color.White
                    ),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFFFFD700)) },
                    trailingIcon = {
                        val image = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(imageVector = image, contentDescription = "Toggle password visibility", tint = Color.Gray)
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFFFD700),
                        unfocusedBorderColor = Color.Gray,
                        focusedLabelColor = Color(0xFFFFD700),
                        unfocusedTextColor = Color.White,
                        focusedTextColor = Color.White
                    ),
                    singleLine = true
                )

                if (isLogin) {
                    TextButton(
                        onClick = { showForgotPassword = true },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Forgot Password?", color = Color(0xFFFFD700), fontSize = 12.sp)
                    }
                } else {
                    Spacer(modifier = Modifier.height(16.dp))
                }

                Button(
                    onClick = {
                        val trimmedEmail = email.trim()
                        if (!Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
                            Toast.makeText(context, "Enter a valid email", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        if (password.length < 6) {
                            Toast.makeText(context, "Password must be at least 6 chars", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        scope.launch {
                            if (isLogin) {
                                val user = viewModel.loginUser(trimmedEmail, password)
                                if (user != null) {
                                    onAuthSuccess(trimmedEmail, password)
                                } else {
                                    Toast.makeText(context, "Invalid credentials", Toast.LENGTH_SHORT).show()
                                }
                            } else {
                                val success = viewModel.registerUser(User(trimmedEmail, password))
                                if (success) {
                                    Toast.makeText(context, "Success!", Toast.LENGTH_SHORT).show()
                                    onAuthSuccess(trimmedEmail, password)
                                } else {
                                    Toast.makeText(context, "Email already exists", Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B0000)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().height(56.dp)
                ) {
                    Text(if (isLogin) "LOGIN" else "REGISTER", fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(onClick = { isLogin = !isLogin }) {
                    Text(
                        text = if (isLogin) "New User? Create account" else "Have an account? Login",
                        color = Color.LightGray
                    )
                }
            }
        }
    }

    if (showForgotPassword) {
        ForgotPasswordDialog(viewModel, onDismiss = { showForgotPassword = false })
    }
}

@Composable
fun ForgotPasswordDialog(viewModel: MelaViewModel, onDismiss: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var step by remember { mutableIntStateOf(1) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reset Password", color = Color(0xFFFFD700)) },
        containerColor = Color(0xFF1E1E1E),
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (step == 1) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email ID") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                    )
                } else {
                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        label = { Text("New Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                scope.launch {
                    if (step == 1) {
                        if (email.isNotBlank()) step = 2 else Toast.makeText(context, "Enter email", Toast.LENGTH_SHORT).show()
                    } else {
                        if (viewModel.resetPassword(email, newPass = newPassword)) {
                            Toast.makeText(context, "Password Reset!", Toast.LENGTH_SHORT).show()
                            onDismiss()
                        } else {
                            Toast.makeText(context, "Error", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B0000))) {
                Text(if (step == 1) "Next" else "Reset")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    viewModel: MelaViewModel,
    isAdmin: Boolean,
    onDramaSelected: (Drama) -> Unit,
    onManageClick: () -> Unit
) {
    val dramas by viewModel.allDramas.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("NAMMA MELA", color = Color(0xFFFFD700), fontWeight = FontWeight.Black, letterSpacing = 2.sp) },
                actions = {
                    if (isAdmin) {
                        IconButton(onClick = onManageClick) {
                            Icon(Icons.Default.Settings, contentDescription = "Manage", tint = Color(0xFFFFD700))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF121212))
            )
        },
        containerColor = Color(0xFF121212)
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val tonightDrama = dramas.find { it.date.equals("TODAY", ignoreCase = true) }
            val otherDramas = dramas.filter { !it.date.equals("TODAY", ignoreCase = true) }

            if (tonightDrama != null) {
                item {
                    Text("TONIGHT'S FEATURE", color = Color(0xFFFFD700), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Spacer(Modifier.height(8.dp))
                    FeaturedDramaCard(tonightDrama, onClick = { onDramaSelected(tonightDrama) })
                }
            }

            if (otherDramas.isNotEmpty()) {
                item {
                    Text("UPCOMING SHOWS", color = Color.Gray, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(Modifier.height(8.dp))
                }
                items(otherDramas) { drama ->
                    ScheduleItem(drama, onClick = { onDramaSelected(drama) })
                }
            }
            
            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun FeaturedDramaCard(drama: Drama, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().height(220.dp).clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(2.dp, Color(0xFFFFD700))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            GlideImage(
                model = drama.posterUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier.fillMaxSize().background(
                    Brush.verticalGradient(colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f)))
                )
            )
            Column(
                modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
            ) {
                Surface(color = Color(0xFF8B0000), shape = RoundedCornerShape(4.dp)) {
                    Text("LIVE TONIGHT", color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Text(drama.title, color = Color.White, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Text("⏱ ${drama.duration}", color = Color.LightGray, fontSize = 14.sp)
            }
        }
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun ScheduleItem(drama: Drama, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
        border = BorderStroke(1.dp, Color(0xFF333333))
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(60.dp, 80.dp).clip(RoundedCornerShape(8.dp)).background(Color.DarkGray)) {
                GlideImage(model = drama.posterUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            }
            Column(modifier = Modifier.weight(1f).padding(start = 16.dp)) {
                Text(drama.date, color = Color(0xFF8B0000), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text(drama.title, color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(drama.duration, color = Color.Gray, fontSize = 12.sp)
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
        }
    }
}

@Composable
fun DetailsScreen(viewModel: MelaViewModel, onBack: () -> Unit, onGoToBooking: () -> Unit) {
    val drama by viewModel.currentDrama.collectAsState()
    if (drama == null) return

    Scaffold(containerColor = Color(0xFF121212)) { padding ->
        Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            DramaCoverPage(drama!!, onBack)
            Column(modifier = Modifier.padding(16.dp)) {
                CastSection(drama!!.cast)
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onGoToBooking,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B0000)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().height(60.dp)
                ) {
                    Text("PROCEED TO BOOKING", fontWeight = FontWeight.Bold, fontSize = 18.sp, letterSpacing = 1.sp)
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun DramaCoverPage(drama: Drama, onBack: () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth().height(450.dp)) {
        GlideImage(model = drama.posterUrl, contentDescription = "Cover", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(colors = listOf(Color.Transparent, Color(0xFF121212)), startY = 400f)))
        IconButton(onClick = onBack, modifier = Modifier.padding(top = 48.dp, start = 16.dp).background(Color.Black.copy(alpha = 0.5f), CircleShape)) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
        }
        Column(modifier = Modifier.align(Alignment.BottomStart).padding(20.dp)) {
            Text(drama.title, style = MaterialTheme.typography.displaySmall, color = Color(0xFFFFD700), fontWeight = FontWeight.Black)
            Text(drama.description, color = Color.LightGray, style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun CastSection(cast: List<CastMember>) {
    Text("THE STARS", color = Color(0xFFFFD700), fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
    Spacer(modifier = Modifier.height(12.dp))
    LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        items(cast) { member ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.size(80.dp).clip(CircleShape).border(2.dp, Color(0xFF8B0000), CircleShape)) {
                    GlideImage(model = member.imageUrl, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                }
                Text(member.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                Text(member.role, color = Color.Gray, fontSize = 10.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(viewModel: MelaViewModel, onBack: () -> Unit, onConfirmed: () -> Unit) {
    val drama by viewModel.currentDrama.collectAsState()
    val seats by viewModel.seats.collectAsState()
    val selected_seatIds by viewModel.selectedSeatIds.collectAsState()
    val ticket by viewModel.lastTicket.collectAsState()
    
    val context = LocalContext.current

    if (drama == null) return

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("SELECT SEATS", color = Color(0xFFFFD700), fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF121212), titleContentColor = Color(0xFFFFD700), navigationIconContentColor = Color.White)
            )
        },
        bottomBar = {
            Button(
                onClick = { 
                    if (selected_seatIds.isNotEmpty()) {
                        viewModel.confirmBooking { 
                            // Success callback - ticket will be shown via state
                        }
                    } else {
                        Toast.makeText(context, "Please select at least one seat", Toast.LENGTH_SHORT).show()
                    }
                },
                modifier = Modifier.padding(16.dp).fillMaxWidth().height(60.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B0000)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("CONFIRM BOOKING (${selected_seatIds.size})", fontWeight = FontWeight.Black, fontSize = 16.sp)
            }
        },
        containerColor = Color(0xFF121212)
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            item {
                Text(drama!!.title, color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp))
                SeatMapGrid(seats, selected_seatIds) { seat ->
                    viewModel.toggleSeatSelection(seat)
                }
                Spacer(Modifier.height(24.dp))
            }
            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }

    if (ticket != null) {
        TicketDialog(ticket!!) {
            viewModel.clearTicket()
            onConfirmed()
        }
    }
}

@Composable
fun TicketDialog(ticket: BookingTicket, onDismiss: () -> Unit) {
    val context = LocalContext.current
    
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1E1E1E),
        title = { 
            Text("TICKET GENERATED", color = Color(0xFFFFD700), fontWeight = FontWeight.Black, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Default.ConfirmationNumber, contentDescription = null, tint = Color(0xFFFFD700), modifier = Modifier.size(64.dp))
                
                Text(ticket.dramaTitle, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Seats:", color = Color.Gray)
                    Text(ticket.seats.joinToString(", "), color = Color.White, fontWeight = FontWeight.Bold)
                }
                
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total Amount:", color = Color.Gray)
                    Text("₹${ticket.totalAmount}", color = Color(0xFFFFD700), fontWeight = FontWeight.Black)
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Booking ID:", color = Color.Gray)
                    Text(ticket.bookingId, color = Color.LightGray)
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF8B0000).copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                        .border(1.dp, Color(0xFF8B0000), RoundedCornerShape(4.dp))
                        .padding(8.dp)
                ) {
                    Text(
                        "PLEASE PAY AT THE COUNTER TO COLLECT YOUR PHYSICAL TICKETS.",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
                
                OutlinedButton(
                    onClick = { 
                        saveTicketToGallery(context, ticket)
                        Toast.makeText(context, "Ticket saved to Gallery!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFFD700)),
                    border = BorderStroke(1.dp, Color(0xFFFFD700))
                ) {
                    Icon(Icons.Default.Download, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("DOWNLOAD TICKET IMAGE")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700), contentColor = Color.Black),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("DONE", fontWeight = FontWeight.Black)
            }
        }
    )
}

fun saveTicketToGallery(context: Context, ticket: BookingTicket) {
    val bitmap = Bitmap.createBitmap(800, 1000, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint()
    
    // Background
    paint.color = android.graphics.Color.parseColor("#1E1E1E")
    canvas.drawRect(0f, 0f, 800f, 1000f, paint)
    
    // Header
    paint.color = android.graphics.Color.parseColor("#FFD700")
    paint.textSize = 60f
    paint.isFakeBoldText = true
    canvas.drawText("NAMMA MELA TICKET", 100f, 150f, paint)
    
    // Drama Title
    paint.color = android.graphics.Color.WHITE
    paint.textSize = 45f
    canvas.drawText("Drama: ${ticket.dramaTitle}", 100f, 300f, paint)
    
    // Seats
    paint.textSize = 35f
    canvas.drawText("Seats: ${ticket.seats.joinToString(", ")}", 100f, 400f, paint)
    
    // Amount
    paint.color = android.graphics.Color.parseColor("#FFD700")
    canvas.drawText("Total Amount: ₹${ticket.totalAmount}", 100f, 500f, paint)
    
    // ID
    paint.color = android.graphics.Color.LTGRAY
    canvas.drawText("Booking ID: ${ticket.bookingId}", 100f, 600f, paint)
    
    // Footnote
    paint.textSize = 25f
    paint.color = android.graphics.Color.WHITE
    canvas.drawText("SHOW THIS AT COUNTER FOR PHYSICAL TICKET", 100f, 800f, paint)

    val filename = "Ticket_${ticket.bookingId}.jpg"
    var fos: OutputStream? = null
    
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        context.contentResolver?.also { resolver ->
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, filename)
                put(MediaStore.MediaColumns.MIME_TYPE, "image/jpg")
                put(MediaStore.MediaColumns.RELATIVE_PATH, "DCIM/NammaMela")
            }
            val imageUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            fos = imageUri?.let { resolver.openOutputStream(it) }
        }
    } else {
        // Fallback for older versions if needed
    }

    fos?.use {
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, it)
    }
}

@Composable
fun SeatMapGrid(seats: List<Seat>, selected_seatIds: Set<String>, onSeatClick: (Seat) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, Color(0xFF333333))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(modifier = Modifier.fillMaxWidth(0.7f).height(6.dp).align(Alignment.CenterHorizontally).background(Brush.horizontalGradient(listOf(Color(0xFF8B0000), Color(0xFFFFD700), Color(0xFF8B0000))), RoundedCornerShape(3.dp)))
            Text("STAGE", modifier = Modifier.align(Alignment.CenterHorizontally), fontSize = 10.sp, color = Color.Gray, letterSpacing = 2.sp)
            Spacer(modifier = Modifier.height(24.dp))
            
            val rows = seats.groupBy { it.row }.entries.sortedBy { it.key }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rows.forEach { (rowNum, rowSeats) ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("${'A' + rowNum - 1}", modifier = Modifier.width(20.dp), color = Color(0xFFFFD700), fontWeight = FontWeight.Bold)
                        rowSeats.sortedBy { it.column }.forEach { seat ->
                            val isReserved = seat.isReserved
                            val isSelected = selected_seatIds.contains(seat.id)
                            
                            val bgColor = when {
                                isReserved -> Color(0xFF444444)
                                isSelected -> Color(0xFFFFD700)
                                else -> Color(0xFF8B0000)
                            }
                            
                            val textColor = if (isSelected) Color.Black else if (isReserved) Color.Gray else Color.White

                            Box(
                                modifier = Modifier.weight(1f).aspectRatio(1f).clip(RoundedCornerShape(4.dp))
                                    .background(bgColor)
                                    .border(1.dp, if (isReserved) Color.Transparent else Color(0xFFFFD700).copy(0.3f), RoundedCornerShape(4.dp))
                                    .clickable { onSeatClick(seat) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(seat.column.toString(), color = textColor, fontSize = 10.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    }
                }
            }
            Row(modifier = Modifier.padding(top = 20.dp).fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                LegendItem("Available", Color(0xFF8B0000))
                Spacer(Modifier.width(16.dp))
                LegendItem("Selected", Color(0xFFFFD700))
                Spacer(Modifier.width(16.dp))
                LegendItem("Booked", Color(0xFF444444))
            }
        }
    }
}

@Composable
fun LegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(12.dp).background(color, RoundedCornerShape(2.dp)))
        Spacer(modifier = Modifier.width(4.dp))
        Text(label, color = Color.Gray, fontSize = 10.sp)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManagerScreen(viewModel: MelaViewModel, onBack: () -> Unit) {
    val dramas by viewModel.allDramas.collectAsState()
    val users by viewModel.allUsers.collectAsState()
    val seats by viewModel.seats.collectAsState()
    val currentDrama by viewModel.currentDrama.collectAsState()
    
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }
    var dramaToEdit by remember { mutableStateOf<Drama?>(null) }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.background(Color(0xFF121212))) {
                TopAppBar(
                    title = { Text("MANAGER MODE", color = Color(0xFFFFD700), fontWeight = FontWeight.Bold) },
                    navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White) } },
                    actions = { if (selectedTab == 0) IconButton(onClick = { dramaToEdit = null; showAddDialog = true }) { Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White) } },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF121212))
                )
                TabRow(selectedTabIndex = selectedTab, containerColor = Color(0xFF1E1E1E), contentColor = Color(0xFFFFD700)) {
                    listOf("PLAYS", "USERS", "SEATS").forEachIndexed { i, t -> Tab(selected = selectedTab == i, onClick = { selectedTab = i }, text = { Text(t, fontWeight = FontWeight.Bold) }) }
                }
            }
        },
        containerColor = Color(0xFF121212)
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (selectedTab) {
                0 -> LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(dramas) { drama ->
                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)), border = BorderStroke(1.dp, Color(0xFF333333))) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(drama.title, color = Color.White, fontWeight = FontWeight.Bold)
                                    Text(drama.date, color = Color(0xFFFFD700), fontSize = 12.sp)
                                }
                                IconButton(onClick = { dramaToEdit = drama; showAddDialog = true }) { Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.Gray) }
                                IconButton(onClick = { viewModel.deleteDrama(drama) }) { Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red) }
                            }
                        }
                    }
                }
                1 -> LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(users) { user ->
                        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)), border = BorderStroke(1.dp, Color(0xFF333333))) {
                            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                                Text(user.email, color = Color.White, fontWeight = FontWeight.Bold)
                                Text("Pass: ${user.password}", color = Color.Gray, fontSize = 12.sp)
                            }
                        }
                    }
                }
                2 -> Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    Text("Select Play to Manage Seats:", color = Color.Gray, fontSize = 12.sp)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        items(dramas) { drama ->
                            val isSelected = currentDrama?.title == drama.title
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.selectDrama(drama) },
                                label = { Text(drama.title) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF8B0000),
                                    selectedLabelColor = Color.White,
                                    labelColor = Color.Gray
                                )
                            )
                        }
                    }
                    
                    if (currentDrama != null) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text("Managing: ${currentDrama?.title}", color = Color(0xFFFFD700), fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Button(onClick = { viewModel.clearAllSeats() }, colors = ButtonDefaults.buttonColors(containerColor = Color.Red)) { Text("RESET ALL", fontSize = 10.sp) }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        SeatMapGrid(seats, emptySet()) { viewModel.toggleSeatReservation(it) }
                    } else {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Please select a play above", color = Color.Gray)
                        }
                    }
                }
            }
        }
    }
    if (showAddDialog) AddEditDramaDialog(dramaToEdit, onDismiss = { showAddDialog = false }, onConfirm = { viewModel.addOrUpdateDrama(it); showAddDialog = false })
}

@Composable
fun AddEditDramaDialog(initialDrama: Drama?, onDismiss: () -> Unit, onConfirm: (Drama) -> Unit) {
    var title by remember { mutableStateOf(initialDrama?.title ?: "") }
    var date by remember { mutableStateOf(initialDrama?.date ?: "") }
    var duration by remember { mutableStateOf(initialDrama?.duration ?: "") }
    var posterUrl by remember { mutableStateOf(initialDrama?.posterUrl ?: "") }
    var description by remember { mutableStateOf(initialDrama?.description ?: "") }
    var castMembers by remember { mutableStateOf(initialDrama?.cast ?: emptyList()) }

    val posterPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { posterUrl = it.toString() }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.9f),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, Color(0xFFFFD700).copy(alpha = 0.5f))
        ) {
            Column(modifier = Modifier.padding(20.dp).fillMaxSize().imePadding()) {
                Text(
                    text = if (initialDrama == null) "Add New Play" else "Edit Play",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color(0xFFFFD700),
                    fontWeight = FontWeight.Bold
                )
                
                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White))
                    OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date (e.g. TODAY)") }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White))
                    OutlinedTextField(value = duration, onValueChange = { duration = it }, label = { Text("Duration") }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White))
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(value = posterUrl, onValueChange = { posterUrl = it }, label = { Text("Poster URL/URI") }, modifier = Modifier.weight(1f), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White))
                        Spacer(Modifier.width(8.dp))
                        IconButton(onClick = { posterPicker.launch("image/*") }) {
                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = "Pick Poster", tint = Color(0xFFFFD700))
                        }
                    }

                    OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White))
                    
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color.Gray)
                    Text("CAST MEMBERS", color = Color(0xFFFFD700), fontWeight = FontWeight.Bold)
                    
                    castMembers.forEachIndexed { index, member ->
                        CastMemberEditItem(
                            member = member,
                            onUpdate = { updated ->
                                val newList = castMembers.toMutableList()
                                newList[index] = updated
                                castMembers = newList
                            },
                            onRemove = {
                                castMembers = castMembers.filterIndexed { i, _ -> i != index }
                            }
                        )
                    }
                    
                    Button(
                        onClick = { castMembers = castMembers + CastMember("", "", "") },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Add Cast Member")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("CANCEL", color = Color.Gray)
                    }
                    Spacer(Modifier.width(12.dp))
                    Button(
                        onClick = { onConfirm(Drama(title, posterUrl, duration, description, date, castMembers)) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B0000)),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.height(50.dp).width(120.dp)
                    ) {
                        Text("Save", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun CastMemberEditItem(member: CastMember, onUpdate: (CastMember) -> Unit, onRemove: () -> Unit) {
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let { onUpdate(member.copy(imageUrl = it.toString())) }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF252525)),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        border = BorderStroke(1.dp, Color.DarkGray)
    ) {
        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Actor Info", color = Color(0xFFFFD700), fontSize = 12.sp, modifier = Modifier.weight(1f))
                IconButton(onClick = onRemove, modifier = Modifier.size(24.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Remove", tint = Color.Red)
                }
            }
            OutlinedTextField(value = member.name, onValueChange = { onUpdate(member.copy(name = it)) }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White))
            OutlinedTextField(value = member.role, onValueChange = { onUpdate(member.copy(role = it)) }, label = { Text("Role") }, modifier = Modifier.fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(value = member.imageUrl, onValueChange = { onUpdate(member.copy(imageUrl = it)) }, label = { Text("Photo URL/URI") }, modifier = Modifier.weight(1f), colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White))
                Spacer(Modifier.width(8.dp))
                IconButton(onClick = { photoPicker.launch("image/*") }) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = "Pick Photo", tint = Color(0xFFFFD700))
                }
            }
        }
    }
}

@Composable
fun FanWall(comments: List<FanComment>, onAddComment: (String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var text by remember { mutableStateOf("") }
    Column {
        Text("APPLAUSE", color = Color(0xFFFFD700), fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
        Card(modifier = Modifier.padding(vertical = 8.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF252525))) {
            Column(modifier = Modifier.padding(12.dp)) {
                TextField(value = name, onValueChange = { name = it }, placeholder = { Text("Your Name") }, modifier = Modifier.fillMaxWidth(), colors = TextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent))
                TextField(value = text, onValueChange = { text = it }, placeholder = { Text("Your Message") }, modifier = Modifier.fillMaxWidth(), colors = TextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent))
                Button(onClick = { if (name.isNotBlank() && text.isNotBlank()) { onAddComment(name, text); name = ""; text = "" } }, modifier = Modifier.align(Alignment.End), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700), contentColor = Color.Black)) { Text("POST") }
            }
        }
        comments.forEach { comment ->
            Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E))) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(comment.author, fontWeight = FontWeight.Bold, color = Color(0xFFFFD700), fontSize = 14.sp)
                    Text(comment.text, color = Color.White, fontSize = 13.sp)
                }
            }
        }
    }
}

@Composable
fun ApplauseScreen(viewModel: MelaViewModel, onFinish: () -> Unit) {
    val comments by viewModel.comments.collectAsState()
    val drama by viewModel.currentDrama.collectAsState()
    
    var showConfetti by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        showConfetti = true
        delay(3000)
        showConfetti = false
    }

    Scaffold(
        containerColor = Color(0xFF121212),
        bottomBar = {
            Button(
                onClick = onFinish,
                modifier = Modifier.fillMaxWidth().padding(16.dp).height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B0000)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("BACK TO HOME", fontWeight = FontWeight.Bold)
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    Icons.Default.Celebration,
                    contentDescription = null,
                    tint = Color(0xFFFFD700),
                    modifier = Modifier.size(80.dp)
                )
                
                Text(
                    "CONGRATULATIONS!",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color(0xFFFFD700),
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )
                
                Text(
                    "Your seats for \"${drama?.title}\" are confirmed.",
                    color = Color.LightGray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp)
                )

                Spacer(modifier = Modifier.height(32.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1E1E1E), RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFFFFD700).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(20.dp)
                ) {
                    Column {
                        Text(
                            "LEAVE A MESSAGE FOR THE ARTISTS",
                            color = Color(0xFFFFD700),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        FanWall(comments = comments, onAddComment = { a, t -> viewModel.addComment(a, t) })
                    }
                }
                
                Spacer(modifier = Modifier.height(32.dp))
                
                Text(
                    "Thank you for supporting folk theatre!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray,
                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                )
            }

            if (showConfetti) {
                ConfettiEffect()
            }
        }
    }
}

@Composable
fun ConfettiEffect() {
    val infiniteTransition = rememberInfiniteTransition(label = "confetti")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "angle"
    )

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            "✨ 🎉 🎭 🎊 ✨", 
            fontSize = 40.sp,
            modifier = Modifier.graphicsLayer { rotationZ = angle }
        )
    }
}
