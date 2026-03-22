package licenta.mihai.aicontractriskanalyser.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import licenta.mihai.aicontractriskanalyser.core.error.toUserMessage
import licenta.mihai.aicontractriskanalyser.domain.model.AuthState
import licenta.mihai.aicontractriskanalyser.domain.usecase.ObserveAuthStateUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.SignOutUseCase
import licenta.mihai.aicontractriskanalyser.domain.usecase.SignInWithGoogleUseCase

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
)

class AuthViewModel(
    observeAuthStateUseCase: ObserveAuthStateUseCase,
    private val signInWithGoogleUseCase: SignInWithGoogleUseCase,
    private val signOutUseCase: SignOutUseCase,
) : ViewModel() {

    val authState: StateFlow<AuthState> = observeAuthStateUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AuthState.SignedOut,
        )

    val isAuthenticated: StateFlow<Boolean> = observeAuthStateUseCase()
        .map { it is AuthState.SignedIn }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false,
        )

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun signInWithGoogleIdToken(idToken: String) {
        authAction { signInWithGoogleUseCase(idToken) }
    }

    fun signOut() {
        authAction { signOutUseCase() }
    }

    fun onAuthError(throwable: Throwable) {
        _uiState.update {
            it.copy(
                isLoading = false,
                errorMessage = throwable.toUserMessage(),
            )
        }
    }


    private fun authAction(action: suspend () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching { action() }
                .onFailure { throwable ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = throwable.toUserMessage(),
                        )
                    }
                }
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, errorMessage = null) }
                }
        }
    }
}

