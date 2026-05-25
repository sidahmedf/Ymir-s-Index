package fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.ui.list

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration

@Composable
fun CharacterAdaptiveScreen(
    viewModel: CharacterListViewModel,
    onCharacterClick: (Int) -> Unit
) {
    // Vérifier l'orientation
    val configuration = LocalConfiguration.current

    // 2. Decider: Liste ou Grille?
    if (configuration.orientation == Configuration.ORIENTATION_LANDSCAPE) {
        CharacterGridScreen(
            viewModel = viewModel,
            onCharacterClick = onCharacterClick
        )
    } else {
        CharacterListScreen(
            viewModel = viewModel,
            onCharacterClick = onCharacterClick
        )
    }
}