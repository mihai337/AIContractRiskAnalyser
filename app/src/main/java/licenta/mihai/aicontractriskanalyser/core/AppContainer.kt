package licenta.mihai.aicontractriskanalyser.core

import android.content.Context
import com.google.firebase.FirebaseApp
import kotlinx.serialization.json.Json
import licenta.mihai.aicontractriskanalyser.data.analysis.BackendPdfTextExtractor
import licenta.mihai.aicontractriskanalyser.data.analysis.AndroidPdfTextExtractor
import licenta.mihai.aicontractriskanalyser.data.analysis.BaselineMissingClauseDetector
import licenta.mihai.aicontractriskanalyser.data.analysis.BaselineRuleEngine
import licenta.mihai.aicontractriskanalyser.data.analysis.BaselineSuggestionGenerator
import licenta.mihai.aicontractriskanalyser.data.analysis.KeywordClauseDetector
import licenta.mihai.aicontractriskanalyser.data.analysis.WeightedRiskScorer
import licenta.mihai.aicontractriskanalyser.data.auth.FirebaseAuthRepository
import licenta.mihai.aicontractriskanalyser.data.auth.NoOpAuthRepository
import licenta.mihai.aicontractriskanalyser.data.remote.BackendConfig
import licenta.mihai.aicontractriskanalyser.data.remote.FirebaseAuthTokenInterceptor
import licenta.mihai.aicontractriskanalyser.data.remote.HttpBackendApi
import licenta.mihai.aicontractriskanalyser.data.repository.BackendContractRepository
import licenta.mihai.aicontractriskanalyser.data.repository.BackendRuleRepository
import licenta.mihai.aicontractriskanalyser.data.repository.InMemoryContractRepository
import licenta.mihai.aicontractriskanalyser.data.repository.InMemoryRuleRepository
import licenta.mihai.aicontractriskanalyser.domain.repository.AuthRepository
import licenta.mihai.aicontractriskanalyser.domain.repository.ContractRepository
import licenta.mihai.aicontractriskanalyser.domain.repository.RuleRepository
import licenta.mihai.aicontractriskanalyser.domain.usecase.AnalyzeContractUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.ObserveContractDetailsUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.ObserveContractsUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.ObserveRulesUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.ObserveAuthStateUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.SaveRuleUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.SignInWithGoogleUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.SignOutUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.ToggleRuleUseCase
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor

class AppContainer private constructor(context: Context) {
    private val appContext = context.applicationContext
    private val hasFirebaseConfig: Boolean = runCatching {
        FirebaseApp.initializeApp(appContext)
        FirebaseApp.getApps(appContext).isNotEmpty()
    }.getOrDefault(false)

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
    }

    private val authRepository: AuthRepository = if (hasFirebaseConfig) {
        FirebaseAuthRepository()
    } else {
        NoOpAuthRepository()
    }

    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(FirebaseAuthTokenInterceptor(authRepository))
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = if (BackendConfig.HTTP_LOGGING_ENABLED) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        })
        .build()

    private val backendApi = HttpBackendApi(
        okHttpClient = httpClient,
        json = json,
    )


    private val localContractRepository = InMemoryContractRepository()
    private val localRuleRepository = InMemoryRuleRepository()

    private val contractRepository: ContractRepository = BackendContractRepository(
        backendApi = backendApi,
        authRepository = authRepository,
        cacheRepository = localContractRepository,
    )
    private val ruleRepository: RuleRepository = BackendRuleRepository(
        backendApi = backendApi,
        authRepository = authRepository,
        cacheRepository = localRuleRepository,
    )

    private val localPdfTextExtractor = AndroidPdfTextExtractor(appContext.contentResolver)
    private val pdfTextExtractor = BackendPdfTextExtractor(
        contentResolver = appContext.contentResolver,
        backendApi = backendApi,
        authRepository = authRepository,
        fallbackExtractor = localPdfTextExtractor,
    )

    val analyzeContractUseCase = AnalyzeContractUseCase(
        contractRepository = contractRepository,
        ruleRepository = ruleRepository,
        pdfTextExtractor = pdfTextExtractor,
        clauseDetector = KeywordClauseDetector(),
        missingClauseDetector = BaselineMissingClauseDetector(),
        riskScorer = WeightedRiskScorer(),
        suggestionGenerator = BaselineSuggestionGenerator(),
        ruleEngine = BaselineRuleEngine(),
    )

    val observeAuthStateUseCase = ObserveAuthStateUseCase(authRepository)
    val signInWithGoogleUseCase = SignInWithGoogleUseCase(authRepository)
    val signOutUseCase = SignOutUseCase(authRepository)

    val observeContractsUseCase = ObserveContractsUseCase(contractRepository)
    val observeContractDetailsUseCase = ObserveContractDetailsUseCase(contractRepository)
    val observeRulesUseCase = ObserveRulesUseCase(ruleRepository)
    val saveRuleUseCase = SaveRuleUseCase(ruleRepository)
    val toggleRuleUseCase = ToggleRuleUseCase(ruleRepository)

    companion object {
        @Volatile
        private var instance: AppContainer? = null

        fun from(context: Context): AppContainer {
            return instance ?: synchronized(this) {
                instance ?: AppContainer(context).also { instance = it }
            }
        }
    }
}

