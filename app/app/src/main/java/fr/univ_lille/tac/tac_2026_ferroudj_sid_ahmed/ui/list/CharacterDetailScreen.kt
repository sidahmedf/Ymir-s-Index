package fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.ui.list

import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.domain.model.AoTCharacter

@Composable
fun CharacterDetailScreen(
    characterId: Int,
    viewModel: CharacterDetailViewModel
) {
    LaunchedEffect(characterId) {
        viewModel.loadCharacterDetail(characterId)
    }

    val character by viewModel.character

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        if (character == null) {
            CircularProgressIndicator()
        } else {
            // Décider
            val configuration = LocalConfiguration.current
            if (configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
                // Grille
                LandscapeDetailContent(character!!, viewModel)
            } else {
                // Liste
                PortraitDetailContent(character!!, viewModel)
            }
        }
    }
}


@Composable
private fun PortraitDetailContent(
    character: AoTCharacter,
    viewModel: CharacterDetailViewModel
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {

        HeroSection(
            character = character,
            onFavoriteClick = { viewModel.toggleFavorite() },
            modifier = Modifier
                .fillMaxWidth()
                .height(350.dp)
        )

        InfoSection(character = character)
    }
}

@Composable
private fun LandscapeDetailContent(
    character: AoTCharacter,
    viewModel: CharacterDetailViewModel
) {
    Row(modifier = Modifier.fillMaxSize()) {

        HeroSection(
            character = character,
            onFavoriteClick = { viewModel.toggleFavorite() },
            modifier = Modifier
                .weight(0.4f)
                .fillMaxHeight()
        )

        Column(
            modifier = Modifier
                .weight(0.6f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
        ) {
            InfoSection(character = character)
        }
    }
}

@Composable
fun HeroSection(
    character: AoTCharacter,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        AsyncImage(
            model = character.img,
            contentDescription = character.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f)),
                        startY = 100f
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(20.dp)
                .padding(end = 80.dp)
        ) {
            Text(
                text = character.name,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            StatusChip(status = character.status)
        }

        FloatingActionButton(
            onClick = onFavoriteClick,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(
                imageVector = if (character.isFavorite) Icons.Filled.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = "Toggle Favorite",
                tint = if (character.isFavorite) Color(0xFFFF5252) else MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InfoSection(character: AoTCharacter) {
    val context = LocalContext.current

    Column(modifier = Modifier.padding(24.dp)) {

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "Check out ${character.name} on Ymir's Index! ⚔️")
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share"))
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Share, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Share")
            }

            Button(
                onClick = {
                    val url = "https://attackontitan.fandom.com/wiki/Special:Search?query=${character.name}"
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    context.startActivity(intent)
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Default.Public, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Wiki")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (character.roles.isNotEmpty()) {
            SectionHeader(title = "Roles", icon = Icons.Default.FlashOn)
            FlowRow(
                modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                character.roles.forEach { role ->
                    Surface(
                        color = Color(0xFFFFC107).copy(alpha = 0.15f),
                        contentColor = Color(0xFFBF8000),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFC107).copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = role,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Profile
        SectionHeader(title = "Profile", icon = Icons.Default.Person)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                InfoRow(icon = Icons.Default.Face, label = "Gender", value = character.gender)
                DividerSpacer()
                InfoRow(icon = Icons.Default.Fingerprint, label = "Species", value = listOrUnknown(character.species))
                DividerSpacer()
                InfoRow(icon = Icons.Outlined.Work, label = "Occupation", value = character.occupation)
                DividerSpacer()
                InfoRow(icon = Icons.Outlined.Straighten, label = "Height", value = character.height)
                DividerSpacer()
                InfoRow(icon = Icons.Default.Cake, label = "Age", value = character.age)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Origins
        SectionHeader(title = "Background", icon = Icons.Outlined.Place)
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                InfoRow(icon = Icons.Default.Home, label = "Birthplace", value = character.birthplace)
                DividerSpacer()
                InfoRow(icon = Icons.Default.LocationCity, label = "Residence", value = character.residence)
            }
        }

        // Aliases
        if (character.alias.isNotEmpty()) {
            Spacer(modifier = Modifier.height(24.dp))
            SectionHeader(title = "Aliases", icon = Icons.Default.Label)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                character.alias.forEach { alias ->
                    SuggestionChip(
                        onClick = { },
                        label = { Text(alias) },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(48.dp))
    }
}


@Composable
fun DividerSpacer() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 8.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
    )
}

@Composable
fun SectionHeader(title: String, icon: ImageVector) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(bottom = 12.dp)
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun InfoRow(icon: ImageVector, label: String, value: String) {
    val displayValue = if (value.isBlank() || value == "Unknown") "Unknown" else value
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp).padding(top = 2.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = displayValue,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun StatusChip(status: String) {
    val (color, text) = when (status.lowercase()) {
        "alive" -> Color(0xFF4CAF50) to "ALIVE"
        "deceased" -> Color(0xFFE53935) to "DECEASED"
        else -> Color.Gray to "UNKNOWN"
    }
    Surface(color = color, shape = RoundedCornerShape(4.dp)) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

//
private fun listOrUnknown(list: List<String>): String =
    if (list.isEmpty()) "Unknown" else list.joinToString(", ")