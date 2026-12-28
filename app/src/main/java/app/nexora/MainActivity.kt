package app.nexora

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Brightness4
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject

private data class Profile(val name: String, val source: String, val value: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NexoraApp() }
    }
}

@Composable
private fun NexoraApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("nexora", 0) }
    var profiles by remember {
        mutableStateOf(runCatching {
            val a = JSONArray(prefs.getString("profiles", "[]"))
            (0 until a.length()).map { i ->
                val o = a.getJSONObject(i)
                Profile(o.optString("name"), o.optString("source"), o.optString("value"))
            }
        }.getOrDefault(emptyList()))
    }
    var theme by remember { mutableStateOf(prefs.getString("theme", "System") ?: "System") }
    var showAdd by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var input by remember { mutableStateOf("") }
    var source by remember { mutableStateOf("Happ") }
    var error by remember { mutableStateOf("") }

    fun persist(items: List<Profile>) {
        profiles = items
        val arr = JSONArray()
        items.forEach { p -> arr.put(JSONObject().put("name", p.name).put("source", p.source).put("value", p.value)) }
        prefs.edit().putString("profiles", arr.toString()).apply()
    }

    val dark = when (theme) {
        "Dark" -> true
        "Light" -> false
        else -> androidx.compose.foundation.isSystemInDarkTheme()
    }
    val scheme = if (dark) darkColorScheme(
        primary = Color(0xFF9BD66D), secondary = Color(0xFFB4D98C),
        background = Color(0xFF0B100D), surface = Color(0xFF141C16),
        surfaceVariant = Color(0xFF202B22)
    ) else lightColorScheme(
        primary = Color(0xFF386B32), secondary = Color(0xFF527A45),
        background = Color(0xFFF4F7F1), surface = Color(0xFFFFFFFF)
    )

    MaterialTheme(colorScheme = scheme) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBarNexora(onSettings = { showSettings = true })
            },
            floatingActionButton = {
                FloatingActionButton(onClick = { input = ""; error = ""; showAdd = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = "Добавить")
                }
            },
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    NavigationBarItem(selected = !showSettings, onClick = { showSettings = false },
                        icon = { Icon(Icons.Rounded.Shield, null) }, label = { Text("Подписки") })
                    NavigationBarItem(selected = showSettings, onClick = { showSettings = true },
                        icon = { Icon(Icons.Rounded.Settings, null) }, label = { Text("Настройки") })
                }
            }
        ) { padding ->
            if (showSettings) {
                Column(Modifier.fillMaxSize().padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Оформление", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text("Выберите тему приложения", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    listOf("System", "Dark", "Light").forEach { option ->
                        FilterChip(selected = theme == option, onClick = {
                            theme = option
                            prefs.edit().putString("theme", option).apply()
                        }, label = { Text(when(option) { "System" -> "Как в системе"; "Dark" -> "Тёмная"; else -> "Светлая" }) })
                    }
                    HorizontalDivider()
                    Text("NEXORA · 0.1.0", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Менеджер подписок. VPN-подключение появится после интеграции VPN-ядра.", style = MaterialTheme.typography.bodySmall)
                }
            } else {
                Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp)) {
                    Spacer(Modifier.height(18.dp))
                    Text("Ваши подключения", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    Text("Подписки Happ и Incy — в одном месте", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(22.dp))
                    Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                        Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Cloud, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Мои подписки", fontWeight = FontWeight.SemiBold)
                                Text("${profiles.size} добавлено", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                            }
                            Button(onClick = { input = ""; error = ""; showAdd = true }) { Text("Добавить") }
                        }
                    }
                    Spacer(Modifier.height(22.dp))
                    Text("Список", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(10.dp))
                    if (profiles.isEmpty()) {
                        Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Rounded.Cloud, null, modifier = Modifier.size(44.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(10.dp))
                                Text("Пока здесь пусто", fontWeight = FontWeight.SemiBold)
                                Text("Добавьте ссылку подписки или сервер", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 90.dp)) {
                            items(profiles) { profile ->
                                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                                    Row(Modifier.fillMaxWidth().padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Shield, null, tint = MaterialTheme.colorScheme.primary)
                                        Spacer(Modifier.width(12.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(profile.name, fontWeight = FontWeight.SemiBold)
                                            Text("${profile.source} · импортировано", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        IconButton(onClick = { persist(profiles - profile) }) {
                                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Удалить")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showAdd) {
            AlertDialog(
                onDismissRequest = { showAdd = false },
                title = { Text("Добавить подписку") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Выберите источник")
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Happ", "Incy", "Другое").forEach {
                                FilterChip(selected = source == it, onClick = { source = it }, label = { Text(it) })
                            }
                        }
                        OutlinedTextField(value = input, onValueChange = { input = it; error = "" },
                            label = { Text("Ссылка или конфигурация") },
                            placeholder = { Text("https://… или vless://…") },
                            minLines = 3, maxLines = 5)
                        if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        Text("Можно вставить URL подписки или одну/несколько строк конфигурации.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val raw = input.trim()
                        if (raw.isBlank()) { error = "Вставьте ссылку или конфигурацию." }
                        else {
                            val lines = decodeProfiles(raw)
                            val additions = lines.mapIndexed { index, value ->
                                val prefix = value.substringBefore("://").uppercase().takeIf { it != value } ?: "SUB"
                                Profile(if (lines.size == 1) "$prefix · ${raw.take(34)}" else "$prefix · Сервер ${index + 1}", source, value)
                            }
                            persist(profiles + additions)
                            showAdd = false
                        }
                    }) { Text("Сохранить") }
                },
                dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Отмена") } }
            )
        }
    }
}

private fun decodeProfiles(raw: String): List<String> {
    val direct = raw.lines().map { it.trim() }.filter { it.isNotBlank() && !it.startsWith("#") }
    val candidate = if (direct.any { it.contains("://") }) direct else {
        runCatching {
            val decoded = android.util.Base64.decode(raw.replace("\\s".toRegex(), ""), android.util.Base64.DEFAULT)
            String(decoded).lines().map { it.trim() }.filter { it.contains("://") }
        }.getOrDefault(emptyList())
    }
    return candidate.ifEmpty { listOf(raw) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopAppBarNexora(onSettings: () -> Unit) {
    TopAppBar(
        title = { Text("NEXORA", fontWeight = FontWeight.ExtraBold, letterSpacing = androidx.compose.ui.unit.sp(2)) },
        actions = { IconButton(onClick = onSettings) { Icon(Icons.Rounded.Brightness4, contentDescription = "Тема") } },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
    )
}
