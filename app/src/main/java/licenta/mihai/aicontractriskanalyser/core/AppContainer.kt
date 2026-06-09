package licenta.mihai.aicontractriskanalyser.core

import android.content.Context
import com.google.firebase.FirebaseApp
import kotlinx.serialization.json.Json
import licenta.mihai.aicontractriskanalyser.data.auth.FirebaseAuthRepository
import licenta.mihai.aicontractriskanalyser.data.auth.NoOpAuthRepository
import licenta.mihai.aicontractriskanalyser.data.remote.BackendConfig
import licenta.mihai.aicontractriskanalyser.data.remote.FirebaseAuthTokenInterceptor
import licenta.mihai.aicontractriskanalyser.data.remote.HttpBackendApi
import licenta.mihai.aicontractriskanalyser.data.repository.BackendContractRepository
import licenta.mihai.aicontractriskanalyser.data.repository.BackendRuleRepository
import licenta.mihai.aicontractriskanalyser.data.repository.InMemoryRuleRepository
import licenta.mihai.aicontractriskanalyser.domain.repository.AuthRepository
import licenta.mihai.aicontractriskanalyser.domain.repository.ContractRepository
import licenta.mihai.aicontractriskanalyser.domain.repository.RuleRepository
import licenta.mihai.aicontractriskanalyser.domain.usecase.AnalyzeContractUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.ObserveContractDetailsUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.ObserveContractsUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.ObserveRulesUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.ObserveAuthStateUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.RefreshContractsUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.SaveContractUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.SaveRuleUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.SignInWithGoogleUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.SignOutUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.ToggleRuleUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.UploadContractUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.DeleteContractUseCase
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


    private val localRuleRepository = InMemoryRuleRepository()

    private val contractRepository: ContractRepository = BackendContractRepository(
        backendApi = backendApi,
        authRepository = authRepository,
        contentResolver = appContext.contentResolver,
    )
    private val ruleRepository: RuleRepository = BackendRuleRepository(
        backendApi = backendApi,
        authRepository = authRepository,
        cacheRepository = localRuleRepository,
    )

    val uploadContractUseCase = UploadContractUseCase(contractRepository)
    val analyzeContractUseCase = AnalyzeContractUseCase(contractRepository)
    val deleteContractUseCase = DeleteContractUseCase(contractRepository)
    val saveContractUseCase = SaveContractUseCase(contractRepository)

    val observeAuthStateUseCase = ObserveAuthStateUseCase(authRepository)
    val signInWithGoogleUseCase = SignInWithGoogleUseCase(authRepository)
    val signOutUseCase = SignOutUseCase(authRepository)

    val observeContractsUseCase = ObserveContractsUseCase(contractRepository)
    val refreshContractsUseCase = RefreshContractsUseCase(contractRepository)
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
