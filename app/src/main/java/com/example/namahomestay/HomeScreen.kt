package com.example.namahomestay

import android.content.ClipData
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
@Composable
fun HomeScreen(
    auth: FirebaseAuth,
    repository: HomeStayRepository,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    var screen by remember { mutableStateOf("home") }

    val hostUid = auth.currentUser?.uid ?: ""
    var homeStays by remember { mutableStateOf<List<HomeStay>>(emptyList()) }

    LaunchedEffect(hostUid) {
        repository.listenHostHomeStays(hostUid) {
            homeStays = it
        }
    }

    Scaffold(
        bottomBar = {
            PremiumBottomNavigation(
                selectedScreen = screen,
                onItemClick = { screen = it }
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFEFAE0),
                            Color(0xFFE9F5DB)
                        )
                    )
                )
                .padding(16.dp)
        ) {

            PremiumHeader()

            Spacer(modifier = Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (screen) {
                    "home" -> AnimatedPage {
                        WelcomeHomeContent()
                    }

                    "id" -> AnimatedPage {
                        HomeStayIdScreen(homeStays, context)
                    }

                    "profile" -> AnimatedPage {
                        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                            HomeProfileScreen(auth, repository)
                        }
                    }

                    "menu" -> AnimatedPage {
                        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                            DailyMenuScreen(repository)
                        }
                    }

                    "browse" -> AnimatedPage {
                        TravellerBrowseScreen(repository)
                    }

                    "inquiry" -> AnimatedPage {
                        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                            InquiryBoxScreen(auth, repository)
                        }
                    }

                    "guide" -> AnimatedPage {
                        Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                            LocalGuideScreen(auth, repository)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            PremiumButton(
                text = "Logout",
                color = Color(0xFFB00020),
                onClick = onLogout
            )
        }
    }
}

@Composable
fun PremiumHeader() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(28.dp)),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF2D6A4F) // 👈 IMPORTANT FIX
        )
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(58.dp)
                    .background(Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = null,
                    tint = Color(0xFF2D6A4F),
                    modifier = Modifier.size(34.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column {
                Text(
                    text = "Namma HomeStay",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Premium local stays made simple",
                    color = Color(0xFFE9F5DB),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
@Composable
fun WelcomeHomeContent() {
    Column {

        // 🔥 IMAGE BANNER
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.homestay),
                contentDescription = "HomeStay Image",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 🔥 TEXT CARD
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(8.dp, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {

                Text(
                    text = "Welcome to Namma HomeStay",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color(0xFF2D6A4F),
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Manage your rural homestay profile, update today’s menu, and let travellers discover your stay.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Black
                )
            }
        }
    }
}

@Composable
fun PremiumBottomNavigation(
    selectedScreen: String,
    onItemClick: (String) -> Unit
) {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 12.dp
    ) {
        BottomNavItem("home", "Home", "🏠", selectedScreen, onItemClick)
        BottomNavItem("id", "ID", "🪪", selectedScreen, onItemClick)
        BottomNavItem("browse", "Browse", "🔍", selectedScreen, onItemClick)
        BottomNavItem("menu", "Menu", "🍽️", selectedScreen, onItemClick)
        BottomNavItem("guide", "Guide", "📍", selectedScreen, onItemClick)
        BottomNavItem("profile", "Profile", "👤", selectedScreen, onItemClick)
    }
}

@Composable
fun RowScope.BottomNavItem(
    route: String,
    label: String,
    icon: String,
    selectedScreen: String,
    onItemClick: (String) -> Unit
) {
    NavigationBarItem(
        selected = selectedScreen == route,
        onClick = { onItemClick(route) },
        icon = {
            Text(text = icon)
        },
        label = {
            Text(
                text = label,
                fontWeight = FontWeight.SemiBold
            )
        },
        colors = NavigationBarItemDefaults.colors(
            selectedIconColor = Color.White,
            selectedTextColor = Color(0xFF2D6A4F),
            indicatorColor = Color(0xFF2D6A4F),
            unselectedIconColor = Color.Gray,
            unselectedTextColor = Color.Gray
        )
    )
}

@Composable
fun AnimatedPage(content: @Composable () -> Unit) {
    AnimatedVisibility(
        visible = true,
        enter = fadeIn(animationSpec = tween(500)) +
                slideInVertically(
                    initialOffsetY = { it / 5 },
                    animationSpec = tween(500)
                )
    ) {
        content()
    }
}

@Composable
fun HomeStayIdScreen(
    homeStays: List<HomeStay>,
    context: Context
) {
    Column {
        Text(
            text = "Your HomeStay IDs",
            style = MaterialTheme.typography.titleLarge,
            color = Color(0xFF2D6A4F),
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (homeStays.isEmpty()) {
            Text("No HomeStay created yet. Go to Profile and save your HomeStay first.")
        } else {
            homeStays.forEach { home ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Name: ${home.propertyName}",
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "ID: ${home.id}",
                            color = Color(0xFF2D6A4F),
                            fontWeight = FontWeight.SemiBold
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        PremiumButton(
                            text = "Copy ID",
                            color = Color(0xFF2D6A4F),
                            onClick = {
                                val clipboard =
                                    context.getSystemService(Context.CLIPBOARD_SERVICE)
                                            as android.content.ClipboardManager

                                val clip = ClipData.newPlainText("HomeStay ID", home.id)
                                clipboard.setPrimaryClip(clip)

                                Toast.makeText(
                                    context,
                                    "HomeStay ID copied",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PremiumButton(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF6A4FB3),
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(containerColor = color),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        Text(
            text = text,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
    }
}