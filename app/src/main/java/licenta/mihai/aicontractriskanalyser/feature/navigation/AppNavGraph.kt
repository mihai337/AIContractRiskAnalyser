package licenta.mihai.aicontractriskanalyser.feature.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import licenta.mihai.aicontractriskanalyser.core.AppContainer
import licenta.mihai.aicontractriskanalyser.domain.model.AuthState
import licenta.mihai.aicontractriskanalyser.feature.auth.AuthScreen
import licenta.mihai.aicontractriskanalyser.feature.auth.AuthViewModel
import licenta.mihai.aicontractriskanalyser.feature.common.SingleViewModelFactory
import licenta.mihai.aicontractriskanalyser.feature.contracts.ContractsScreen
import licenta.mihai.aicontractriskanalyser.feature.contracts.ContractsViewModel
import licenta.mihai.aicontractriskanalyser.feature.details.ContractDetailsScreen
import licenta.mihai.aicontractriskanalyser.feature.details.ContractDetailsViewModel
import licenta.mihai.aicontractriskanalyser.feature.rules.RulesScreen
import licenta.mihai.aicontractriskanalyser.feature.rules.RulesViewModel
import licenta.mihai.aicontractriskanalyser.feature.upload.UploadScreen
import licenta.mihai.aicontractriskanalyser.feature.upload.UploadViewModel

data class TopLevelDestination(
    val route: AppRoute,
    val label: String,
    val icon: ImageVector,
)

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun ContractRiskAnalyzerApp(
    appContainer: AppContainer,
    modifier: Modifier = Modifier,
) {
    val authViewModel: AuthViewModel = viewModel(
        key = "auth-root",
        factory = SingleViewModelFactory {
            AuthViewModel(
                observeAuthStateUseCase = appContainer.observeAuthStateUseCase,
                signInWithGoogleUseCase = appContainer.signInWithGoogleUseCase,
                signOutUseCase = appContainer.signOutUseCase,
            )
        }
    )
    val authState by authViewModel.authState.collectAsState()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination

    val isAuthenticated = authState is AuthState.SignedIn
    val isDetailsScreen = destination?.route?.startsWith("contract/") == true

    LaunchedEffect(isAuthenticated) {
        if (isAuthenticated) {
            navController.navigate(AppRoute.Upload.route) {
                popUpTo(AppRoute.Auth.route) { inclusive = true }
                launchSingleTop = true
            }
        } else {
            navController.navigate(AppRoute.Auth.route) {
                popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    val topLevelDestinations = listOf(
        TopLevelDestination(
            route = AppRoute.Upload,
            label = "Upload",
            icon = Icons.Outlined.UploadFile,
        ),
        TopLevelDestination(
            route = AppRoute.Contracts,
            label = "Contracts",
            icon = Icons.Outlined.Description,
        ),
        TopLevelDestination(
            route = AppRoute.Rules,
            label = "Rules",
            icon = Icons.Outlined.Tune,
        ),
    )

    Scaffold(
        modifier = modifier,
        topBar = {
            if (destination?.route != AppRoute.Auth.route) {
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            if (isDetailsScreen) "Contract Details" else "AI Contract Risk Analyzer"
                        )
                    },
                    actions = {
                        if (isAuthenticated) {
                            TextButton(onClick = { authViewModel.signOut() }) {
                                Text("Sign out")
                            }
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                )
            }
        },
        bottomBar = {
            if (isAuthenticated && !isDetailsScreen) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp,
                ) {
                    topLevelDestinations.forEach { destinationItem ->
                        val selected = destination?.hierarchy?.any { it.route == destinationItem.route.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(destinationItem.route.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = destinationItem.icon,
                                    contentDescription = destinationItem.label,
                                )
                            },
                            label = { Text(destinationItem.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.onSurface,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppRoute.Auth.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            composable(route = AppRoute.Auth.route) {
                AuthScreen(
                    viewModel = authViewModel,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            composable(route = AppRoute.Upload.route) {
                val uploadViewModel: UploadViewModel = viewModel(
                    factory = SingleViewModelFactory {
                        UploadViewModel(appContainer.uploadContractUseCase)
                    }
                )
                UploadScreen(
                    viewModel = uploadViewModel,
                    onContractUploaded = { contractId ->
                        navController.navigate(AppRoute.ContractDetails.create(contractId))
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }

            composable(route = AppRoute.Contracts.route) {
                val contractsViewModel: ContractsViewModel = viewModel(
                    factory = SingleViewModelFactory {
                        ContractsViewModel(
                            observeContractsUseCase = appContainer.observeContractsUseCase,
                            refreshContractsUseCase = appContainer.refreshContractsUseCase,
                            observeAuthStateUseCase = appContainer.observeAuthStateUseCase,
                        )
                    }
                )
                ContractsScreen(
                    viewModel = contractsViewModel,
                    onContractClick = { contractId ->
                        navController.navigate(AppRoute.ContractDetails.create(contractId))
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }

            composable(route = AppRoute.Rules.route) {
                val rulesViewModel: RulesViewModel = viewModel(
                    factory = SingleViewModelFactory {
                        RulesViewModel(
                            observeRulesUseCase = appContainer.observeRulesUseCase,
                            saveRuleUseCase = appContainer.saveRuleUseCase,
                            toggleRuleUseCase = appContainer.toggleRuleUseCase,
                        )
                    }
                )
                RulesScreen(
                    viewModel = rulesViewModel,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            composable(
                route = AppRoute.ContractDetails.route,
                arguments = listOf(
                    navArgument(AppRoute.ContractDetails.contractIdArg) {
                        type = NavType.StringType
                    }
                ),
            ) { entry ->
                val contractId = entry.arguments?.getString(AppRoute.ContractDetails.contractIdArg)
                    ?: return@composable
                val detailsViewModel: ContractDetailsViewModel = viewModel(
                    key = "details-$contractId",
                    factory = SingleViewModelFactory {
                        ContractDetailsViewModel(
                            contractId = contractId,
                            observeContractDetailsUseCase = appContainer.observeContractDetailsUseCase,
                            observeRulesUseCase = appContainer.observeRulesUseCase,
                            analyzeContractUseCase = appContainer.analyzeContractUseCase,
                            deleteContractUseCase = appContainer.deleteContractUseCase,
                            saveContractUseCase = appContainer.saveContractUseCase,
                        )
                    }
                )
                ContractDetailsScreen(
                    viewModel = detailsViewModel,
                    modifier = Modifier.fillMaxSize(),
                    onNavigateToContracts = {
                        val popped = navController.popBackStack(AppRoute.Contracts.route, inclusive = false)
                        if (!popped) {
                            navController.navigate(AppRoute.Contracts.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                )
            }
        }
    }
}
