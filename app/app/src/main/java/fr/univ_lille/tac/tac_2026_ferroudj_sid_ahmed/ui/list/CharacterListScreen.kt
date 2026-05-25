package fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.ui.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.domain.model.AoTCharacter
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment


import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.core.net.toUri
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.ui.common.EmptyStateMessage


import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
@OptIn(ExperimentalMaterial3Api::class)


@Composable
fun CharacterListScreen(
    viewModel: CharacterListViewModel,
    onCharacterClick: (Int) -> Unit
    )
    {
    val characters by viewModel.characters



        val searchText = viewModel.searchText.value
        val isLoading by viewModel.isLoading

        if (characters.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                // Si Chargement alors on affiche un indicateur de chargement
                if (isLoading) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                // Si pas de chargement , vérifier si recherche
                else if (searchText.isNotEmpty()) {
                    EmptyStateMessage(
                        title = "No Matches Found",
                        message = "We couldn't find any character matching \"$searchText\".\nTry a different name or spelling.",
                        icon = Icons.Default.SearchOff,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                // Si pas rercherche et pas de données alors c'est vide
                else {
                    EmptyStateMessage(
                        title = "No Characters Available",
                        message = "Check your internet connection or try to refresh.",
                        icon = Icons.Default.CloudOff,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        onRetry = { viewModel.retryFethchData() }
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(characters) { character ->
                    CharacterItem(
                        character = character,
                        onClick = { onCharacterClick(character.id) },
                        onFavoriteClick = { viewModel.toggleFavorite(character) }
                    )
                }
            }
        }


}

@Composable
fun CharacterItem(
    character: AoTCharacter,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    val context = LocalContext.current
    var isFavoriteTest by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (character.img != null) {
                AsyncImage(
                    model = character.img,
                    contentDescription = character.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No\nimage",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = character.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                val speciesText = when {
                    character.species.isNotEmpty() ->
                        character.species.joinToString(", ")
                    else -> "Species unknown"
                }

                val occupationText = if (character.occupation != "Unknown") {
                    " • ${character.occupation}"
                } else {
                    ""
                }

                Text(
                    text = speciesText + occupationText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp)
                )


                if (character.status != "") {
                    val statusColor = when (character.status.lowercase()) {
                        "alive" -> Color(0xFF4CAF50)
                        "deceased" -> Color(0xFFE53935)
                        else -> Color.Gray
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .background(statusColor)
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        Text(
                            text = character.status,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                IconButton(
                    onClick = { onFavoriteClick() }
                ) {
                    Icon(
                        imageVector = if (character.isFavorite) Icons.Filled.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (character.isFavorite) Color.Red else Color.Gray
                    )
                }

                IconButton(
                    onClick = {
                        val url =
                            "https://attackontitan.fandom.com/wiki/Special:Search?query=${character.name}"
                        val intent = Intent(Intent.ACTION_VIEW, url.toUri())
                        context.startActivity(intent)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Public,
                        contentDescription = "Wiki",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
