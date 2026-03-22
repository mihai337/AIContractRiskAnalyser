package licenta.mihai.aicontractriskanalyser.domain.usecase

import kotlinx.coroutines.flow.Flow
import licenta.mihai.aicontractriskanalyser.domain.model.AuthState
import licenta.mihai.aicontractriskanalyser.domain.repository.AuthRepository

class ObserveAuthStateUseCase(
    private val authRepository: AuthRepository,
) {
    operator fun invoke(): Flow<AuthState> = authRepository.observeAuthState()
}

class SignInWithGoogleUseCase(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(idToken: String) {
        authRepository.signInWithGoogleIdToken(idToken)
    }
}

class SignOutUseCase(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke() {
        authRepository.signOut()
    }
}

