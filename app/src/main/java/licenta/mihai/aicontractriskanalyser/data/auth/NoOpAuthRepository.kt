package licenta.mihai.aicontractriskanalyser.data.auth

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import licenta.mihai.aicontractriskanalyser.domain.model.AuthState
import licenta.mihai.aicontractriskanalyser.domain.repository.AuthRepository

class NoOpAuthRepository : AuthRepository {
    private val authState = MutableStateFlow<AuthState>(AuthState.SignedOut)

    override fun observeAuthState(): Flow<AuthState> = authState

    override suspend fun signIn(email: String, password: String) {
        throw IllegalStateException("Firebase is not initialized. Add google-services.json to enable authentication.")
    }

    override suspend fun signUp(email: String, password: String) {
        throw IllegalStateException("Firebase is not initialized. Add google-services.json to enable authentication.")
    }

    override suspend fun signOut() {
        authState.value = AuthState.SignedOut
    }

    override suspend fun getIdToken(forceRefresh: Boolean): String? = null
}

