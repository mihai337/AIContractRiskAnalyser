package licenta.mihai.aicontractriskanalyser.data.analysis

import android.content.ContentResolver
import licenta.mihai.aicontractriskanalyser.domain.repository.AuthRepository
import licenta.mihai.aicontractriskanalyser.domain.service.PdfTextExtractor

class BackendPdfTextExtractor(
    private val contentResolver: ContentResolver,
    private val authRepository: AuthRepository,
    private val fallbackExtractor: PdfTextExtractor,
) : PdfTextExtractor {

    override suspend fun extractText(uri: String): String {
        // Legacy adapter kept for compatibility; extraction is now backend-owned after upload.
        return fallbackExtractor.extractText(uri)
    }
}

