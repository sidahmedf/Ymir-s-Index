package fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.ui.list

import android.graphics.drawable.Icon
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.ui.platform.LocalContext
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.ui.common.EmptyStateMessage
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import android.content.res.Configuration


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterFavoritesScreen(
    viewModel: CharacterListViewModel,
    onCharacterClick: (Int) -> Unit
) {
    val favorites by viewModel.favoriteCharacters
    val context = LocalContext.current
    val searchText = viewModel.searchText.value

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE


    var showBottomSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()


    // export
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        uri?.let { viewModel.exportFavorites(it, context.contentResolver) }
        showBottomSheet = false
    }

    // import
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { viewModel.importFavorites(it, context.contentResolver) }
        showBottomSheet = false
    }

    Column(modifier = Modifier.fillMaxSize()) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "My Favorites (${favorites.size})",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )

            IconButton(onClick = { showBottomSheet = true }) {
                Icon(
                    imageVector = Icons.Default.CloudSync,
                    contentDescription = "Backup Options",
                    tint = MaterialTheme.colorScheme.primary
                )
            }

        }



        if (favorites.isEmpty()) {


            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (searchText.isNotEmpty()) {

                    EmptyStateMessage(
                        title = "No Matches Found",
                        message = "None of your favorites match \"$searchText\".",
                        icon = Icons.Default.SearchOff,
                        color = MaterialTheme.colorScheme.secondary
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        EmptyStateMessage(
                            title = "No Favorites Yet",
                            message = "Mark characters as favorites to see them here.",
                            icon = Icons.Default.FavoriteBorder,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }

        } else {

            if (!isLandscape) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(favorites) { character ->

                        CharacterItem(
                            character = character,
                            onClick = { onCharacterClick(character.id) },
                            onFavoriteClick = { viewModel.toggleFavorite(character) }
                        )
                    }
                }

            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    contentPadding = PaddingValues(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(favorites) { character ->

                        CharacterGridItem(
                            character = character,
                            onClick = { onCharacterClick(character.id) },
                            onFavoriteClick = { viewModel.toggleFavorite(character) }
                        )
                    }

                }
            }
        }
    }

    if (showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            sheetState = sheetState
        ) {
            // Sheet Content
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 48.dp)
            ) {
                Text(
                    text = "Backup & Restore",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
                )

                HorizontalDivider()

                // Export
                BottomSheetOption(
                    icon = Icons.Default.Upload,
                    title = "Export Favorites",
                    subtitle = "Save your list to a JSON file",
                    onClick = {
                        exportLauncher.launch("my_titans_backup.json")

                    }
                )

                // Import
                BottomSheetOption(
                    icon = Icons.Default.Download,
                    title = "Import Favorites",
                    subtitle = "Restore from a previous backup",
                    onClick = {
                        importLauncher.launch(arrayOf("application/json"))
                    }
                )
            }
        }
    }


}


// Composable Helper
@Composable
fun BottomSheetOption(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.secondary,
            modifier = Modifier.size(28.dp)
        )

        Spacer(modifier = Modifier.width(24.dp))

        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
//