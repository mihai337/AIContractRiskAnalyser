package licenta.mihai.aicontractriskanalyser.domain.model

data class AuthUser(
    val uid: String,
    val email: String?,
)

sealed interface AuthState {
    data object SignedOut : AuthState
    data class SignedIn(val user: AuthUser) : AuthState
}

