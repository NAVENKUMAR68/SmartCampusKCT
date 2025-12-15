@file:OptIn(ExperimentalMaterial3Api::class)

package com.smartcampuskct

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.smartcampuskct.data.EventsRepository
import com.smartcampuskct.model.Event

/* ------------------ HOME SCREEN (Glassmorphic) ------------------ */
@Composable
fun HomeScreen(
    onOpenMap: () -> Unit,
    onOpenEvents: () -> Unit,
    onOpenLogin: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFE5E6EC), Color(0xFF081042))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(16.dp),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White.copy(alpha = 0.15f)
            ),
            elevation = CardDefaults.cardElevation(0.dp),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                Color.White.copy(alpha = 0.4f)
            )
        ) {
            Column(
                Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text(
                    "Welcome to Smart Campus!",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Button(
                    onClick = onOpenMap,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White.copy(alpha = 0.25f),
                        contentColor = Color.White
                    )
                ) {
                    Text("Open Campus Map", fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = onOpenEvents,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White.copy(alpha = 0.25f),
                        contentColor = Color.White
                    )
                ) {
                    Text("View Events", fontWeight = FontWeight.SemiBold)
                }

                OutlinedButton(
                    onClick = onOpenLogin,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        Color.White.copy(alpha = 0.6f)
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                ) {
                    Text("Logout", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

/* ------------------ EVENTS LIST ------------------ */
@Composable
fun EventsListScreen(
    events: List<Event>,
    onBack: () -> Unit,
    onOpenOnMap: (Event) -> Unit
) {
    val context = LocalContext.current
    val auth = remember { FirebaseAuth.getInstance() }
    val db = remember { FirebaseFirestore.getInstance() }

    val registered = remember { mutableStateMapOf<String, Boolean>() }
    var showDialogFor by remember { mutableStateOf<Event?>(null) }

    // Preload registrations
    LaunchedEffect(auth.currentUser?.uid) {
        val uid = auth.currentUser?.uid ?: return@LaunchedEffect
        db.collection("event_registrations")
            .whereEqualTo("userId", uid)
            .get()
            .addOnSuccessListener { qs ->
                qs.forEach { doc ->
                    val eventId = doc.getString("eventId")
                    if (!eventId.isNullOrBlank()) registered[eventId] = true
                }
            }
    }

    // Registration dialog
    if (showDialogFor != null) {
        RegistrationDialog(
            event = showDialogFor!!,
            onDismiss = { showDialogFor = null },
            onSubmit = { name, roll, phone ->
                val userId = auth.currentUser?.uid ?: "guest"
                val ev = showDialogFor!!

                val payload = mapOf(
                    "userId" to userId,
                    "eventId" to ev.id,
                    "eventTitle" to ev.title,
                    "time" to ev.time,
                    "venue" to ev.venue,
                    "name" to name,
                    "roll" to roll,
                    "phone" to phone,
                    "timestamp" to System.currentTimeMillis()
                )

                db.collection("event_registrations")
                    .document("${userId}_${ev.id}")
                    .set(payload)
                    .addOnSuccessListener {
                        registered[ev.id] = true
                        Toast.makeText(
                            context,
                            "Registered for ${ev.title}",
                            Toast.LENGTH_SHORT
                        ).show()
                        showDialogFor = null
                    }
                    .addOnFailureListener {
                        Toast.makeText(
                            context,
                            "Failed: ${it.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Events") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painterResource(id = R.drawable.ic_arrow_back),
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFFF5F5F5)),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(16.dp)
        ) {
            items(events) { ev ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenOnMap(ev) },
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(6.dp)
                ) {
                    Column {
                        ev.imageRes?.let {
                            Image(
                                painter = painterResource(id = it),
                                contentDescription = ev.title,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(160.dp),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Column(Modifier.padding(12.dp)) {
                            Text(ev.title, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text(ev.time, style = MaterialTheme.typography.bodyMedium)
                            Text(ev.venue, style = MaterialTheme.typography.bodyMedium)

                            Spacer(Modifier.height(8.dp))

                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(onClick = { onOpenOnMap(ev) }) {
                                    Text("Open on Map")
                                }
                                Button(
                                    onClick = { showDialogFor = ev },
                                    enabled = registered[ev.id] != true
                                ) {
                                    Text(
                                        if (registered[ev.id] == true) "Registered"
                                        else "Register"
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

/* ------------------ Registration Dialog ------------------ */
@Composable
fun RegistrationDialog(
    event: Event,
    onDismiss: () -> Unit,
    onSubmit: (name: String, roll: String, phone: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var roll by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Register • ${event.title}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") })
                OutlinedTextField(value = roll, onValueChange = { roll = it }, label = { Text("Roll No") })
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") })
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (name.isNotBlank() && roll.isNotBlank() && phone.isNotBlank()) {
                    onSubmit(name, roll, phone)
                }
            }) { Text("Submit") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

/* ------------------ MAP SCREEN ------------------ */
@Composable
fun MapScreen(
    focusId: String?,
    onBack: () -> Unit,
    onOpenDirections: (LatLng) -> Unit
) {
    val events = remember { EventsRepository.events }
    val KCT_MAIN_GATE = LatLng(11.081265989375437, 76.99014286161969)

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(KCT_MAIN_GATE, 17f)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Campus Map") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painterResource(id = R.drawable.ic_arrow_back),
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(isMyLocationEnabled = false),
                uiSettings = MapUiSettings(zoomControlsEnabled = true, compassEnabled = true)
            ) {
                events.forEach { ev ->
                    MarkerInfoWindow(
                        state = MarkerState(position = ev.latLng),
                        title = ev.title,
                        snippet = "${ev.venue}\n${ev.time}",
                        onInfoWindowClick = { onOpenDirections(ev.latLng) }
                    ) { InfoContent(ev) }
                }
            }
        }
    }
}

@Composable
private fun InfoContent(ev: Event) {
    Card(Modifier.widthIn(max = 260.dp), elevation = CardDefaults.cardElevation(6.dp)) {
        Column(Modifier.padding(12.dp)) {
            Text(ev.title, fontWeight = FontWeight.Bold)
            Text(ev.venue, style = MaterialTheme.typography.bodySmall)
            Text(ev.time, style = MaterialTheme.typography.bodySmall)

            Spacer(Modifier.height(8.dp))

            ev.imageRes?.let {
                Image(
                    painter = painterResource(id = it),
                    contentDescription = ev.title,
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    contentScale = ContentScale.Crop
                )
            }

            Text(
                "Tap for directions",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF009688)
            )
        }
    }
}

/* ------------------ LOGIN SCREEN (Glassmorphic) ------------------ */
@Composable
fun LoginScreen(
    onBack: () -> Unit,
    onSuccess: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    val auth = FirebaseAuth.getInstance()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF071356), Color(0xFFBBC1CB))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .padding(16.dp),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White.copy(alpha = 0.15f)
            ),
            elevation = CardDefaults.cardElevation(0.dp),
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                Color.White.copy(alpha = 0.4f)
            )
        ) {
            Column(
                Modifier
                    .padding(24.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "SmartCampus Login",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Spacer(Modifier.height(20.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email", color = Color.White) },
                    leadingIcon = {
                        Icon(Icons.Default.Email, contentDescription = null, tint = Color.White)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.White.copy(alpha = 0.6f),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                        cursorColor = Color.White
                    )
                )

                Spacer(Modifier.height(16.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password", color = Color.White) },
                    leadingIcon = {
                        Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White)
                    },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.White.copy(alpha = 0.6f),
                        unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                        cursorColor = Color.White
                    )
                )

                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = {
                        auth.signInWithEmailAndPassword(email, password)
                            .addOnCompleteListener { task ->
                                if (task.isSuccessful) {
                                    error = null
                                    onSuccess()
                                } else {
                                    error = task.exception?.message ?: "Login failed"
                                }
                            }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White.copy(alpha = 0.25f),
                        contentColor = Color.White
                    )
                ) {
                    Text("Login", fontWeight = FontWeight.Bold)
                }

                error?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = Color.Red.copy(alpha = 0.8f))
                }

                Spacer(Modifier.height(12.dp))

                TextButton(onClick = onBack) {
                    Text("Back", color = Color.White.copy(alpha = 0.85f))
                }
            }
        }
    }
}

/* ------------------ HELPER ------------------ */
fun openGoogleMapsDirections(context: android.content.Context, latLng: LatLng) {
    val uri = Uri.parse("google.navigation:q=${latLng.latitude},${latLng.longitude}")
    val intent = Intent(Intent.ACTION_VIEW, uri).apply {
        setPackage("com.google.android.apps.maps")
    }
    context.startActivity(intent)
}
