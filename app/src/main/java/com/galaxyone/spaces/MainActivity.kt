package com.galaxyone.spaces

import android.content.ClipData
import android.content.ClipboardManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

data class WorkspaceSpace(
    val id: String,
    val name: String,
    val flavor: String,
    val quotaMb: Int,
    val usedMb: Int
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                GalaxyOneSpacesScreen()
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
    var statusBanner by remember { mutableStateOf("Host ready - create or enter a workspace space.") }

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
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Galaxy One Spaces", style = MaterialTheme.typography.headlineSmall)
        Text(statusBanner, style = MaterialTheme.typography.bodyMedium)

        if (activeSpace != null) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Active Space: ${activeSpace.name}", style = MaterialTheme.typography.titleMedium)
                    Text("Flavor: ${activeSpace.flavor} - ${activeSpace.usedMb} / ${activeSpace.quotaMb} MB")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = {
                            spaces = spaces.map {
                                if (it.id == activeSpace.id) it.copy(usedMb = 0) else it
                            }
                            statusBanner = "Reset usage for ${activeSpace.name}."
                        }) {
                            Text("Reset Space")
                        }
                        OutlinedButton(onClick = {
                            copyDiagnostic(activeSpace)
                        }) {
                            Text("Copy Snapshot")
                        }
                    }
                    OutlinedButton(onClick = {
                        activeSpaceId = null
                        statusBanner = "Returned to Host view."
                    }) {
                        Text("Back to Host")
                    }
                }
            }
        } else {
            OutlinedTextField(
                value = spaceName,
                onValueChange = { spaceName = it },
                label = { Text("New space name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                flavors.forEach { flavor ->
                    FilterChip(
                        selected = selectedFlavor == flavor,
                        onClick = { selectedFlavor = flavor },
                        label = { Text(flavor) }
                    )
                }
            }

            OutlinedTextField(
                value = quotaInput,
                onValueChange = { quotaInput = it.filter { ch -> ch.isDigit() } },
                label = { Text("Quota (MB)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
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
                }) {
                    Text("Create Space")
                }
                OutlinedButton(onClick = { copyDiagnostic(null) }) {
                    Text("Copy Snapshot")
                }
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(spaces, key = { it.id }) { space ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(space.name, style = MaterialTheme.typography.titleMedium)
                                Text("${space.flavor} - ${space.usedMb}/${space.quotaMb} MB")
                            }
                            Button(onClick = {
                                activeSpaceId = space.id
                                statusBanner = "Entered ${space.name}."
                            }) {
                                Text("Enter")
                            }
                        }
                    }
                }
            }
        }
    }
}