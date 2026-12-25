package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.BrassActionButton
import com.example.ui.components.ResourcePill
import com.example.ui.theme.BrassBright
import com.example.ui.theme.BrassGold
import com.example.ui.theme.InkEspresso
import com.example.ui.theme.MossEmerald
import com.example.ui.theme.ParchmentLight
import com.example.ui.theme.ParchmentMid
import kotlin.math.sin

@Composable
fun TitleScreen(
    totalStars: Int,
    highestLevel: Int,
    onPlayCampaign: () -> Unit,
    onOpenMap: () -> Unit,
    onOpenHeroes: () -> Unit,
    onOpenSkills: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_title_backdrop) else null
    var animTime by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        var last = 0L
        while (true) {
            withFrameNanos { now ->
                if (last != 0L) animTime += ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
                last = now
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(InkEspresso)) {
        // Full-bleed hand-painted storybook citadel backdrop
        AsyncImage(
            model = R.drawable.img_title_backdrop,
            contentDescription = "Bastion Vale citadel overlooking the five realms",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle atmospheric gradient scrim for crisp title & button legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color(0x5518100A),
                        0.45f to Color(0x2218100A),
                        1f to Color(0xCC18100A)
                    )
                )
        )

        // Floating golden dust motes
        Canvas(modifier = Modifier.fillMaxSize()) {
            for (i in 0 until 18) {
                val x = ((i * 197.3f + animTime * (12f + i % 5 * 4f)) % size.width)
                val y = ((i * 113.7f + sin(animTime * 0.7f + i) * 32f + size.height) % size.height)
                val r = 2.5f + (i % 3) * 1.4f
                val alpha = 0.25f + (sin(animTime * 1.8f + i * 1.1f) * 0.2f + 0.2f)
                drawCircle(Color(0xFFFFE58A).copy(alpha = alpha), r, Offset(x, y))
            }
        }

        // Safe-area HUD chrome
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 14.dp)
        ) {
            // Top bar: Star counter & Settings
            Row(
                modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                ResourcePill(
                    icon = Icons.Filled.Star,
                    text = "$totalStars / 330",
                    iconTint = BrassBright
                )
                Surface(
                    shape = androidx.compose.foundation.shape.CircleShape,
                    color = InkEspresso.copy(alpha = 0.78f),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, BrassGold)
                ) {
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("title_settings_button")
                    ) {
                        Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = ParchmentLight, modifier = Modifier.size(22.dp))
                    }
                }
            }

            // Title crest & actions anchored gracefully in lower center
            Column(
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "BASTION VALE",
                    style = MaterialTheme.typography.displayLarge.copy(
                        shadow = Shadow(color = Color(0xE6140C06), offset = Offset(0f, 5f), blurRadius = 12f)
                    ),
                    color = ParchmentLight
                )
                Text(
                    text = "110 LEVELS  •  FIVE REALMS  •  ONE STAND",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = BrassBright
                )
                Spacer(Modifier.height(18.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    BrassActionButton(
                        label = "PLAY LVL $highestLevel",
                        icon = Icons.Filled.PlayArrow,
                        accentColor = MossEmerald,
                        testTag = "title_play_button",
                        onClick = onPlayCampaign
                    )
                    BrassActionButton(
                        label = "WORLD MAP",
                        icon = Icons.Filled.Map,
                        accentColor = Color(0xFF9C6C22),
                        testTag = "title_map_button",
                        onClick = onOpenMap
                    )
                }

                Spacer(Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    BrassActionButton(
                        label = "HEROES",
                        icon = Icons.Filled.Shield,
                        accentColor = Color(0xFF7D342D),
                        testTag = "title_heroes_button",
                        onClick = onOpenHeroes
                    )
                    BrassActionButton(
                        label = "SKILLS",
                        icon = Icons.Filled.AutoAwesome,
                        accentColor = Color(0xFF2D598A),
                        testTag = "title_skills_button",
                        onClick = onOpenSkills
                    )
                }
            }

            // Subtle biome progress chip bottom-left
            Text(
                text = "Emerald • Wastes • Frost • Fungal • Sanctum",
                style = MaterialTheme.typography.labelMedium,
                color = ParchmentMid.copy(alpha = 0.72f),
                modifier = Modifier.align(Alignment.BottomStart)
            )
        }
    }
}
