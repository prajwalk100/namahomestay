package com.example.namahomestay

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val auth = FirebaseAuth.getInstance()
            val repository = HomeStayRepository()

            var user by remember { mutableStateOf(auth.currentUser) }
            var role by remember { mutableStateOf<String?>(null) }

            LaunchedEffect(user) {
                val uid = user?.uid
                if (uid != null) {
                    FirebaseFirestore.getInstance()
                        .collection("users")
                        .document(uid)
                        .get()
                        .addOnSuccessListener {
                            role = it.getString("role") ?: "missing"
                        }
                        .addOnFailureListener {
                            role = "missing"
                        }
                }
            }

            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    if (user == null) {
                        AuthScreen {
                            user = auth.currentUser
                        }
                    } else {
                        when (role) {
                            "host" -> HomeScreen(
                                auth = auth,
                                repository = repository,
                                onLogout = {
                                    auth.signOut()
                                    user = null
                                    role = null
                                }
                            )

                            "traveller" -> TravellerHomeScreen(
                                auth = auth,
                                repository = repository,
                                onLogout = {
                                    auth.signOut()
                                    user = null
                                    role = null
                                }
                            )

                            else -> RoleSelectionScreen(
                                auth = auth,
                                onRoleSelected = { selectedRole ->
                                    role = selectedRole
                                },
                                onLogout = {
                                    auth.signOut()
                                    user = null
                                    role = null
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RoleSelectionScreen(
    auth: FirebaseAuth,
    onRoleSelected: (String) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current

    fun saveRole(role: String) {
        val uid = auth.currentUser?.uid

        if (uid == null) {
            Toast.makeText(context, "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        // Move screen immediately
        onRoleSelected(role)

        FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .set(mapOf("role" to role))
            .addOnSuccessListener {
                Toast.makeText(context, "Role saved: $role", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(context, it.message, Toast.LENGTH_LONG).show()
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("Role not found. Please select your role.")

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { saveRole("host") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Continue as Host")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { saveRole("traveller") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Continue as Traveller")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
        ) {
            Text("Logout")
        }
    }
}

@Composable
fun HostHomeScreen(
    auth: FirebaseAuth,
    repository: HomeStayRepository,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableStateOf("home") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF6F6F6))
            .padding(16.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { selectedTab = "home" }) { Text("Home") }
            Button(onClick = { selectedTab = "profile" }) { Text("Profile") }
            Button(onClick = { selectedTab = "menu" }) { Text("Menu") }
            Button(onClick = { selectedTab = "guide" }) { Text("Guide") }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { selectedTab = "inquiry" },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Inquiry")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
        ) {
            Text("Logout")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .fillMaxSize()
        ) {
            when (selectedTab) {
                "home" -> WelcomeHomeContent()
                "profile" -> HomeProfileScreen(auth, repository)
                "menu" -> DailyMenuScreen(repository)
                "inquiry" -> InquiryBoxScreen(auth, repository)
            }
        }
    }
}

@Composable
fun TravellerHomeScreen(
    auth: FirebaseAuth,
    repository: HomeStayRepository,
    onLogout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF6F6F6))
            .padding(16.dp)
    ) {
        Text(
            text = "Traveller Dashboard",
            style = MaterialTheme.typography.titleLarge,
            color = Color(0xFF2D6A4F)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
        ) {
            Text("Logout")
        }

        Spacer(modifier = Modifier.height(16.dp))

        TravellerBrowseScreen(repository)
    }
}



@Composable
fun HomeProfileScreen(
    auth: FirebaseAuth,
    repository: HomeStayRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var propertyName by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("") }
    var dailyRate by remember { mutableStateOf("") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }

    var cleanliness by remember { mutableStateOf(false) }
    var drinkingWater by remember { mutableStateOf(false) }
    var cleanToilet by remember { mutableStateOf(false) }
    var lighting by remember { mutableStateOf(false) }
    var ventilation by remember { mutableStateOf(false) }
    var foodSafety by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        imageUri = uri
    }

    Column {
        Text("Create Home Profile", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = propertyName,
            onValueChange = { propertyName = it },
            label = { Text("Property Name") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = village,
            onValueChange = { village = it },
            label = { Text("Village") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = district,
            onValueChange = { district = it },
            label = { Text("District") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = dailyRate,
            onValueChange = { dailyRate = it },
            label = { Text("Daily Rate") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text("Verification Checklist")

        CheckBoxRow("Cleanliness", cleanliness) { cleanliness = it }
        CheckBoxRow("Drinking Water", drinkingWater) { drinkingWater = it }
        CheckBoxRow("Clean Toilet", cleanToilet) { cleanToilet = it }
        CheckBoxRow("Proper Lighting", lighting) { lighting = it }
        CheckBoxRow("Good Ventilation", ventilation) { ventilation = it }
        CheckBoxRow("Food Safety", foodSafety) { foodSafety = it }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = { launcher.launch("image/*") },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Select Image")
        }

        if (imageUri != null) {
            Text("Image Selected")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                scope.launch {
                    try {
                        val uid = auth.currentUser?.uid ?: return@launch

                        val checklist = VerificationChecklist(
                            cleanliness = cleanliness,
                            drinkingWater = drinkingWater,
                            cleanToilet = cleanToilet,
                            lighting = lighting,
                            ventilation = ventilation,
                            foodSafety = foodSafety
                        )

                        val homeStay = HomeStay(
                            hostUid = uid,
                            propertyName = propertyName,
                            village = village,
                            district = district,
                            dailyRate = dailyRate,
                            verificationChecklist = checklist
                        )

                        val id = repository.saveHomeStay(homeStay)

                        Toast.makeText(
                            context,
                            "HomeStay saved: $id",
                            Toast.LENGTH_LONG
                        ).show()

                    } catch (e: Exception) {
                        Toast.makeText(context, e.message, Toast.LENGTH_LONG).show()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D6A4F))
        ) {
            Text("Save Home Profile")
        }
    }
}

@Composable
fun CheckBoxRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange
        )

        Text(
            text = title,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}

@Composable
fun DailyMenuScreen(repository: HomeStayRepository) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var homeStayId by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var menuType by remember { mutableStateOf("Both") }

    Column {
        Text("Daily Menu Update", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = homeStayId,
            onValueChange = { homeStayId = it },
            label = { Text("Enter HomeStay ID") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Today’s Menu") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text("Menu Type")

        Row {
            RadioButton(
                selected = menuType == "Vegetarian",
                onClick = { menuType = "Vegetarian" }
            )
            Text("Veg", modifier = Modifier.padding(top = 12.dp))

            RadioButton(
                selected = menuType == "Non-Vegetarian",
                onClick = { menuType = "Non-Vegetarian" }
            )
            Text("Non-Veg", modifier = Modifier.padding(top = 12.dp))

            RadioButton(
                selected = menuType == "Both",
                onClick = { menuType = "Both" }
            )
            Text("Both", modifier = Modifier.padding(top = 12.dp))
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                scope.launch {
                    try {
                        val menu = DailyMenu(
                            homeStayId = homeStayId,
                            description = description,
                            menuType = menuType
                        )

                        repository.saveDailyMenu(menu)

                        Toast.makeText(
                            context,
                            "Daily menu updated",
                            Toast.LENGTH_SHORT
                        ).show()

                    } catch (e: Exception) {
                        Toast.makeText(context, e.message, Toast.LENGTH_LONG).show()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF4A261))
        ) {
            Text("Post Menu")
        }
    }
}

@Composable
fun TravellerBrowseScreen(repository: HomeStayRepository) {
    var homestays by remember { mutableStateOf<List<HomeStay>>(emptyList()) }

    LaunchedEffect(Unit) {
        repository.listenHomeStays {
            homestays = it
        }
    }

    Column {
        Text("Traveller Browse", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn {
            items(homestays) { homeStay ->
                HomeStayCard(homeStay, repository)
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
fun HomeStayCard(
    homeStay: HomeStay,
    repository: HomeStayRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var spots by remember { mutableStateOf<List<LocalSpot>>(emptyList()) }
    var latestMenu by remember { mutableStateOf<DailyMenu?>(null) }

    var showInquiryForm by remember { mutableStateOf(false) }
    var travellerName by remember { mutableStateOf("") }
    var travellerPhone by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    LaunchedEffect(homeStay.id) {
        repository.listenSpotsForHomeStay(homeStay.id) {
            spots = it
        }

        repository.listenLatestMenu(homeStay.id) {
            latestMenu = it
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Text(
                text = homeStay.propertyName,
                style = MaterialTheme.typography.titleLarge,
                color = Color(0xFF2D6A4F)
            )

            Text("Village: ${homeStay.village}")
            Text("District: ${homeStay.district}")
            Text("Rate: ₹${homeStay.dailyRate} / day")

            Spacer(modifier = Modifier.height(8.dp))

            Text("Today's Menu", style = MaterialTheme.typography.titleMedium)

            if (latestMenu != null) {
                Text(latestMenu!!.description)
            } else {
                Text("No menu updated")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text("Nearby Places", style = MaterialTheme.typography.titleMedium)

            if (spots.isEmpty()) {
                Text("No spots added")
            } else {
                spots.take(3).forEach { spot ->
                    Text("• ${spot.name} (${spot.distance})")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    showInquiryForm = !showInquiryForm
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D6A4F))
            ) {
                Text(if (showInquiryForm) "Hide Inquiry Form" else "Send Inquiry")
            }

            if (showInquiryForm) {
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = travellerName,
                    onValueChange = { travellerName = it },
                    label = { Text("Your Name") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = travellerPhone,
                    onValueChange = { travellerPhone = it },
                    label = { Text("Phone Number") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Message") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {
                        if (travellerName.isBlank() || travellerPhone.isBlank() || message.isBlank()) {
                            Toast.makeText(
                                context,
                                "Please fill all fields",
                                Toast.LENGTH_SHORT
                            ).show()
                            return@Button
                        }

                        scope.launch {
                            try {
                                val inquiry = Inquiry(
                                    homeStayId = homeStay.id,
                                    hostUid = homeStay.hostUid,
                                    travellerName = travellerName,
                                    travellerPhone = travellerPhone,
                                    message = message,
                                    status = "New"
                                )

                                repository.sendInquiry(inquiry)

                                Toast.makeText(
                                    context,
                                    "Inquiry sent successfully",
                                    Toast.LENGTH_SHORT
                                ).show()

                                travellerName = ""
                                travellerPhone = ""
                                message = ""
                                showInquiryForm = false

                            } catch (e: Exception) {
                                Toast.makeText(
                                    context,
                                    e.message,
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Submit Inquiry")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    showInquiryForm = true
                    message = "I want to request booking for ${homeStay.propertyName}."
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Request Booking")
            }
        }
    }
}

@Composable
fun InquiryBoxScreen(
    auth: FirebaseAuth,
    repository: HomeStayRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val hostUid = auth.currentUser?.uid ?: ""

    var inquiries by remember { mutableStateOf<List<Inquiry>>(emptyList()) }

    LaunchedEffect(hostUid) {
        repository.listenHostInquiries(hostUid) {
            inquiries = it
        }
    }

    Column {
        Text(
            text = "Inquiry Box",
            style = MaterialTheme.typography.titleLarge,
            color = Color(0xFF2D6A4F)
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (inquiries.isEmpty()) {
            Text("No inquiries yet")
        } else {
            inquiries.forEach { inquiry ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Name: ${inquiry.travellerName}")
                        Text("Phone: ${inquiry.travellerPhone}")
                        Text("Message: ${inquiry.message}")
                        Text("Status: ${inquiry.status}")

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    val intent = Intent(
                                        Intent.ACTION_DIAL,
                                        Uri.parse("tel:${inquiry.travellerPhone}")
                                    )
                                    context.startActivity(intent)
                                }
                            ) {
                                Text("Call")
                            }

                            Button(
                                onClick = {
                                    scope.launch {
                                        repository.updateInquiryStatus(
                                            inquiry.id,
                                            "Replied"
                                        )
                                    }
                                }
                            ) {
                                Text("Replied")
                            }

                            Button(
                                onClick = {
                                    scope.launch {
                                        repository.updateInquiryStatus(
                                            inquiry.id,
                                            "Booked"
                                        )
                                    }
                                }
                            ) {
                                Text("Booked")
                            }
                        }
                    }
                }
            }
        }
    }
}
@Composable
fun LocalGuideScreen(
    auth: FirebaseAuth,
    repository: HomeStayRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var homeStayId by remember { mutableStateOf("") }
    var spotName by remember { mutableStateOf("") }
    var distance by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    Column {
        Text(
            text = "Local Guide",
            style = MaterialTheme.typography.titleLarge,
            color = Color(0xFF2D6A4F)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = homeStayId,
            onValueChange = { homeStayId = it },
            label = { Text("HomeStay ID") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = spotName,
            onValueChange = { spotName = it },
            label = { Text("Nearby Place Name") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = distance,
            onValueChange = { distance = it },
            label = { Text("Distance") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                val uid = auth.currentUser?.uid

                if (uid == null) {
                    Toast.makeText(context, "User not logged in", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                if (homeStayId.isBlank() || spotName.isBlank() || distance.isBlank()) {
                    Toast.makeText(context, "Fill HomeStay ID, place and distance", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                scope.launch {
                    try {
                        val spot = LocalSpot(
                            homeStayId = homeStayId,
                            hostUid = uid,
                            name = spotName,
                            distance = distance,
                            description = description
                        )

                        repository.saveLocalSpot(spot)

                        Toast.makeText(context, "Local spot added", Toast.LENGTH_SHORT).show()

                        spotName = ""
                        distance = ""
                        description = ""

                    } catch (e: Exception) {
                        Toast.makeText(context, e.message, Toast.LENGTH_LONG).show()
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2D6A4F))
        ) {
            Text("Add Local Spot")
        }
    }
}
