package fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.ui.list.CharacterListScreen
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.ui.list.CharacterGridScreen
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.ui.list.CharacterDetailScreen

import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.ui.theme.TAC_2026_Ferroudj_Sid_AhmedTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.Text
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.material.icons.filled.Info
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.BottomAppBar
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Face
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.runtime.getValue
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.ui.Alignment

import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.material.icons.filled.Menu
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.ui.list.CharacterListViewModel
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.ui.navigation.*
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.data.local.AppDatabase
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.data.repository.NetworkCharacterRepository
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.domain.usecase.GetCharactersUseCase
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.domain.usecase.GetCharacterByIdUseCase
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.ui.list.CharacterAdaptiveScreen
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.ui.list.CharacterDetailViewModel
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.ui.list.CharacterFavoritesScreen
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.graphics.Color

import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.ui.list.SortOrder
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.data.local.PreferencesManager
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.data.remote.ConnectivityStatus

import  fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.data.remote.NetworkConnectivityObserver
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.ui.about.AboutScreen
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.ui.common.EmptyStateMessage
import fr.univ_lille.tac.tac_2026_ferroudj_sid_ahmed.ui.common.OfflineBanner


class MainActivity : ComponentActivity() {

    private val database by lazy { AppDatabase.getDatabase(applicationContext) }
    private val repository by lazy { NetworkCharacterRepository(database.characterDao()) }
    private val getCharactersUseCase by lazy { GetCharactersUseCase(repository) }
    private val getCharacterByIdUseCase by lazy { GetCharacterByIdUseCase(repository) }

    // pour la persistance  des préférences de tri
    private val preferencesManager by lazy { PreferencesManager(applicationContext) }

    private val connectivityObserver by lazy { NetworkConnectivityObserver(applicationContext) }


    private val sharedViewModel: CharacterListViewModel by viewModels {
        CharacterListViewModel.Factory(repository, getCharactersUseCase,preferencesManager, connectivityObserver)
    } // La Factory permet de passer des paramètres pour injecter les dépendances.

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {

            var isSearchActive by remember { mutableStateOf(false) }

            val networkStatus by sharedViewModel.networkStatus.collectAsState()
            val isOffline = networkStatus == ConnectivityStatus.Lost || networkStatus == ConnectivityStatus.Unavailable

            val isLoading by sharedViewModel.isLoading
            val errorMessage by sharedViewModel.errorMessage
            val snackbarHostState = remember { SnackbarHostState() }

            LaunchedEffect(errorMessage) {
                errorMessage?.let { msg ->
                    snackbarHostState.showSnackbar(msg)
                    sharedViewModel.clearError()
                }
            }


            TAC_2026_Ferroudj_Sid_AhmedTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val context = LocalContext.current
                    val navController = rememberNavController()
                    val navBackStackEntry by navController.currentBackStackEntryAsState()
                    val currentRoute = navBackStackEntry?.destination?.route

                    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                    val scope = rememberCoroutineScope()

                    val screens = listOf(AppRoute.Home, AppRoute.Grid, AppRoute.Detail, AppRoute.Favorites, AppRoute.About)

                    //WRAPPER: va encapsuler le scaffold
                    ModalNavigationDrawer(
                        drawerState = drawerState,
                        drawerContent = {
                            ModalDrawerSheet {
                                Text("Anime App", modifier = Modifier.padding(16.dp))
                                HorizontalDivider()

                                // boucle pour Drawer
                                screens.forEach { screen ->
                                    NavigationDrawerItem(
                                        label = { Text(screen.label) },
                                        selected = if (screen is AppRoute.Detail) {
                                            currentRoute == AppRoute.Detail.route || currentRoute?.startsWith("detail/") == true
                                        } else {
                                            currentRoute == screen.route
                                        },
                                        onClick = {
                                            navigateToScreen(navController, screen)
                                            scope.launch { drawerState.close() }
                                        }
                                    )
                                }
                            }
                        }
                    ) {
                        // Scaffold
                        Scaffold(
                            modifier = Modifier.fillMaxSize(),
                            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                            topBar = {
                                Column {
                                TopAppBar(
                                    title = {
                                        if (isSearchActive) {
                                            // mode recherche
                                            TextField(
                                                value = sharedViewModel.searchText.value,
                                                onValueChange = {
                                                    sharedViewModel.onSearchTextChange(
                                                        it
                                                    )
                                                },
                                                placeholder = {
                                                    Text(
                                                        "Search name or alias",
                                                        style = MaterialTheme.typography.bodyLarge,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                                    )
                                                },
                                                textStyle = MaterialTheme.typography.bodyLarge,
                                                singleLine = true,
                                                colors = TextFieldDefaults.colors(
                                                    focusedContainerColor = Color.Transparent,
                                                    unfocusedContainerColor = Color.Transparent,
                                                    cursorColor = MaterialTheme.colorScheme.primary,
                                                    focusedIndicatorColor = Color.Transparent, // Removes underline
                                                    unfocusedIndicatorColor = Color.Transparent
                                                ),
                                                modifier = Modifier.fillMaxWidth(),

                                                        trailingIcon = {
                                                    if (sharedViewModel.searchText.value.isNotEmpty()) {
                                                        IconButton(onClick = { sharedViewModel.onSearchTextChange("") }) {
                                                            Icon(Icons.Default.Close, contentDescription = "Clear text")
                                                        }
                                                    }
                                                }
                                            )
                                        } else {
                                            // mode normal
                                            Text(
                                                text = "AoT Characters",
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                style = MaterialTheme.typography.titleLarge,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    },
                                    colors = TopAppBarDefaults.topAppBarColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        titleContentColor = MaterialTheme.colorScheme.primary,
                                    ),
                                    navigationIcon = {
                                        // Montrer le menu si pas de recherche
                                        if (isSearchActive) {
                                            IconButton(onClick = {
                                                isSearchActive = false
                                                sharedViewModel.onSearchTextChange("")
                                            }) {
                                                Icon(
                                                    Icons.Default.ArrowBack,
                                                    contentDescription = "Close Search"
                                                )
                                            }
                                        } else {
                                            IconButton(onClick = {
                                                scope.launch { drawerState.open() }
                                            }) {
                                                Icon(Icons.Filled.Menu, contentDescription = "Menu")
                                            }
                                        }
                                    },
                                    actions = {

                                        var showSortMenu by remember { mutableStateOf(false) }


                                        if (!isSearchActive) {
                                            IconButton(onClick = { showSortMenu = true }) {
                                                Icon(
                                                    Icons.Default.Sort,
                                                    contentDescription = "Sort"
                                                )
                                            }

                                            DropdownMenu(
                                                expanded = showSortMenu,
                                                onDismissRequest = { showSortMenu = false }
                                            ) {
                                                DropdownMenuItem(
                                                    text = { Text("Default (ID)") },
                                                    onClick = {
                                                        sharedViewModel.onSortOrderChange(SortOrder.DEFAULT)
                                                        showSortMenu = false
                                                    }
                                                )
                                                DropdownMenuItem(
                                                    text = { Text("Name (A-Z)") },
                                                    onClick = {
                                                        sharedViewModel.onSortOrderChange(SortOrder.NAME_ASC)
                                                        showSortMenu = false
                                                    }
                                                )
                                                DropdownMenuItem(
                                                    text = { Text("Name (Z-A)") },
                                                    onClick = {
                                                        sharedViewModel.onSortOrderChange(SortOrder.NAME_DESC)
                                                        showSortMenu = false
                                                    }
                                                )
                                            }
                                        }


                                        // Montrer ssi pas de recherche
                                        if (!isSearchActive) {
                                            IconButton(onClick = { isSearchActive = true }) {
                                                Icon(
                                                    Icons.Default.Search,
                                                    contentDescription = "Open Search"
                                                )
                                            }
                                        }
                                    }
                                )

                                    if (isLoading) {
                                        LinearProgressIndicator(
                                            modifier = Modifier.fillMaxWidth(),
                                            color = MaterialTheme.colorScheme.secondary,
                                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                                        )
                                    }


                                }
                            },
                            bottomBar = {
                                NavigationBar {
                                    screens.forEach { screen ->
                                        NavigationBarItem(
                                            icon = { Icon(screen.icon, contentDescription = screen.label) },
                                            label = { Text(screen.label) },
                                            selected = if (screen is AppRoute.Detail) {
                                                currentRoute == AppRoute.Detail.route || currentRoute?.startsWith("detail/") == true
                                            } else {
                                                currentRoute == screen.route
                                            },
                                            onClick = {
                                                navigateToScreen(navController, screen)
                                            }
                                        )

                                }
                                }
                            }
                        ) { innerPadding ->

                            Column(
                                modifier = Modifier
                                    .padding(innerPadding)
                                    .fillMaxSize()
                            ) {


                            if (isOffline) {OfflineBanner() }


                            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {

                                //navhost
                                NavHost(navController = navController, startDestination = AppRoute.Home.route) {
                                    composable(AppRoute.Home.route) {
                                        CharacterAdaptiveScreen(viewModel = sharedViewModel, onCharacterClick = { id->
                                            navController.navigate(AppRoute.Detail.buildRoute(id))
                                        })
                                    }
                                    composable(AppRoute.Grid.route) {
                                        CharacterGridScreen(viewModel = sharedViewModel, onCharacterClick = { id ->
                                            navController.navigate(AppRoute.Detail.buildRoute(id))
                                        })
                                    }
                                    composable(
                                        route = AppRoute.Detail.routeWithArg,
                                        arguments = listOf(navArgument("id") { type = NavType.IntType })
                                    ) { backStackEntry ->
                                        val id = backStackEntry.arguments?.getInt("id") ?: 0

                                        val detailFactory = CharacterDetailViewModel.Factory(getCharacterByIdUseCase, repository )
                                        val detailViewModel: CharacterDetailViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = detailFactory)

                                        CharacterDetailScreen(characterId = id, viewModel = detailViewModel)
                                    }
                                    composable(AppRoute.Detail.route) {
                                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            EmptyStateMessage(
                                                title = "No Selection",
                                                message = "Select a character from the list to view details.",
                                                icon = Icons.Default.Info,
                                                color = MaterialTheme.colorScheme.secondary
                                            )
                                        }
                                    }
                                    composable(AppRoute.Favorites.route) {
                                        CharacterFavoritesScreen(
                                            viewModel = sharedViewModel,
                                            onCharacterClick = { id -> navController.navigate(AppRoute.Detail.buildRoute(id)) }
                                        )
                                    }

                                    composable(AppRoute.About.route) {
                                        AboutScreen(viewModel = sharedViewModel)
                                    }


                                }

                            }
                            }
                        }
                    }
                }
            }
        }
    }
}