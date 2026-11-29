package com.galaxyone.spaces

import android.content.ClipData
import android.content.ClipboardManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class WorkspaceSpace(
    val id: String,
    val name: String,
    val flavor: String,
    val quotaMb: Int,
    val usedMb: Int,
    val experimental: Boolean = true,
    val isSetUp: Boolean = false
)

private val PitchBlack = Color(0xFF000000)
private val CobaltBlue = Color(0xFF216AF0)
private val NavyBanner = Color(0xFF142038)
private val NavyCircle = Color(0xFF243B6B)
private val PillCharcoal = Color(0xFF2B2C2F)
private val MutedSlate = Color(0xFF9EA6B8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = CobaltBlue,
                    onPrimary = Color.White,
                    background = PitchBlack,
                    onBackground = Color.White,
                    surface = Color(0xFF121418),
                    onSurface = Color.White,
                    surfaceVariant = PillCharcoal,
                    onSurfaceVariant = MutedSlate
                )
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = PitchBlack
                ) {
                    GalaxyOneSpacesScreen()
                }
            }
        }
    }
}

private fun flavorGradient(flavor: String): Brush {
    return when (flavor) {
        "LineageOS" -> Brush.verticalGradient(
            colors = listOf(Color(0xFF0F3D3E), Color(0xFF16697A), Color(0xFF0B2528))
        )
        "PixelOS" -> Brush.verticalGradient(
            colors = listOf(Color(0xFF1D3557), Color(0xFF3A5A8C), Color(0xFF14213D))
        )
        "ColorOS" -> Brush.verticalGradient(
            colors = listOf(Color(0xFF2B2D42), Color(0xFF6A4C93), Color(0xFF1D1E2C))
        )
        else -> Brush.verticalGradient(
            colors = listOf(Color(0xFF1F2937), Color(0xFF374151), Color(0xFF111827))
        )
    }
}

@Composable
fun GalaxyOneSpacesScreen() {
    val context = LocalContext.current
    val flavors = listOf("LineageOS", "PixelOS", "ColorOS", "Stock")

    var activeSpaceId by remember { mutableStateOf<String?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var menuSpaceId by remember { mutableStateOf<String?>(null) }
    var statusNote by remember {
        mutableStateOf("LineageOS, PixelOS and ColorOS containers ready; quick reset and snapshot active")
    }

    var spaces by remember {
        mutableStateOf(
            listOf(
                WorkspaceSpace("ws-1", "LineageOS", "LineageOS", 512, 128, experimental = true, isSetUp = false),
                WorkspaceSpace("ws-2", "PixelOS", "PixelOS", 512, 96, experimental = false, isSetUp = true),
                WorkspaceSpace("ws-3", "ColorOS", "ColorOS", 256, 64, experimental = true, isSetUp = true)
            )
        )
    }

    val activeSpace = spaces.find { it.id == activeSpaceId }

    fun copyDiagnostic(space: WorkspaceSpace?) {
        val json = """
            {
              "app": "Galaxy One",
              "activeSpace": "${space?.name ?: "Host"}",
              "flavor": "${space?.flavor ?: "Host"}",
              "usedMb": ${space?.usedMb ?: 0},
              "quotaMb": ${space?.quotaMb ?: 0}
            }
        """.trimIndent()
        val clipboard = context.getSystemService(ClipboardManager::class.java)
        clipboard?.setPrimaryClip(ClipData.newPlainText("Galaxy One Diagnostic", json))
        statusNote = "Copied diagnostic snapshot JSON to clipboard."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PitchBlack)
            .verticalScroll(rememberScrollState())
            .padding(top = 40.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Top header bar matching OneOS
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(CobaltBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(12.dp)
                            .height(18.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .border(2.dp, Color.White, RoundedCornerShape(3.dp))
                    )
                }
                Text(
                    text = if (activeSpace != null) activeSpace.name else "Galaxy One",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = { showCreateDialog = true }) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "New Space",
                        tint = Color.White
                    )
                }
                IconButton(onClick = { copyDiagnostic(activeSpace) }) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Snapshot & Settings",
                        tint = Color.White
                    )
                }
            }
        }

        // Navy announcement / diagnostic banner card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = NavyBanner,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(NavyCircle),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        tint = Color(0xFF9AC2FF),
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Galaxy One 0.5.55 ready",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = statusNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MutedSlate,
                        lineHeight = 16.sp
                    )
                }

                Button(
                    onClick = { copyDiagnostic(activeSpace) },
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CobaltBlue,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = "Snapshot",
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // Active space quick-action bar when inside a space
        if (activeSpace != null) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF14171F),
                border = BorderStroke(1.dp, Color(0xFF232938)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Active: ${activeSpace.name} · ${activeSpace.usedMb}/${activeSpace.quotaMb} MB",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                spaces = spaces.map {
                                    if (it.id == activeSpace.id) it.copy(usedMb = 0, isSetUp = true) else it
                                }
                                statusNote = "Reset usage for ${activeSpace.name} to 0 MB."
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.buttonColors(containerColor = CobaltBlue),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Reset Space")
                        }
                        FilledTonalButton(
                            onClick = {
                                activeSpaceId = null
                                statusNote = "Returned to host space carousel."
                            },
                            shape = CircleShape,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = PillCharcoal,
                                contentColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Back to Host")
                        }
                    }
                }
            }
        }

        // Horizontal tall container carousel matching the OneOS cards
        LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(spaces, key = { it.id }) { space ->
                val isSelected = space.id == activeSpaceId
                Box(
                    modifier = Modifier
                        .width(268.dp)
                        .height(430.dp)
                        .clip(RoundedCornerShape(30.dp))
                        .background(flavorGradient(space.flavor))
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) Color(0xFF60A5FA) else Color.White.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(30.dp)
                        )
                        .padding(16.dp)
                ) {
                    // Top-left Experimental pill & top-right overflow button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF1F2126).copy(alpha = 0.88f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(6.dp)
                                        .height(12.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(Color.White)
                                )
                                Text(
                                    text = if (space.experimental) "Experimental" else "${space.usedMb} MB",
                                    color = Color.White,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Box {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF1F2126).copy(alpha = 0.78f))
                                    .clickable { menuSpaceId = space.id },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "Space options",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            DropdownMenu(
                                expanded = menuSpaceId == space.id,
                                onDismissRequest = { menuSpaceId = null }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Reset Space") },
                                    onClick = {
                                        spaces = spaces.map {
                                            if (it.id == space.id) it.copy(usedMb = 0) else it
                                        }
                                        statusNote = "Reset ${space.name} usage to 0 MB."
                                        menuSpaceId = null
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Copy Snapshot") },
                                    onClick = {
                                        copyDiagnostic(space)
                                        menuSpaceId = null
                                    }
                                )
                            }
                        }
                    }

                    // Center OS emblem & title
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(74.dp)
                                .clip(CircleShape)
                                .border(3.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .border(3.dp, Color.White, CircleShape)
                            )
                        }
                        Text(
                            text = space.name,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Bottom action pill ("Set up" / "Enter")
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF2A2B2E).copy(alpha = 0.94f),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(50.dp)
                            .clickable {
                                activeSpaceId = space.id
                                spaces = spaces.map {
                                    if (it.id == space.id) it.copy(isSetUp = true) else it
                                }
                                statusNote = "Entered ${space.name} (${space.flavor}) container."
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (isSelected) "Active" else if (space.isSetUp) "Enter" else "Set up",
                                color = Color.White,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var newName by remember { mutableStateOf("") }
        var newFlavor by remember { mutableStateOf(flavors.first()) }
        var newQuota by remember { mutableStateOf("256") }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = Color(0xFF14171F),
            title = { Text("Create Space", color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("Space name") },
                        singleLine = true
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        flavors.take(3).forEach { flavor ->
                            FilterChip(
                                selected = newFlavor == flavor,
                                onClick = { newFlavor = flavor },
                                label = { Text(flavor) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = newQuota,
                        onValueChange = { newQuota = it.filter { c -> c.isDigit() } },
                        label = { Text("Quota (MB)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val name = newName.trim().ifEmpty { newFlavor }
                        val quota = newQuota.toIntOrNull()?.coerceAtLeast(32) ?: 256
                        spaces = spaces + WorkspaceSpace(
                            id = "ws-${System.currentTimeMillis()}",
                            name = name,
                            flavor = newFlavor,
                            quotaMb = quota,
                            usedMb = 32,
                            experimental = true,
                            isSetUp = false
                        )
                        statusNote = "Created $name space container."
                        showCreateDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CobaltBlue)
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Cancel", color = MutedSlate)
                }
            }
        )
    }
}