package licenta.mihai.aicontractriskanalyser.feature.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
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
)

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
                signInUseCase = appContainer.signInUseCase,
                signUpUseCase = appContainer.signUpUseCase,
                signOutUseCase = appContainer.signOutUseCase,
            )
        }
    )
    val authState by authViewModel.authState.collectAsState()

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination

    val isAuthenticated = authState is AuthState.SignedIn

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
        ),
        TopLevelDestination(
            route = AppRoute.Contracts,
            label = "Contracts",
        ),
        TopLevelDestination(
            route = AppRoute.Rules,
            label = "Rules",
        ),
    )

    Scaffold(
        modifier = modifier,
        topBar = {
            if (isAuthenticated && destination?.route != AppRoute.Auth.route) {
                OutlinedButton(onClick = { authViewModel.signOut() }) {
                    Text("Sign out")
                }
            }
        },
        bottomBar = {
            val isDetailsScreen = destination?.route?.startsWith("contract/") == true
            if (isAuthenticated && !isDetailsScreen) {
                NavigationBar {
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
                            icon = { Text(destinationItem.label.take(1)) },
                            label = { Text(destinationItem.label) },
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
                        UploadViewModel(appContainer.analyzeContractUseCase)
                    }
                )
                UploadScreen(
                    viewModel = uploadViewModel,
                    onContractAnalyzed = { contractId ->
                        navController.navigate(AppRoute.ContractDetails.create(contractId))
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }

            composable(route = AppRoute.Contracts.route) {
                val contractsViewModel: ContractsViewModel = viewModel(
                    factory = SingleViewModelFactory {
                        ContractsViewModel(appContainer.observeContractsUseCase)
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
                        )
                    }
                )
                ContractDetailsScreen(
                    viewModel = detailsViewModel,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}


