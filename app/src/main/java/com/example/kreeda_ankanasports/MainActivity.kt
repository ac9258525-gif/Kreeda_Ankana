package com.example.kreeda_ankanasports

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kreeda_ankanasports.ui.theme.KreedaAnkanaSportsTheme
import com.example.kreeda_ankanasports.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KreedaAnkanaSportsTheme {
                KreedaAnkanaApp()
            }
        }
    }
}

sealed class Screen(val icon: ImageVector, val label: String) {
    object Ground : Screen(Icons.Default.LocationOn, "Ground")
    object Challenges : Screen(Icons.Default.Star, "Challenges")
    object Stats : Screen(Icons.Default.Info, "Stats")
    object History : Screen(Icons.AutoMirrored.Filled.List, "History")
    object Settings : Screen(Icons.Default.Settings, "Profile")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KreedaAnkanaApp() {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Ground) }
    
    // Global States
    var bookings by remember { mutableStateOf(listOf<Booking>()) }
    var openChallenges by remember { mutableStateOf(listOf(
        Challenge(1, "Team Alpha", "Cricket", "Open"),
        Challenge(2, "Beta Squad", "Football", "Open")
    )) }
    var playerStats by remember { mutableStateOf(listOf(
        PlayerStat("John Doe", "Cricket", 450, 12, 35, 5),
        PlayerStat("Mike Ross", "Football", 15, 0, 0, 0, goals = 8),
        PlayerStat("Sarah Smith", "Volleyball", 0, 0, 0, 0, points = 120)
    )) }
    var profileName by remember { mutableStateOf("Guest Player") }
    var profileSports by remember { mutableStateOf("Cricket, Football") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_app_logo),
                            contentDescription = "App Logo",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "KREEDA ANKANA", 
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 2.sp,
                            color = MaterialTheme.colorScheme.primary
                        ) 
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = LightPink,
                    titleContentColor = TextDarkBlue
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = White,
                tonalElevation = 8.dp
            ) {
                val items = listOf(Screen.Ground, Screen.Challenges, Screen.Stats, Screen.History, Screen.Settings)
                items.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.label) },
                        label = { Text(screen.label, fontSize = 10.sp) },
                        selected = currentScreen == screen,
                        onClick = { currentScreen = screen },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = TextDarkBlue,
                            unselectedIconColor = Gray,
                            indicatorColor = CarrotGreen
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier.padding(innerPadding).fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            when (currentScreen) {
                is Screen.Ground -> GroundScreen(bookings, 
                    onBookingConfirmed = { newBooking -> bookings += newBooking },
                    onDeleteBooking = { booking -> bookings = bookings.filter { it != booking } }
                )
                is Screen.Challenges -> ChallengesScreen(openChallenges) { updatedList ->
                    openChallenges = updatedList
                }
                is Screen.Stats -> StatsScreen(playerStats) { newStat ->
                    playerStats = playerStats + newStat
                }
                is Screen.History -> GroundHistoryScreen()
                is Screen.Settings -> ProfileScreen(profileName, profileSports, 
                    onUpdate = { n, s -> profileName = n; profileSports = s })
            }
        }
    }
}

data class Booking(val id: Long = System.currentTimeMillis(), val date: String, val slot: String)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroundScreen(bookings: List<Booking>, onBookingConfirmed: (Booking) -> Unit, onDeleteBooking: (Booking) -> Unit) {
    val datePickerState = rememberDatePickerState()
    var showDatePicker by remember { mutableStateOf(false) }
    var selectedDate by remember { mutableLongStateOf(Calendar.getInstance().timeInMillis) }
    val sdf = SimpleDateFormat("EEEE, MMM d, yyyy", Locale.getDefault())
    val dateString = sdf.format(Date(selectedDate))

    val timeSlots = listOf(
        "06:00 - 07:00", "07:00 - 08:00", "08:00 - 09:00", "09:00 - 10:00", 
        "10:00 - 11:00", "16:00 - 17:00", "17:00 - 18:00", "18:00 - 19:00", 
        "19:00 - 20:00", "20:00 - 21:00", "21:00 - 22:00"
    )
    var selectedSlot by remember { mutableStateOf("") }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { selectedDate = it }
                    showDatePicker = false
                }) { Text("OK", color = TextDarkBlue) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel", color = TextRed) }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Ground Booking", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextDarkBlue)
        Spacer(modifier = Modifier.height(16.dp))
        
        Card(
            modifier = Modifier.fillMaxWidth().clickable { showDatePicker = true },
            colors = CardDefaults.cardColors(containerColor = LightGreen)
        ) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.DateRange, contentDescription = null, tint = TextDarkBlue)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Select Date", fontSize = 12.sp, color = TextDarkGray)
                    Text(dateString, fontWeight = FontWeight.Bold, color = TextDarkBlue)
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text("Available Slots", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = TextDarkBlue)
        
        LazyColumn(
            modifier = Modifier.weight(1f).padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(timeSlots) { slot ->
                val isSelected = selectedSlot == slot
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable { selectedSlot = slot }.clip(RoundedCornerShape(8.dp)),
                    color = if (isSelected) TextDarkBlue else White,
                    border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, Color.LightGray)
                ) {
                    Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(slot, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                             color = if (isSelected) White else TextBlack)
                        if (isSelected) Icon(Icons.Default.Check, contentDescription = null, tint = White)
                    }
                }
            }
        }

        Button(
            onClick = { 
                onBookingConfirmed(Booking(date = dateString, slot = selectedSlot))
                selectedSlot = ""
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            enabled = selectedSlot.isNotEmpty(),
            colors = ButtonDefaults.buttonColors(containerColor = TextDarkBlue),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Confirm Booking", color = White)
        }

        if (bookings.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Gray.copy(alpha = 0.3f))
            Spacer(modifier = Modifier.height(16.dp))
            Text("Your Recent Bookings", fontWeight = FontWeight.Bold, color = TextDarkBlue)
            LazyColumn(modifier = Modifier.height(150.dp)) {
                items(bookings.reversed()) { booking ->
                    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), colors = CardDefaults.cardColors(containerColor = White)) {
                        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text(booking.date, fontSize = 12.sp, color = TextDarkGray)
                                Text(booking.slot, fontWeight = FontWeight.Bold, color = TextBlack)
                            }
                            IconButton(onClick = { onDeleteBooking(booking) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = TextRed)
                            }
                        }
                    }
                }
            }
        }
    }
}

data class Challenge(
    val id: Int, 
    val teamName: String, 
    val sport: String, 
    var status: String, 
    var matchDate: String = "", 
    var matchTime: String = ""
)

@Composable
fun ChallengesScreen(openChallenges: List<Challenge>, onUpdateChallenges: (List<Challenge>) -> Unit) {
    var showAddDialog by remember { mutableStateOf(false) }
    var showAcceptDialog by remember { mutableStateOf<Challenge?>(null) }
    var teamName by remember { mutableStateOf("") }
    var sportName by remember { mutableStateOf("") }

    // Add Challenge Dialog
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Post Open Challenge", color = TextDarkBlue) },
            text = {
                Column {
                    OutlinedTextField(value = teamName, onValueChange = { teamName = it }, label = { Text("Your Team Name") })
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = sportName, onValueChange = { sportName = it }, label = { Text("Sport") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (teamName.isNotBlank() && sportName.isNotBlank()) {
                        val newChallenge = Challenge(System.currentTimeMillis().toInt(), teamName, sportName, "Open")
                        onUpdateChallenges(openChallenges + newChallenge)
                        showAddDialog = false
                        teamName = ""
                        sportName = ""
                    }
                }, colors = ButtonDefaults.buttonColors(containerColor = TextDarkBlue)) { Text("Post") }
            }
        )
    }

    // Accept Challenge Dialog
    if (showAcceptDialog != null) {
        var date by remember { mutableStateOf("") }
        var time by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAcceptDialog = null },
            title = { Text("Accept Challenge from ${showAcceptDialog?.teamName}", color = TextDarkBlue) },
            text = {
                Column {
                    Text("Set Match Schedule", fontWeight = FontWeight.Bold)
                    OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date (e.g. 25 Oct)") })
                    OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Time (e.g. 6 PM)") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    val newList = openChallenges.map {
                        if (it.id == showAcceptDialog?.id) {
                            it.copy(status = "Accepted", matchDate = date, matchTime = time)
                        } else it
                    }
                    onUpdateChallenges(newList)
                    showAcceptDialog = null
                }, colors = ButtonDefaults.buttonColors(containerColor = CarrotGreen)) { Text("Accept & Schedule", color = TextDarkBlue) }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Challenges", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextDarkBlue)
            Spacer(modifier = Modifier.height(16.dp))
            
            Text("Active Challenges", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = TextRed)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(vertical = 8.dp)) {
                items(openChallenges) { challenge ->
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = if(challenge.status == "Accepted") CarrotGreen else White)) {
                        Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(challenge.teamName, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextDarkBlue)
                                Text(challenge.sport, color = TextDarkGray)
                                if (challenge.status == "Accepted") {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Match on: ${challenge.matchDate} at ${challenge.matchTime}", color = TextRed, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                            if (challenge.status == "Open") {
                                Button(onClick = { showAcceptDialog = challenge }, colors = ButtonDefaults.buttonColors(containerColor = TextDarkBlue)) {
                                    Text("Accept")
                                }
                            } else {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = TextDarkBlue)
                            }
                        }
                    }
                }
            }
        }
        
        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp),
            containerColor = TextDarkBlue
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Challenge", tint = White)
        }
    }
}

data class PlayerStat(
    val name: String, 
    val sport: String, 
    val runs: Int = 0, 
    val sixes: Int = 0, 
    val fours: Int = 0, 
    val wickets: Int = 0,
    val goals: Int = 0,
    val points: Int = 0
)

@Composable
fun StatsScreen(stats: List<PlayerStat>, onAddStat: (PlayerStat) -> Unit) {
    var showDialog by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var selectedSport by remember { mutableStateOf("Cricket") }
    var val1 by remember { mutableStateOf("") } // Runs / Goals / Points
    var val2 by remember { mutableStateOf("") } // Sixes
    var val3 by remember { mutableStateOf("") } // Fours

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Add Player Stats", color = TextDarkBlue) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Player Name") })
                    Text("Select Sport", modifier = Modifier.padding(top = 8.dp))
                    Row {
                        RadioButton(selected = selectedSport == "Cricket", onClick = { selectedSport = "Cricket" })
                        Text("Cricket", Modifier.align(Alignment.CenterVertically))
                        RadioButton(selected = selectedSport == "Football", onClick = { selectedSport = "Football" })
                        Text("Football", Modifier.align(Alignment.CenterVertically))
                    }
                    OutlinedTextField(value = val1, onValueChange = { val1 = it }, label = { Text(if(selectedSport == "Cricket") "Runs" else "Goals/Points") })
                    if (selectedSport == "Cricket") {
                        OutlinedTextField(value = val2, onValueChange = { val2 = it }, label = { Text("Sixes") })
                        OutlinedTextField(value = val3, onValueChange = { val3 = it }, label = { Text("Fours") })
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val stat = if(selectedSport == "Cricket") {
                        PlayerStat(name, "Cricket", val1.toIntOrNull() ?: 0, val2.toIntOrNull() ?: 0, val3.toIntOrNull() ?: 0)
                    } else {
                        PlayerStat(name, selectedSport, goals = val1.toIntOrNull() ?: 0, points = val1.toIntOrNull() ?: 0)
                    }
                    onAddStat(stat)
                    showDialog = false
                }, colors = ButtonDefaults.buttonColors(containerColor = TextDarkBlue)) { Text("Save") }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Leaderboard & Stats", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextDarkBlue)
            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(stats) { stat ->
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = White)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(stat.name, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = TextDarkBlue)
                                Badge(containerColor = CarrotGreen) { Text(stat.sport, color = TextDarkBlue) }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                                if (stat.sport == "Cricket") {
                                    StatItem("Runs", stat.runs.toString(), TextRed)
                                    StatItem("6s", stat.sixes.toString(), TextBlack)
                                    StatItem("4s", stat.fours.toString(), TextBlack)
                                } else if (stat.sport == "Football") {
                                    StatItem("Goals", stat.goals.toString(), TextRed)
                                } else {
                                    StatItem("Points", stat.points.toString(), TextRed)
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showDialog = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp),
            containerColor = TextRed
        ) {
            Icon(Icons.Default.Edit, contentDescription = "Edit Stats", tint = White)
        }
    }
}

@Composable
fun StatItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 12.sp, color = Gray)
        Text(value, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = color)
    }
}

@Composable
fun GroundHistoryScreen() {
    val history = listOf(
        GroundHistory("Cricket", "Warriors vs Titans", "156 - 142", "Warriors won by 14 runs", "Highlights: Best catching by Smith. 3 wickets by John."),
        GroundHistory("Football", "Aces vs United", "3 - 1", "Aces won by 2 goals", "Highlights: Hat-trick by Leo. Great saves by GK."),
        GroundHistory("Volleyball", "Spikers vs Smashers", "25-21, 25-18", "Spikers won 2-0", "Highlights: Amazing serves by Sarah."),
        GroundHistory("Cricket", "Eagles vs Falcons", "201 - 198", "Eagles won by 3 runs", "Highlights: Last ball thriller. 50 by Mike.")
    )

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Ground History & Highlights", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextDarkBlue)
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(history) { item ->
                Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = White)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(item.sport, color = TextRed, fontWeight = FontWeight.Bold)
                            Text("Recent Match", fontSize = 12.sp, color = Gray)
                        }
                        Text(item.teams, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDarkBlue)
                        Text("Score: ${item.score}", fontSize = 16.sp, color = TextBlack)
                        Text(item.margin, fontSize = 14.sp, color = CarrotGreen, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(item.highlights, fontSize = 13.sp, color = TextDarkGray, fontStyle = FontStyle.Italic)
                    }
                }
            }
        }
    }
}

data class GroundHistory(val sport: String, val teams: String, val score: String, val margin: String, val highlights: String)

@Composable
fun ProfileScreen(name: String, sports: String, onUpdate: (String, String) -> Unit) {
    var editName by remember { mutableStateOf(name) }
    var editSports by remember { mutableStateOf(sports) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("User Profile", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextDarkBlue)
        Spacer(modifier = Modifier.height(24.dp))
        
        Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = LightPink)) {
            Column(modifier = Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = editName, 
                    onValueChange = { editName = it }, 
                    label = { Text("Full Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = editSports, 
                    onValueChange = { editSports = it }, 
                    label = { Text("Sports You Play") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = { onUpdate(editName, editSports) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = TextDarkBlue)
                ) {
                    Text("Save Profile", color = White)
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        Text("App Settings", fontWeight = FontWeight.Bold, color = TextDarkBlue)
        SettingsItem(icon = Icons.Default.Notifications, title = "Notifications", subtitle = "On")
        SettingsItem(icon = Icons.Default.Lock, title = "Privacy", subtitle = "Managed")
        SettingsItem(icon = Icons.Default.Info, title = "About KREEDA ANKANA", subtitle = "Version 2.0.0")
    }
}

@Composable
fun SettingsItem(icon: ImageVector, title: String, subtitle: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = TextDarkBlue, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextBlack)
            Text(subtitle, fontSize = 14.sp, color = Gray)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AppPreview() {
    KreedaAnkanaSportsTheme {
        KreedaAnkanaApp()
    }
}
