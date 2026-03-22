package licenta.mihai.aicontractriskanalyser.core.error

import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.android.gms.common.api.ApiException
import licenta.mihai.aicontractriskanalyser.data.remote.BackendApiException

fun Throwable.toUserMessage(): String {
    return when (this) {
        is BackendApiException.Unauthorized -> "Your session expired. Please sign in again."
        is BackendApiException.Validation -> backendMessage ?: "Please review your input and try again."
        is BackendApiException.RateLimited -> "Too many requests. Please wait a moment and retry."
        is BackendApiException.Server -> "The service is temporarily unavailable. Please try again later."
        is BackendApiException.Client -> backendMessage ?: "Request failed. Please verify data and retry."
        is BackendApiException.Network -> "Network unavailable. Check your connection and try again."
        is BackendApiException.Serialization -> "Received an unexpected server response. Please try again."
        is FirebaseAuthInvalidCredentialsException -> "Invalid email or password."
        is FirebaseAuthInvalidUserException -> "No account found for this email."
        is FirebaseAuthUserCollisionException -> "An account with this email already exists."
        is ApiException -> "Google sign-in failed. Please try again."
        else -> message ?: "Something went wrong. Please try again."
    }
}

