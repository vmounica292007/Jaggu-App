package com.projectjaggu.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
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

private val Cream = Color(0xFFFFF8F0)
private val Ink = Color(0xFF382C27)
private val Brown = Color(0xFF8A5B43)
private val Peach = Color(0xFFFFE4CF)
private val Green = Color(0xFF6D9276)
private val Lilac = Color(0xFFECE6F7)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { JagguApp() }
    }
}

@Composable
fun JagguApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("jaggu_local", 0) }
    var tab by remember { mutableStateOf("Home") }
    var taskText by remember { mutableStateOf("") }
    var tasks by remember {
        mutableStateOf(prefs.getStringSet("tasks", setOf("Plan one important thing", "Drink some water"))!!.toList())
    }
    var done by remember { mutableStateOf(prefs.getStringSet("done", emptySet())!!.toSet()) }
    var mood by remember { mutableStateOf(prefs.getString("mood", "") ?: "") }
    var journal by remember { mutableStateOf(prefs.getString("journal", "") ?: "") }
    var english by remember { mutableStateOf("") }
    var goal by remember { mutableStateOf(prefs.getString("goal", "") ?: "") }
    var appreciation by remember { mutableStateOf(prefs.getString("appreciation", "You make a difference just by being you. Keep going, Jaga. ❤️") ?: "") }

    MaterialTheme(colorScheme = lightColorScheme(
        background = Cream, surface = Color.White, primary = Brown,
        onBackground = Ink, onSurface = Ink, secondary = Green
    )) {
        Scaffold(
            containerColor = Cream,
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    val items = listOf("Home", "Tasks", "Feelings", "Level Up", "Love")
                    val icons = listOf(Icons.Default.Home, Icons.Default.CheckCircle, Icons.Default.Favorite,
                        Icons.Default.School, Icons.Default.AutoAwesome)
                    items.forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = tab == label,
                            onClick = { tab = label },
                            icon = { Icon(icons[index], contentDescription = label) },
                            label = { Text(label, fontSize = 10.sp) }
                        )
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                when (tab) {
                    "Home" -> HomeScreen(tasks.count { it in done }, tasks.size, mood) { tab = it }
                    "Tasks" -> TasksScreen(tasks, done, taskText,
                        onText = { taskText = it },
                        onAdd = {
                            if (taskText.isNotBlank()) {
                                tasks = tasks + taskText.trim()
                                prefs.edit().putStringSet("tasks", tasks.toSet()).apply()
                                taskText = ""
                            }
                        },
                        onToggle = { task ->
                            done = if (task in done) done - task else done + task
                            prefs.edit().putStringSet("done", done).apply()
                        },
                        onDelete = { task ->
                            tasks = tasks - task
                            done = done - task
                            prefs.edit().putStringSet("tasks", tasks.toSet()).putStringSet("done", done).apply()
                        })
                    "Feelings" -> FeelingsScreen(mood, journal,
                        onMood = { mood = it; prefs.edit().putString("mood", it).apply() },
                        onJournal = { journal = it; prefs.edit().putString("journal", it).apply() })
                    "Level Up" -> LevelUpScreen(english, { english = it }, goal,
                        { goal = it; prefs.edit().putString("goal", it).apply() })
                    else -> LoveScreen(appreciation, { appreciation = it; prefs.edit().putString("appreciation", it).apply() })
                }
            }
        }
    }
}

@Composable
fun PageTitle(kicker: String, title: String, subtitle: String = "") {
    Column(Modifier.padding(horizontal = 22.dp, vertical = 18.dp)) {
        Text(kicker.uppercase(), color = Brown, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
        Spacer(Modifier.height(5.dp))
        Text(title, color = Ink, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        if (subtitle.isNotBlank()) {
            Spacer(Modifier.height(5.dp))
            Text(subtitle, color = Brown, fontSize = 14.sp)
        }
    }
}

@Composable
fun Panel(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) { Column(Modifier.padding(16.dp), content = content) }
}

@Composable
fun HomeScreen(completed: Int, total: Int, mood: String, navigate: (String) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(bottom = 22.dp)) {
        item {
            PageTitle("Your little corner of the world", "Hey, Jaggu boii! ❤️",
                "A fresh page, a fresh chance. Take today at your pace.")
        }
        item {
            Row(
                Modifier.padding(horizontal = 18.dp).fillMaxWidth()
                    .background(Peach, RoundedCornerShape(24.dp)).padding(15.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.foundation.Image(
                    painter = painterResource(R.drawable.jaggu_sunglasses),
                    contentDescription = "Jagan smiling in his sunglasses photo",
                    modifier = Modifier.size(104.dp).clip(RoundedCornerShape(20.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("TODAY'S REMINDER", color = Brown, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Main character energy, Jaggu.", color = Ink,
                        fontSize = 19.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp)
                    Spacer(Modifier.height(5.dp))
                    Text("Your pace. Your path. Your story. ❤️", color = Brown, fontSize = 12.sp)
                }
            }
        }
        item { Spacer(Modifier.height(14.dp)) }
        item {
            Row(Modifier.padding(horizontal = 18.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("TASKS", "$completed / $total", "Little steps", Modifier.weight(1f))
                StatCard("MOOD", if (mood.isBlank()) "Not set" else mood, "Check in with you", Modifier.weight(1f))
            }
        }
        item { Spacer(Modifier.height(18.dp)) }
        item {
            Column(Modifier.padding(horizontal = 18.dp)) {
                Text("A few Jaggu moments 📸", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("A little gallery to make this space feel like yours.", color = Brown, fontSize = 12.sp)
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    PhotoMemory(R.drawable.jaggu_mirror, "The everyday icon", "Just being Jaggu.")
                    PhotoMemory(R.drawable.jaggu_childhood, "Little Jaggu 🥹", "Look how far you've come.")
                    PhotoMemory(R.drawable.jaggu_family, "Precious memories", "Keep your people close.")
                    PhotoMemory(R.drawable.jaggu_sunglasses, "Main character", "Own your sunshine.")
                }
            }
        }
        item { Spacer(Modifier.height(18.dp)) }
        item {
            Column(Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Smile corner 😂", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text("Konjam sirichitu po, Jaggu!", color = Brown, fontSize = 12.sp)
                SmileCard("WHEN YOU MAKE A PERFECT PLAN", "Also me: 5 minutes break... 2 hours later 😭", "Parava illa da, restart pannalam!")
                SmileCard("JAGGU'S CEO MODE", "Mind: Let's build an empire.\\nBody: First, let's find the charger.", "One step at a time, boss 😂")
                SmileCard("TODAY'S SMALL WIN", "You showed up. That itself counts.", "Mass-u da Jaga! ❤️")
            }
        }
        item { Spacer(Modifier.height(18.dp)) }
        item {
            Column(Modifier.padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Little happy bites ☀️", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Ink)
                SmileCard("A KINDNESS CHALLENGE", "Make one person's day a little easier today.", "Small kindness can travel a long way.")
                SmileCard("A GOOD THING TO REMEMBER", "You can begin again without starting from zero.", "Your experience comes with you.")
                QuickLink("📝", "My tasks", "Make room for what matters") { navigate("Tasks") }
                QuickLink("💛", "My safe space", "No judgement. Just a moment for you.") { navigate("Feelings") }
                QuickLink("🚀", "Level up", "Practice, explore and build skills") { navigate("Level Up") }
                QuickLink("🎁", "Appreciation corner", "A reminder that you matter") { navigate("Love") }
            }
        }
    }
}

@Composable
fun PhotoMemory(imageId: Int, title: String, caption: String) {
    Column(Modifier.width(148.dp)) {
        androidx.compose.foundation.Image(
            painter = painterResource(imageId),
            contentDescription = title,
            modifier = Modifier.fillMaxWidth().height(172.dp).clip(RoundedCornerShape(18.dp)),
            contentScale = ContentScale.Crop
        )
        Spacer(Modifier.height(6.dp))
        Text(title, color = Ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text(caption, color = Brown, fontSize = 11.sp)
    }
}

@Composable
fun SmileCard(heading: String, joke: String, footer: String) {
    Column(
        Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(18.dp)).padding(14.dp)
    ) {
        Text(heading, color = Brown, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
        Spacer(Modifier.height(6.dp))
        Text(joke, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, lineHeight = 21.sp)
        Spacer(Modifier.height(5.dp))
        Text(footer, color = Green, fontSize = 12.sp)
    }
}

@Composable
fun StatCard(label: String, value: String, note: String, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(Modifier.padding(15.dp)) {
            Text(label, color = Brown, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(value, color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(note, color = Brown, fontSize = 11.sp)
        }
    }
}

@Composable
fun QuickLink(emoji: String, title: String, subtitle: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(17.dp))
        .clickable { onClick() }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(emoji, fontSize = 25.sp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold, color = Ink)
            Text(subtitle, fontSize = 12.sp, color = Brown)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Brown)
    }
}

@Composable
fun TasksScreen(tasks: List<String>, done: Set<String>, taskText: String,
                onText: (String) -> Unit, onAdd: () -> Unit,
                onToggle: (String) -> Unit, onDelete: (String) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        PageTitle("Small steps add up", "My day, my way", "No pressure to do everything. Start with one.")
        Row(Modifier.padding(horizontal = 18.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(taskText, onText, modifier = Modifier.weight(1f),
                placeholder = { Text("Add a task...") }, shape = RoundedCornerShape(16.dp), singleLine = true)
            Spacer(Modifier.width(8.dp))
            Button(onClick = onAdd, shape = RoundedCornerShape(14.dp), contentPadding = PaddingValues(14.dp)) {
                Icon(Icons.Default.Add, contentDescription = "Add task")
            }
        }
        Spacer(Modifier.height(14.dp))
        Text("${done.size} of ${tasks.size} completed", Modifier.padding(horizontal = 22.dp),
            color = Brown, fontSize = 13.sp)
        LazyColumn(contentPadding = PaddingValues(18.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
            itemsIndexed(tasks) { _, task ->
                Row(Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(16.dp)).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = task in done, onCheckedChange = { onToggle(task) })
                    Text(task, Modifier.weight(1f), color = Ink,
                        textDecoration = if (task in done) androidx.compose.ui.text.style.TextDecoration.LineThrough else null)
                    IconButton(onClick = { onDelete(task) }) { Icon(Icons.Default.Close, contentDescription = "Delete") }
                }
            }
            item {
                Text("If plans change, that's okay. Move a task, take a breath, and try again. ❤️",
                    color = Brown, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

@Composable
fun FeelingsScreen(mood: String, journal: String, onMood: (String) -> Unit, onJournal: (String) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        PageTitle("A judgement-free zone", "How are you, really?", "You can be honest here. You don't have to pretend.")
        Panel {
            Text("Pick what feels closest today", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            val moods = listOf("😊 Good", "😐 Okay", "😔 Low", "😤 Stressed", "🤩 Excited")
            moods.chunked(3).forEach { line ->
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    line.forEach { item ->
                        FilterChip(selected = mood == item, onClick = { onMood(item) }, label = { Text(item, fontSize = 11.sp) })
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Panel {
            Text("Write it out, Jaggu", fontWeight = FontWeight.Bold)
            Text("This note stays on this device in this first version.", color = Brown, fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(journal, onJournal, modifier = Modifier.fillMaxWidth().height(180.dp),
                placeholder = { Text("What's on your mind? Start anywhere...") },
                shape = RoundedCornerShape(16.dp))
        }
        Spacer(Modifier.height(12.dp))
        Text("If things feel too heavy, reach out to someone you trust. This app is a supportive tool, not a replacement for human or professional help.",
            color = Brown, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 22.dp))
    }
}

@Composable
fun LevelUpScreen(english: String, onEnglish: (String) -> Unit, goal: String, onGoal: (String) -> Unit) {
    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp)) {
        item { PageTitle("Curiosity looks good on you", "Level up, Jaga 🚀", "Learn at your own pace. Progress over perfection.") }
        item {
            Panel {
                Text("English mini-practice", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Write one sentence about your day. Try to make it clear and natural.", color = Brown, fontSize = 13.sp)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(english, onEnglish, modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Today I learned...") }, minLines = 3)
                Text("Tip: Read it aloud once. Confidence grows with practice.", color = Green, fontSize = 12.sp)
            }
        }
        item { Spacer(Modifier.height(12.dp)) }
        item {
            Panel {
                Text("Your next skill", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("What would you love to get better at?", color = Brown, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(goal, onGoal, modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("e.g. communication, business, fitness...") })
                Spacer(Modifier.height(8.dp))
                Text("CEO thought of the day", color = Brown, fontWeight = FontWeight.Bold)
                Text("What everyday problem could you make easier for someone?", color = Ink)
            }
        }
    }
}

@Composable
fun LoveScreen(message: String, onMessage: (String) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        PageTitle("A little reminder, whenever you need it", "Appreciation corner 🎁", "You deserve kindness on ordinary days too.")
        Box(Modifier.padding(horizontal = 18.dp).fillMaxWidth()
            .background(Lilac, RoundedCornerShape(24.dp)).padding(22.dp)) {
            Column {
                Text("HEY JAGANEYY,", color = Brown, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(Modifier.height(12.dp))
                Text(message, color = Ink, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, lineHeight = 30.sp)
                Spacer(Modifier.height(16.dp))
                Text("Keep being kind. Keep being curious. Your story is still unfolding. ❤️", color = Brown, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.height(16.dp))
        Panel {
            Text("Add a note for Jaga", fontWeight = FontWeight.Bold)
            Text("In this starter version, this is a local editable appreciation note.", color = Brown, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(message, onMessage, modifier = Modifier.fillMaxWidth(), minLines = 3)
        }
    }
}
