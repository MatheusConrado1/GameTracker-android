package com.example.gametracker.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.text.HtmlCompat
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.gametracker.domain.model.Game
import com.example.gametracker.domain.model.GameStatus
import com.example.gametracker.domain.repository.GameRepository
import com.example.gametracker.ui.components.AddPostDialog
import com.example.gametracker.ui.components.EditGameDialog
import com.example.gametracker.ui.components.TimelineItem
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameDetailScreen(
    gameId: Long,
    repository: GameRepository = koinInject(),
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()

    var showEditDialog by remember { mutableStateOf(false) }
    var showAddPostDialog by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    var remoteGame by remember { mutableStateOf<Game?>(null) }
    LaunchedEffect(gameId) {
        remoteGame = repository.getGameDetailsRemote(gameId).getOrNull()
    }

    val localGame by repository.getGameByIdLocal(gameId).collectAsState(initial = null)
    val gamePosts by repository.getGamePosts(gameId).collectAsState(initial = emptyList())

    val gameDisplay = localGame ?: remoteGame
    val isAddedToLibrary = localGame != null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.4f), CircleShape)
                    ) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    if (isAddedToLibrary) {
                        IconButton(
                            onClick = { showDeleteConfirmDialog = true },
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .background(Color.Black.copy(alpha = 0.4f), CircleShape)
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = null,
                                tint = Color.Red
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { paddingValues ->
        if (gameDisplay != null) {
            val currentGame = gameDisplay!!

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                Box(modifier = Modifier.height(300.dp).fillMaxWidth()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(currentGame.coverUrl)
                            .crossfade(true)
                            .addHeader("User-Agent", "Mozilla/5.0")
                            .build(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.8f)
                                    ),
                                    startY = 300f
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = currentGame.title,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = currentGame.releaseDate ?: "Data desconhecida",
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }

                Column(modifier = Modifier.padding(16.dp)) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isAddedToLibrary) {
                            val statusColor = when (currentGame.status) {
                                GameStatus.PLAYING -> MaterialTheme.colorScheme.primary
                                GameStatus.COMPLETED -> Color(0xFF4CAF50)
                                GameStatus.DROPPED -> Color.Red
                                else -> MaterialTheme.colorScheme.secondary
                            }

                            var showStatusMenu by remember { mutableStateOf(false) }
                            Box {
                                AssistChip(
                                    onClick = { showStatusMenu = true },
                                    label = { Text(currentGame.status.name) },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Default.Info,
                                            contentDescription = null,
                                            tint = statusColor
                                        )
                                    },
                                    trailingIcon = {
                                        Icon(
                                            Icons.Default.ArrowDropDown,
                                            contentDescription = null,
                                            tint = statusColor
                                        )
                                    }
                                )
                                DropdownMenu(
                                    expanded = showStatusMenu,
                                    onDismissRequest = { showStatusMenu = false }
                                ) {
                                    GameStatus.values().forEach { statusOption ->
                                        DropdownMenuItem(
                                            text = { Text(statusOption.name) },
                                            onClick = {
                                                scope.launch {
                                                    repository.updateGameStatus(
                                                        currentGame.id,
                                                        statusOption
                                                    )
                                                    showStatusMenu = false
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        } else {
                            Text(
                                "Não está na sua lista",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }

                        if (currentGame.metacritic != null) {
                            MetacriticBadge(score = currentGame.metacritic)
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        InfoItem(
                            Icons.Default.DateRange,
                            "${currentGame.averagePlaytime ?: "?"} h",
                            "Tempo"
                        )
                        InfoItem(
                            Icons.Default.Star,
                            "${currentGame.userRating ?: "-"} / 5",
                            "Sua Nota"
                        )
                        InfoItem(
                            Icons.Default.DateRange,
                            currentGame.releaseDate?.take(4) ?: "N/A",
                            "Ano"
                        )
                    }

                    HorizontalDivider(Modifier.padding(vertical = 16.dp))
                    Text(
                        "Gêneros",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(currentGame.genres) { genre ->
                            SuggestionChip(onClick = {}, label = { Text(genre) })
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Plataformas",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(currentGame.platforms) { platform ->
                            FilterChip(selected = true, onClick = {}, label = { Text(platform) })
                        }
                    }

                    HorizontalDivider(Modifier.padding(vertical = 16.dp))
                    Text(
                        "Sobre o Jogo",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(8.dp))

                    val rawDescription = currentGame.description ?: "Sem descrição disponível."
                    val formattedDescription = remember(rawDescription) {
                        HtmlCompat.fromHtml(rawDescription, HtmlCompat.FROM_HTML_MODE_COMPACT)
                            .toString()
                    }

                    var isDescriptionExpanded by remember(isAddedToLibrary) { mutableStateOf(!isAddedToLibrary) }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize()
                    ) {
                        Text(
                            text = formattedDescription,
                            style = MaterialTheme.typography.bodyMedium,
                            lineHeight = 24.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                            maxLines = if (isDescriptionExpanded) Int.MAX_VALUE else 4,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (isAddedToLibrary) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isDescriptionExpanded) "Ler menos" else "Ler mais...",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clickable { isDescriptionExpanded = !isDescriptionExpanded }
                                    .padding(vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                    if (isAddedToLibrary && !currentGame.notes.isNullOrEmpty()) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Default.Edit,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text("Suas Anotações", fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(currentGame.notes, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        Spacer(Modifier.height(24.dp))
                    }

                    Button(
                        onClick = {
                            scope.launch {
                                if (!isAddedToLibrary) {
                                    repository.saveGameToLibrary(currentGame.copy(status = GameStatus.BACKLOG))
                                } else {
                                    showEditDialog = true
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isAddedToLibrary) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(
                            if (isAddedToLibrary) Icons.Default.Edit else Icons.Default.Add,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(if (isAddedToLibrary) "Avaliar / Editar" else "Adicionar à Minha Lista")
                    }

                    if (isAddedToLibrary) {
                        if (currentGame.addedAt > 0) {
                            val date = Date(currentGame.addedAt)
                            val format = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                            Text(
                                text = "Adicionado em: ${format.format(date)}",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.align(Alignment.CenterHorizontally)
                                    .padding(top = 8.dp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        HorizontalDivider(Modifier.padding(vertical = 24.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Sua Jornada",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(onClick = { showAddPostDialog = true }) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text("Nova Memória")
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        if (gamePosts.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                                    .background(
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        Icons.Default.Face,
                                        contentDescription = null,
                                        tint = Color.Gray,
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    Text("Nenhuma memória ainda.", color = Color.Gray)
                                    Text(
                                        "Tire prints e salve seu progresso!",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.Gray
                                    )
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                gamePosts.forEach { post ->
                                    TimelineItem(
                                        post = post,
                                        onDelete = {
                                            scope.launch {
                                                repository.deleteGamePost(post)
                                            }
                                        }
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(64.dp))
                    }
                }
            }
        } else {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
    }

    if (showEditDialog && gameDisplay != null) {
        EditGameDialog(
            currentRating = gameDisplay.userRating,
            currentNotes = gameDisplay.notes,
            onDismiss = { showEditDialog = false },
            onSave = { newRating, newNotes ->
                scope.launch {
                    repository.updateReview(
                        gameId = gameDisplay.id,
                        rating = newRating,
                        notes = newNotes
                    )
                    showEditDialog = false
                }
            }
        )
    }

    if (showAddPostDialog && gameDisplay != null) {
        AddPostDialog(
            onDismiss = { showAddPostDialog = false },
            onSave = { uri, caption ->
                scope.launch {
                    repository.addGamePost(
                        gameId = gameDisplay.id,
                        imageUri = uri.toString(),
                        caption = caption
                    )
                    showAddPostDialog = false
                }
            }
        )
    }

    if (showDeleteConfirmDialog && gameDisplay != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text("Excluir Jogo?") },
            text = { Text("Tem certeza que deseja remover este jogo e todas as suas memórias da sua biblioteca?") },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            repository.deleteGame(gameDisplay.id)
                            showDeleteConfirmDialog = false
                            onBack()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("Excluir")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun InfoItem(icon: ImageVector, value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(4.dp))
        Text(
            value,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.bodyLarge
        )
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun MetacriticBadge(score: Int) {
    val color = when {
        score >= 75 -> Color(0xFF66CC33)
        score >= 50 -> Color(0xFFFFCC33)
        else -> Color(0xFFFF0000)
    }

    Surface(
        color = color,
        shape = RoundedCornerShape(4.dp),
        modifier = Modifier.size(width = 32.dp, height = 32.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = score.toString(),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}