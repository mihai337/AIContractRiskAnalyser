package licenta.mihai.aicontractriskanalyser.data.remote

import java.io.IOException

sealed class BackendApiException(
    message: String,
    cause: Throwable? = null,
) : IOException(message, cause) {
    data class Unauthorized(
        val endpoint: String,
        val backendCode: String? = null,
        val backendMessage: String? = null,
    ) : BackendApiException(backendMessage ?: "Unauthorized request to $endpoint")

    data class Validation(
        val endpoint: String,
        val backendCode: String? = null,
        val backendMessage: String? = null,
    ) : BackendApiException(backendMessage ?: "Validation error on $endpoint")

    data class RateLimited(
        val endpoint: String,
        val backendCode: String? = null,
        val backendMessage: String? = null,
    ) : BackendApiException(backendMessage ?: "Too many requests to $endpoint")

    data class Server(
        val endpoint: String,
        val statusCode: Int,
        val backendCode: String? = null,
        val backendMessage: String? = null,
    ) : BackendApiException(backendMessage ?: "Server error ($statusCode) on $endpoint")

    data class Client(
        val endpoint: String,
        val statusCode: Int,
        val backendCode: String? = null,
        val backendMessage: String? = null,
    ) : BackendApiException(backendMessage ?: "Client error ($statusCode) on $endpoint")

    data class Network(
        val endpoint: String,
        val original: IOException,
    ) : BackendApiException("Network error while calling $endpoint", original)

    data class Serialization(
        val endpoint: String,
        val original: Throwable,
    ) : BackendApiException("Invalid response format from $endpoint", original)
}

