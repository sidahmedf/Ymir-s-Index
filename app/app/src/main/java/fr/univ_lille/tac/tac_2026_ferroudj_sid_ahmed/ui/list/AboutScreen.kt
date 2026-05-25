package fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.ui.about

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.R
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.ui.list.CharacterListViewModel
@Composable
fun AboutScreen(
    viewModel: CharacterListViewModel
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Professional Grey for the "Destructive" button (Instead of Red)
    val darkGrey = Color(0xFF424242)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // --- 1. HEADER ---
        Spacer(modifier = Modifier.height(32.dp))

        // App Icon (Using the actual launcher icon resource)
        Surface(
            modifier = Modifier.size(80.dp), // Smaller, more elegant size
            shape = CircleShape,
            shadowElevation = 4.dp
        ) {
            // R.mipmap.ic_launcher is the standard Android app icon
            Image(
                // This automatically picks the right icon from your mipmap folders
                painter = painterResource(id = R.mipmap.ic_launcher_foreground),
                contentDescription = "App Logo",
                contentScale = ContentScale.Fit,
                // No padding needed usually for full icons, but 4.dp is safe
                modifier = Modifier.padding(4.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "The Ymir Index",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = "Version 1.0.0",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(32.dp))

        // --- 2. ABOUT INFO CARD ---
        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {


                }

                Spacer(modifier = Modifier.height(12.dp))

                // --- RICH TEXT WITH LINKS ---
                val annotatedString = buildAnnotatedString {
                    append("This is a Native Android app built with Kotlin & Jetpack Compose. It was developed as part of the ")

                    // Link 1: TAC Course
                    pushStringAnnotation(tag = "URL", annotation = "https://portail.fil.univ-lille.fr/portail/index.php?dipl=MInfo&sem=ES&ue=TAC&label=Programme")
                    withStyle(style = SpanStyle(color = MaterialTheme.colorScheme.primary, textDecoration = TextDecoration.Underline, fontWeight = FontWeight.Bold)) {
                        append("TAC Course")
                    }
                    pop()

                    append(" in the 1st Year Master's degree in Computer Science at Université de Lille. It uses the ")

                    // Link 2: API
                    pushStringAnnotation(tag = "URL", annotation = "https://www.attackontitanapi.com/")
                    withStyle(style = SpanStyle(color = MaterialTheme.colorScheme.primary, textDecoration = TextDecoration.Underline, fontWeight = FontWeight.Bold)) {
                        append("Attack on Titan API")
                    }
                    pop()

                    append(".")
                }

                // ClickableText allows us to detect clicks on specific words
                ClickableText(
                    text = annotatedString,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface // Ensure normal text is correct color
                    ),
                    onClick = { offset ->
                        // Check if the click offset matches one of our URL annotations
                        annotatedString.getStringAnnotations(tag = "URL", start = offset, end = offset)
                            .firstOrNull()?.let { annotation ->
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(annotation.item))
                                context.startActivity(intent)
                            }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // --- 3. DATA MANAGEMENT ---
        Text(
            text = "Data Management",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.Start)
        )
        Spacer(modifier = Modifier.height(8.dp))

        // Refresh Button
        OutlinedButton(
            onClick = { viewModel.retryFethchData() },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
        ) {
            Icon(Icons.Default.Refresh, null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Refresh Network Data")
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Reset Button
        Button(
            onClick = { viewModel.clearLocalDatabase() },
            colors = ButtonDefaults.buttonColors(
                containerColor = darkGrey,
                contentColor = Color.White
            ),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
        ) {
            Icon(Icons.Default.DeleteForever, null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Delete Local Data")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Resetting will clear the local cache and delete all local data",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}