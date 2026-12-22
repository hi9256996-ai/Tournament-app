package com.arenax.tournament

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF080D1B)
private val Panel = Color(0xFF141E34)
private val Cyan = Color(0xFF19D7FF)
private val Purple = Color(0xFF8A4DFF)

data class Match(
    val id: Int,
    val title: String,
    val game: String,
    val date: String,
    val prize: String,
    val entry: String,
    val slots: Int,
    val maxSlots: Int,
    val status: String,
    val imageUri: String? = null
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ArenaXApp() }
    }
}

@Composable
fun ArenaXApp() {
    var selectedTab by remember { mutableStateOf("Home") }
    var isAdmin by remember { mutableStateOf(false) }
    var matches by remember {
        mutableStateOf(
            listOf(
                Match(1, "Battle Royale Cup", "Free Fire", "28 Dec, 7:00 PM", "₹5,000", "Free", 24, 48, "UPCOMING"),
                Match(2, "Squad Showdown", "Free Fire", "30 Dec, 6:30 PM", "₹2,000", "₹30", 18, 48, "UPCOMING")
            )
        )
    }
    var joined by remember { mutableStateOf(setOf<Int>()) }
    var showAdd by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf<String?>(null) }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Cyan, secondary = Purple, background = Navy, surface = Panel
    )) {
        Scaffold(
            containerColor = Navy,
            topBar = {
                Row(
                    Modifier.fillMaxWidth().background(Panel).padding(horizontal = 18.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("ARENA X", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
                        Text("ESPORTS TOURNAMENTS", color = Cyan, fontSize = 9.sp, letterSpacing = 2.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.NotificationsNone, contentDescription = "Notifications", tint = Color.White)
                        Spacer(Modifier.width(12.dp))
                        Text(if (isAdmin) "ADMIN" else "PLAYER", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Switch(checked = isAdmin, onCheckedChange = { isAdmin = it })
                    }
                }
            },
            bottomBar = {
                NavigationBar(containerColor = Panel) {
                    listOf(
                        "Home" to Icons.Default.Home,
                        "Matches" to Icons.Default.SportsEsports,
                        "Leaderboard" to Icons.Default.EmojiEvents,
                        "Profile" to Icons.Default.Person
                    ).forEach { (name, icon) ->
                        NavigationBarItem(
                            selected = selectedTab == name,
                            onClick = { selectedTab = name },
                            icon = { Icon(icon, contentDescription = name) },
                            label = { Text(name, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Cyan, selectedTextColor = Cyan,
                                indicatorColor = Color(0xFF263A5B),
                                unselectedIconColor = Color.LightGray,
                                unselectedTextColor = Color.LightGray
                            )
                        )
                    }
                }
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                when (selectedTab) {
                    "Home" -> HomeScreen(matches, joined, isAdmin, onJoin = { id ->
                        joined = joined + id
                        notice = "Tournament registration saved on this device."
                    }, onAdd = { showAdd = true })
                    "Matches" -> MatchScreen(matches, joined, isAdmin, onJoin = { id ->
                        joined = joined + id
                        notice = "Tournament registration saved on this device."
                    }, onAdd = { showAdd = true })
                    "Leaderboard" -> LeaderboardScreen()
                    else -> ProfileScreen(joined.size, isAdmin)
                }
                if (showAdd) {
                    AddMatchDialog(
                        onDismiss = { showAdd = false },
                        onSave = { title, game, date, prize, entry, image ->
                            val nextId = (matches.maxOfOrNull { it.id } ?: 0) + 1
                            matches = matches + Match(nextId, title, game, date, prize, entry, 0, 48, "UPCOMING", image)
                            showAdd = false
                            notice = "Match added in this demo session."
                        }
                    )
                }
                notice?.let {
                    AlertDialog(
                        onDismissRequest = { notice = null },
                        title = { Text("ARENA X") },
                        text = { Text(it) },
                        confirmButton = { TextButton(onClick = { notice = null }) { Text("OK") } }
                    )
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    matches: List<Match>, joined: Set<Int>, isAdmin: Boolean,
    onJoin: (Int) -> Unit, onAdd: () -> Unit
) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Column(
                Modifier.fillMaxWidth().background(
                    androidx.compose.ui.graphics.Brush.linearGradient(listOf(Color(0xFF123A70), Color(0xFF44206B), Panel)),
                    RoundedCornerShape(22.dp)
                ).padding(22.dp)
            ) {
                Text("WELCOME TO THE ARENA", color = Cyan, fontSize = 11.sp, letterSpacing = 2.sp)
                Spacer(Modifier.height(8.dp))
                Text("PLAY. COMPETE.\nWIN BIG.", fontSize = 32.sp, fontWeight = FontWeight.Black, lineHeight = 37.sp)
                Spacer(Modifier.height(8.dp))
                Text("Find your next competition.", color = Color.LightGray)
                if (isAdmin) {
                    Spacer(Modifier.height(14.dp))
                    Button(onClick = onAdd) { Icon(Icons.Default.Add, null); Text(" Create Match") }
                }
            }
        }
        item { SectionHeading("FEATURED TOURNAMENTS", "${matches.size} available") }
        items(matches) { match ->
            MatchCard(match, joined.contains(match.id), onJoin)
        }
        item {
            Text("Demo build: match data is currently stored in app memory only.",
                color = Color.Gray, fontSize = 11.sp, modifier = Modifier.padding(vertical = 8.dp))
        }
    }
}

@Composable
fun MatchScreen(matches: List<Match>, joined: Set<Int>, isAdmin: Boolean, onJoin: (Int) -> Unit, onAdd: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("ALL TOURNAMENTS", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            if (isAdmin) IconButton(onClick = onAdd) { Icon(Icons.Default.AddCircle, "Add match", tint = Cyan) }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(matches) { MatchCard(it, joined.contains(it.id), onJoin) }
        }
    }
}

@Composable
fun SectionHeading(title: String, subtitle: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        Text(subtitle, color = Cyan, fontSize = 11.sp)
    }
}

@Composable
fun MatchCard(match: Match, isJoined: Boolean, onJoin: (Int) -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(48.dp).background(Color(0xFF263A5B), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.SportsEsports, null, tint = Cyan, modifier = Modifier.size(28.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(match.title, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(match.game, color = Color.LightGray, fontSize = 12.sp)
                }
                Text(match.status, color = Color(0xFF4CE0A1), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(14.dp))
            Text("📅  ${match.date}", color = Color.LightGray, fontSize = 12.sp)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                InfoCell("PRIZE POOL", match.prize)
                InfoCell("ENTRY", match.entry)
                InfoCell("SLOTS", "${match.slots}/${match.maxSlots}")
            }
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = { onJoin(match.id) },
                enabled = !isJoined && match.slots < match.maxSlots,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = if (isJoined) Color(0xFF34515A) else Color(0xFF176FE5))
            ) { Text(if (isJoined) "REGISTERED" else "REGISTER FOR MATCH") }
        }
    }
}

@Composable
fun InfoCell(label: String, value: String) {
    Column {
        Text(label, color = Color.Gray, fontSize = 9.sp)
        Text(value, color = Cyan, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@Composable
fun LeaderboardScreen() {
    Column(Modifier.fillMaxSize().padding(18.dp)) {
        Text("LEADERBOARD", fontSize = 22.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(18.dp))
        listOf("🥇  Player One" to "120 PTS", "🥈  Player Two" to "95 PTS", "🥉  Player Three" to "80 PTS").forEach {
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp).background(Panel, RoundedCornerShape(14.dp)).padding(18.dp),
                horizontalArrangement = Arrangement.SpaceBetween) {
                Text(it.first, fontWeight = FontWeight.Bold)
                Text(it.second, color = Cyan)
            }
        }
        Text("Sample leaderboard — connect a trusted results source before publishing real rankings.",
            color = Color.Gray, fontSize = 11.sp, modifier = Modifier.padding(top = 12.dp))
    }
}

@Composable
fun ProfileScreen(joinedCount: Int, isAdmin: Boolean) {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Box(Modifier.size(76.dp).background(Panel, RoundedCornerShape(38.dp)), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Person, null, tint = Cyan, modifier = Modifier.size(42.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text(if (isAdmin) "Admin preview" else "Guest Player", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("Tournament registrations: $joinedCount", color = Color.LightGray)
        Spacer(Modifier.height(12.dp))
        Text("Account sign-in and secure admin roles must be connected before public launch.",
            color = Color.Gray, fontSize = 12.sp)
    }
}

@Composable
fun AddMatchDialog(onDismiss: () -> Unit, onSave: (String, String, String, String, String, String?) -> Unit) {
    var title by remember { mutableStateOf("") }
    var game by remember { mutableStateOf("Free Fire") }
    var date by remember { mutableStateOf("") }
    var prize by remember { mutableStateOf("") }
    var entry by remember { mutableStateOf("Free") }
    var imageUri by remember { mutableStateOf<Uri?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { imageUri = it }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("CREATE TOURNAMENT") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Match title") }, singleLine = true)
                OutlinedTextField(game, { game = it }, label = { Text("Game name") }, singleLine = true)
                OutlinedTextField(date, { date = it }, label = { Text("Date and time") }, singleLine = true)
                OutlinedTextField(prize, { prize = it }, label = { Text("Prize pool") }, singleLine = true)
                OutlinedTextField(entry, { entry = it }, label = { Text("Entry fee") }, singleLine = true)
                OutlinedButton(onClick = { picker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Default.PhotoLibrary, null)
                    Text(if (imageUri == null) " Choose thumbnail from gallery" else " Thumbnail selected")
                }
                Text("Image selection is local in this demo. Cloud upload needs Firebase Storage setup.", fontSize = 10.sp, color = Color.Gray)
            }
        },
        confirmButton = {
            TextButton(
                enabled = title.isNotBlank() && date.isNotBlank(),
                onClick = { onSave(title, game, date, prize.ifBlank { "TBA" }, entry, imageUri?.toString()) }
            ) { Text("SAVE") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("CANCEL") } }
    )
}
