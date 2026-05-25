package fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.ui.list

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.domain.model.AoTCharacter
import androidx.compose.ui.platform.LocalConfiguration

import android.content.Intent
import android.net.Uri
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.ui.common.EmptyStateMessage

@Composable
fun CharacterGridScreen(
    viewModel: CharacterListViewModel,
    onCharacterClick: (Int) -> Unit
) {
    val characters by viewModel.characters
    val searchText = viewModel.searchText.value
    val isLoading by viewModel.isLoading



    if (characters.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            // Si chargement ( +pas de données) alors on affiche un indicateur de chargement
            if (isLoading) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary
                )
            }
            // Sinon si recherche (+ pas de données) alors on affiche un message
            else if (searchText.isNotEmpty()) {
                EmptyStateMessage(
                    title = "No Matches Found",
                    message = "We couldn't find any character matching \"$searchText\".\nTry a different name or spelling.",
                    icon = Icons.Default.SearchOff,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            // 3. Sinon si pas de recherche et pas de données alors c'est vide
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


            val configuration = LocalConfiguration.current
            val columnsCount =
                if (configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
                    4
                } else {
                    2
                }

            LazyVerticalGrid(
                columns = GridCells.Fixed(columnsCount),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(characters) { character ->
                    CharacterGridItem(
                        character = character,
                        onClick = { onCharacterClick(character.id) },
                        onFavoriteClick = { viewModel.toggleFavorite(character) }
                    )
                }
            }

        }

}

@Composable
fun CharacterGridItem(
    character: AoTCharacter,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit
) {
    val context = LocalContext.current
    var isFavoriteTest by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(3.dp)
    ) {
        Column {
            // IMAGE
            if (character.img != null) {
                AsyncImage(
                    model = character.img,
                    contentDescription = character.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                )
            } else {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No image",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }


            Column(
                modifier = Modifier
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Text(
                    text = character.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                val subtitle = when {
                    character.occupation != "Unknown" -> character.occupation
                    character.status != "Unknown" -> "Status: ${character.status}"
                    else -> ""
                }

                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp, bottom = 4.dp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onFavoriteClick() }
                    ) {
                        Icon(
                            imageVector = if (character.isFavorite) Icons.Filled.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (character.isFavorite) Color.Red else Color.Gray,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            val url =
                                "https://attackontitan.fandom.com/wiki/Special:Search?query=${character.name}"
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                            context.startActivity(intent)
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Public,
                            contentDescription = "Wiki",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}