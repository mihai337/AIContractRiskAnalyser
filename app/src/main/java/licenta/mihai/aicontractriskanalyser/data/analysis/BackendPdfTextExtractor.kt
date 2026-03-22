package licenta.mihai.aicontractriskanalyser.data.analysis

import android.content.ContentResolver
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import licenta.mihai.aicontractriskanalyser.data.remote.BackendApi
import licenta.mihai.aicontractriskanalyser.data.remote.ExtractTextRequestDto
import licenta.mihai.aicontractriskanalyser.domain.repository.AuthRepository
import licenta.mihai.aicontractriskanalyser.domain.service.PdfTextExtractor

class BackendPdfTextExtractor(
    private val contentResolver: ContentResolver,
    private val backendApi: BackendApi,
    private val authRepository: AuthRepository,
    private val fallbackExtractor: PdfTextExtractor,
) : PdfTextExtractor {

    override suspend fun extractText(uri: String): String {
        if (authRepository.getIdToken(forceRefresh = false).isNullOrBlank()) {
            return fallbackExtractor.extractText(uri)
        }

        return runCatching {
            val parsedUri = Uri.parse(uri)
            val bytes = withContext(Dispatchers.IO) {
                contentResolver.openInputStream(parsedUri)?.use { input -> input.readBytes() }
            } ?: error("Unable to read PDF bytes from URI: $uri")

            val fileName = parsedUri.lastPathSegment ?: "contract.pdf"
            val request = ExtractTextRequestDto(
                fileName = fileName,
                base64Content = Base64.encodeToString(bytes, Base64.NO_WRAP),
            )
            backendApi.extractText(request).text
        }.getOrElse {
            fallbackExtractor.extractText(uri)
        }
    }
}

