package com.galaxyone.spaces

import android.content.ClipData
import android.content.ClipboardManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class WorkspaceSpace(
    val id: String,
    val name: String,
    val flavor: String,
    val quotaMb: Int,
    val usedMb: Int
)

private val OneUiBlue = Color(0xFF0381FE)
private val OneUiBgDark = Color(0xFF0B0D12)
private val OneUiCardDark = Color(0xFF161A22)
private val OneUiCardSoft = Color(0xFF1E2430)
private val OneUiSubtleText = Color(0xFF9AA4B8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = OneUiBlue,
                    onPrimary = Color.White,
                    background = OneUiBgDark,
                    onBackground = Color(0xFFF3F6FA),
                    surface = OneUiCardDark,
                    onSurface = Color(0xFFF3F6FA),
                    surfaceVariant = OneUiCardSoft,
                    onSurfaceVariant = OneUiSubtleText
                )
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    GalaxyOneSpacesScreen()
                }
            }
        }
    }
}

@Composable
fun GalaxyOneSpacesScreen() {
    val context = LocalContext.current
    val flavors = listOf("LineageOS", "ColorOS", "PixelOS", "Stock")

    var spaceName by remember { mutableStateOf("") }
    var selectedFlavor by remember { mutableStateOf(flavors.first()) }
    var quotaInput by remember { mutableStateOf("256") }
    var activeSpaceId by remember { mutableStateOf<String?>(null) }
    var statusBanner by remember { mutableStateOf("Host ready · Create or enter a workspace space.") }

    var spaces by remember {
        mutableStateOf(
            listOf(
                WorkspaceSpace("ws-1", "Daily Sandbox", "LineageOS", 512, 128),
                WorkspaceSpace("ws-2", "Media & UI Lab", "ColorOS", 256, 64)
            )
        )
    }

    val activeSpace = spaces.find { it.id == activeSpaceId }

    fun copyDiagnostic(space: WorkspaceSpace?) {
        val json = """
            {
              "app": "Galaxy One Android",
              "activeSpace": "${space?.name ?: "Host"}",
              "flavor": "${space?.flavor ?: "Host"}",
              "usedMb": ${space?.usedMb ?: 0},
              "quotaMb": ${space?.quotaMb ?: 0}
            }
        """.trimIndent()
        val clipboard = context.getSystemService(ClipboardManager::class.java)
        clipboard?.setPrimaryClip(ClipData.newPlainText("Galaxy One Diagnostic", json))
        statusBanner = "Copied diagnostic snapshot to clipboard."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // One UI-style spacious top header ("viewing area" offset)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 36.dp, bottom = 6.dp, start = 4.dp, end = 4.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = if (activeSpace != null) activeSpace.name else "Galaxy One",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = OneUiCardSoft
            ) {
                Text(
                    text = statusBanner,
                    style = MaterialTheme.typography.bodySmall,
                    color = OneUiSubtleText,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        if (activeSpace != null) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = activeSpace.flavor,
                                style = MaterialTheme.typography.labelLarge,
                                color = OneUiBlue
                            )
                            Text(
                                text = "${activeSpace.usedMb} / ${activeSpace.quotaMb} MB allocated",
                                style = MaterialTheme.typography.bodyMedium,
                                color = OneUiSubtleText
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .background(OneUiBlue, CircleShape)
                        )
                    }

                    val progress = if (activeSpace.quotaMb > 0) {
                        (activeSpace.usedMb.toFloat() / activeSpace.quotaMb.toFloat()).coerceIn(0f, 1f)
                    } else 0f

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp),
                        color = OneUiBlue,
                        trackColor = OneUiCardSoft
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                spaces = spaces.map {
                                    if (it.id == activeSpace.id) it.copy(usedMb = 0) else it
                                }
                                statusBanner = "Reset usage for ${activeSpace.name}."
                            },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = OneUiBlue),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Reset Space", fontWeight = FontWeight.Medium)
                        }
                        FilledTonalButton(
                            onClick = { copyDiagnostic(activeSpace) },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = OneUiCardSoft,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Copy Snapshot")
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            activeSpaceId = null
                            statusBanner = "Returned to Host view."
                        },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Back to Host")
                    }
                }
            }
        } else {
            // Grouped creation card with One UI rounded container styling
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "New Workspace",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    OutlinedTextField(
                        value = spaceName,
                        onValueChange = { spaceName = it },
                        label = { Text("Space name") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        flavors.forEach { flavor ->
                            val selected = selectedFlavor == flavor
                            FilterChip(
                                selected = selected,
                                onClick = { selectedFlavor = flavor },
                                label = { Text(flavor) },
                                shape = RoundedCornerShape(50),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = OneUiBlue,
                                    selectedLabelColor = Color.White,
                                    containerColor = OneUiCardSoft,
                                    labelColor = OneUiSubtleText
                                )
                            )
                        }
                    }

                    OutlinedTextField(
                        value = quotaInput,
                        onValueChange = { quotaInput = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Quota (MB)") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = {
                                val cleanName = spaceName.trim().ifEmpty { "$selectedFlavor Space" }
                                val quota = quotaInput.toIntOrNull()?.coerceAtLeast(32) ?: 256
                                val newSpace = WorkspaceSpace(
                                    id = "ws-${spaces.size + 1}-${System.currentTimeMillis() % 1000}",
                                    name = cleanName,
                                    flavor = selectedFlavor,
                                    quotaMb = quota,
                                    usedMb = 32
                                )
                                spaces = spaces + newSpace
                                spaceName = ""
                                statusBanner = "Created ${newSpace.name} (${newSpace.flavor})."
                            },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = OneUiBlue),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Create Space", fontWeight = FontWeight.Medium)
                        }

                        FilledTonalButton(
                            onClick = { copyDiagnostic(null) },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = OneUiCardSoft,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            Text("Snapshot")
                        }
                    }
                }
            }

            Text(
                text = "Spaces",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = OneUiSubtleText,
                modifier = Modifier.padding(start = 6.dp)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(spaces, key = { it.id }) { space ->
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = space.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${space.flavor} · ${space.usedMb}/${space.quotaMb} MB",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OneUiSubtleText
                                )
                            }
                            Button(
                                onClick = {
                                    activeSpaceId = space.id
                                    statusBanner = "Entered ${space.name}."
                                },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = OneUiCardSoft,
                                    contentColor = Color.White
                                )
                            ) {
                                Text("Enter")
                            }
                        }
                    }
                }
            }
        }
    }
}