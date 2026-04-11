package com.sanlitech.miprimerapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.*
import com.sanlitech.miprimerapp.*
import java.util.Locale

// =================================================================
// EJEMPLOS DE UI CON JETPACK COMPOSE
// =================================================================

// ─── PANTALLA DE PRÁCTICA ──────────────────────────────────────

@Composable
fun PracticeScreen(
    vm: PracticeViewModel = viewModel()
) {
    val currentPhrase by vm.currentPhrase.collectAsState()
    val showTranslation by vm.showTranslation.collectAsState()
    val progress by vm.progress.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = currentPhrase?.text ?: "",
                    style = MaterialTheme.typography.headlineMedium
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AssistChip(
                        onClick = { },
                        label = { Text(currentPhrase?.cefrLevel ?: "") }
                    )
                    AssistChip(
                        onClick = { },
                        label = { Text(currentPhrase?.category ?: "") }
                    )
                    AssistChip(
                        onClick = { },
                        label = { Text(currentPhrase?.accent ?: "") }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                if (showTranslation) {
                    Text(
                        text = currentPhrase?.translation ?: "",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { vm.playAudio() },
                modifier = Modifier.weight(1f)
            ) {
                Text("🔊 Escuchar")
            }
            OutlinedButton(
                onClick = { vm.toggleTranslation() },
                modifier = Modifier.weight(1f)
            ) {
                Text(if (showTranslation) "Ocultar" else "Traducir")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = { vm.recordPronunciation() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("🎤 Grabar mi pronunciación")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "¿Qué tan bien la recuerdas?",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { vm.markDifficulty(1) },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) { Text("Difícil") }

            Button(
                onClick = { vm.markDifficulty(3) },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.tertiary
                )
            ) { Text("Media") }

            Button(
                onClick = { vm.markDifficulty(5) },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) { Text("Fácil") }
        }
    }
}

// ─── PANTALLA DE SELECCIÓN DE SESIÓN ───────────────────────────

@Composable
fun SessionSelectorScreen(
    onSessionSelected: (PracticeSession) -> Unit
) {
    var selectedLevel by remember { mutableStateOf("B1") }
    var selectedAccent by remember { mutableStateOf("US") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var sessionLength by remember { mutableIntStateOf(20) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Configurar sesión de práctica", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(24.dp))

        Text("Nivel CEFR", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("A1", "A2", "B1", "B2", "C1", "C2").forEach { level ->
                FilterChip(
                    selected = selectedLevel == level,
                    onClick = { selectedLevel = level },
                    label = { Text(level) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Acento", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedAccent == "US",
                onClick = { selectedAccent = "US" },
                label = { Text("Americano") }
            )
            FilterChip(
                selected = selectedAccent == "UK",
                onClick = { selectedAccent = "UK" },
                label = { Text("Británico") }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Categoría (opcional)", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                null to "Todas",
                "Expression" to "Expresiones",
                "Slang" to "Slang",
                "Idiom" to "Idioms",
                "Phrasal Verb" to "Phrasal Verbs"
            ).forEach { (category, label) ->
                FilterChip(
                    selected = selectedCategory == category,
                    onClick = { selectedCategory = category },
                    label = { Text(label) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Duración: $sessionLength frases",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Slider(
            value = sessionLength.toFloat(),
            onValueChange = { sessionLength = it.toInt() },
            valueRange = 5f..50f,
            steps = 8
        )

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                onSessionSelected(
                    PracticeSession(
                        level = selectedLevel,
                        accent = selectedAccent,
                        focusCategory = selectedCategory,
                        sessionLength = sessionLength
                    )
                )
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Iniciar sesión")
        }
    }
}

// ─── PANTALLA DE PROGRESO ──────────────────────────────────────

@Composable
fun ProgressScreen(
    vm: ProgressViewModel = viewModel()
) {
    val userProgress by vm.userProgress.collectAsState()
    val levelProgress by vm.levelProgress.collectAsState()
    val statistics by vm.statistics.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Tu progreso", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(24.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Nivel actual: ${userProgress.currentLevel}",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { levelProgress / 100f },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${String.format(Locale.getDefault(), "%.1f", levelProgress)}% completado",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Estadísticas", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                StatRow("Frases dominadas", "${userProgress.masteredPhrases.size}")
                StatRow("Racha actual", "${statistics.currentStreak} días")
                StatRow("Total practicado", "${statistics.totalPracticed}")
                StatRow("Acento preferido", userProgress.preferredAccent)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Progreso por nivel", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(8.dp))

        listOf("A1", "A2", "B1", "B2", "C1", "C2").forEach { level ->
            LevelProgressCard(
                level = level,
                progress = statistics.progressByLevel[level] ?: 0f
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(value, style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun LevelProgressCard(level: String, progress: Float) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = level,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(0.2f)
            )
            Column(modifier = Modifier.weight(0.8f)) {
                LinearProgressIndicator(
                    progress = { progress / 100f },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${String.format(Locale.getDefault(), "%.0f", progress)}%",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

// ─── PANTALLA DE BÚSQUEDA ──────────────────────────────────────

@Composable
fun SearchScreen(
    vm: SearchViewModel = viewModel()
) {
    var searchQuery by remember { mutableStateOf("") }
    val searchResults by vm.searchResults.collectAsState()
    val filterLevel by vm.filterLevel.collectAsState()
    val filterCategory by vm.filterCategory.collectAsState()
    val filterAccent by vm.filterAccent.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = {
                searchQuery = it
                vm.search(it)
            },
            label = { Text("Buscar frase...") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = filterLevel != null,
                onClick = { vm.filterLevel.value = if (filterLevel == null) "B1" else null },
                label = { Text("Nivel") }
            )
            FilterChip(
                selected = filterCategory != null,
                onClick = { vm.filterCategory.value = if (filterCategory == null) "Slang" else null },
                label = { Text("Categoría") }
            )
            FilterChip(
                selected = filterAccent != null,
                onClick = { vm.filterAccent.value = if (filterAccent == null) "US" else null },
                label = { Text("Acento") }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {
            items(searchResults) { phrase ->
                PhraseCard(phrase = phrase)
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun PhraseCard(phrase: ShadowPhrase) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = { }
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(phrase.text, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                phrase.translation,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = { }, label = { Text(phrase.cefrLevel) })
                AssistChip(onClick = { }, label = { Text(phrase.category) })
                AssistChip(onClick = { }, label = { Text(phrase.accent) })
            }
        }
    }
}

// ─── CONFIGURACIONES ───────────────────────────────────────────

@Composable
fun SettingsScreen(
    vm: SettingsViewModel = viewModel()
) {
    val currentAccent by vm.preferredAccent.collectAsState()
    val currentLevel by vm.currentLevel.collectAsState()
    val notificationsEnabled by vm.notificationsEnabled.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Configuración", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(24.dp))

        SettingSection(title = "Acento preferido") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = currentAccent == "US",
                    onClick = { vm.setAccent("US") },
                    label = { Text("Americano") }
                )
                FilterChip(
                    selected = currentAccent == "UK",
                    onClick = { vm.setAccent("UK") },
                    label = { Text("Británico") }
                )
            }
        }

        SettingSection(title = "Nivel actual") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("A1", "A2", "B1", "B2", "C1", "C2").forEach { level ->
                    FilterChip(
                        selected = currentLevel == level,
                        onClick = { vm.setLevel(level) },
                        label = { Text(level) }
                    )
                }
            }
        }

        SettingSection(title = "Recordatorios diarios") {
            Switch(
                checked = notificationsEnabled,
                onCheckedChange = { vm.setNotifications(it) }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedButton(
            onClick = { vm.exportProgress() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Exportar progreso")
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = { vm.resetProgress() },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error
            )
        ) {
            Text("Resetear progreso")
        }
    }
}

@Composable
fun SettingSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(title, style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))
        content()
        Spacer(modifier = Modifier.height(16.dp))
    }
}

// ─── NAVEGACIÓN PRINCIPAL ──────────────────────────────────────

@Composable
fun ShadowPhraseApp() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Home, "Inicio") },
                    label = { Text("Inicio") },
                    selected = false,
                    onClick = { navController.navigate("home") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.PlayArrow, "Practicar") },
                    label = { Text("Practicar") },
                    selected = false,
                    onClick = { navController.navigate("practice") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Search, "Buscar") },
                    label = { Text("Buscar") },
                    selected = false,
                    onClick = { navController.navigate("search") }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Person, "Progreso") },
                    label = { Text("Progreso") },
                    selected = false,
                    onClick = { navController.navigate("progress") }
                )
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("home") { /* HomeScreen() */ }
            composable("practice") { PracticeScreen() }
            composable("search") { SearchScreen() }
            composable("progress") { ProgressScreen() }
            composable("settings") { SettingsScreen() }
        }
    }
}