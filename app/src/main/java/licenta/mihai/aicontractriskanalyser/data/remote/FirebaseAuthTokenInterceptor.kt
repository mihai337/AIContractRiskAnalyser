package licenta.mihai.aicontractriskanalyser.data.remote

import kotlinx.coroutines.runBlocking
import licenta.mihai.aicontractriskanalyser.domain.repository.AuthRepository
import okhttp3.Interceptor
import okhttp3.Response

class FirebaseAuthTokenInterceptor(
    private val authRepository: AuthRepository,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val initialToken = runBlocking {
            authRepository.getIdToken(forceRefresh = false)
                ?: authRepository.getIdToken(forceRefresh = true)
        }
        val initialRequest = original.newBuilder().apply {
            if (!initialToken.isNullOrBlank()) {
                header("Authorization", "Bearer $initialToken")
            }
        }.build()

        val initialResponse = chain.proceed(initialRequest)
        if (initialResponse.code != 401 && initialResponse.code != 403) {
            return initialResponse
        }

        initialResponse.close()
        val refreshedToken = runBlocking { authRepository.getIdToken(forceRefresh = true) }
        val retryRequest = original.newBuilder().apply {
            if (!refreshedToken.isNullOrBlank()) {
                header("Authorization", "Bearer $refreshedToken")
            }
        }.build()
        return chain.proceed(retryRequest)
    }
}
