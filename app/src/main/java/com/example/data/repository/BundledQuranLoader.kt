package com.example.data.repository

import android.content.Context
import androidx.room.withTransaction
import com.example.data.integrity.QuranDatasetValidator
import com.example.data.integrity.ValidationResult
import com.example.data.local.db.AlQuranDatabase
import com.example.data.local.entity.DownloadEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONObject

data class BundledImportProgress(
    val isLoading: Boolean = false,
    val statusText: String = "",
    val progressFraction: Float = 0f,
    val errorMessage: String? = null
)

/**
 * Loads and cryptographically verifies (SHA-256) the bundled complete offline Quran datasets
 * into Room inside atomic transactions without touching user bookmarks, progress, or preferences.
 */
class BundledQuranLoader(
    private val context: Context,
    private val database: AlQuranDatabase
) {
    private val _progress = MutableStateFlow(BundledImportProgress())
    val progress: StateFlow<BundledImportProgress> = _progress.asStateFlow()

    suspend fun ensureBundledDatasetsLoaded(): Unit = withContext(Dispatchers.IO) {
        val quranDao = database.quranDao()
        val translationDao = database.translationDao()
        val mediaDao = database.mediaAndContentDao()

        val ayahCount = quranDao.getAyahCount()
        val bnCount = translationDao.countForLanguage("bn")
        val enCount = translationDao.countForLanguage("en")

        if (ayahCount == QuranDatasetValidator.EXPECTED_AYAH_COUNT &&
            bnCount == QuranDatasetValidator.EXPECTED_AYAH_COUNT &&
            enCount == QuranDatasetValidator.EXPECTED_AYAH_COUNT
        ) {
            return@withContext
        }

        try {
            _progress.value = BundledImportProgress(
                isLoading = true,
                statusText = "Verifying dataset manifest & checksums...",
                progressFraction = 0.08f
            )

            val manifestBytes = readAsset("quran/manifest.json")
            val manifest = JSONObject(manifestBytes.toString(Charsets.UTF_8))
            val datasets = manifest.getJSONArray("datasets")
            val expectedHashes = mutableMapOf<String, String>()
            val downloadMeta = mutableMapOf<String, JSONObject>()
            for (i in 0 until datasets.length()) {
                val item = datasets.getJSONObject(i)
                val fileName = item.getString("fileName")
                expectedHashes[fileName] = item.getString("sha256")
                downloadMeta[fileName] = item
            }

            // 1. Structure (30 Juz & 604 Mushaf Pages exact verified boundaries)
            if (ayahCount < QuranDatasetValidator.EXPECTED_AYAH_COUNT) {
                _progress.value = BundledImportProgress(
                    isLoading = true,
                    statusText = "Verifying 30 Juz & 604 Mushaf page boundaries...",
                    progressFraction = 0.18f
                )
                val structureBytes = readAsset("quran/quran_structure.json")
                val structure = QuranDatasetValidator.validateStructureJson(
                    structureBytes,
                    expectedHashes["quran_structure.json"]
                ) ?: throw IllegalStateException("Verified Juz/Page structure checksum check failed.")

                database.withTransaction {
                    quranDao.insertJuzList(structure.first)
                    quranDao.insertPages(structure.second)
                }
            }

            // 2. Complete Uthmani Quran Text (114 Surahs / 6,236 Ayahs)
            if (ayahCount != QuranDatasetValidator.EXPECTED_AYAH_COUNT) {
                _progress.value = BundledImportProgress(
                    isLoading = true,
                    statusText = "Validating 6,236 Uthmani Arabic ayahs (SHA-256)...",
                    progressFraction = 0.32f
                )
                val arBytes = readAsset("quran/quran_uthmani.json")
                val arResult = QuranDatasetValidator.validateQuranTextJson(
                    rawBytes = arBytes,
                    expectedSha256 = expectedHashes["quran_uthmani.json"],
                    requireFullDataset = true
                )
                when (arResult) {
                    is ValidationResult.Invalid -> throw IllegalStateException(arResult.reason)
                    is ValidationResult.Valid -> {
                        _progress.value = BundledImportProgress(
                            isLoading = true,
                            statusText = "Installing verified Uthmani Quran offline...",
                            progressFraction = 0.48f
                        )
                        val meta = downloadMeta["quran_uthmani.json"]
                        database.withTransaction {
                            quranDao.insertAyahs(arResult.items)
                            mediaDao.upsertDownload(
                                DownloadEntity(
                                    id = "quran:uthmani_full",
                                    contentType = "QURAN_TEXT",
                                    title = meta?.optString("title") ?: "Uthmani Arabic Quran Text (Complete)",
                                    status = "INSTALLED",
                                    progressPercent = 100,
                                    sizeBytes = arBytes.size.toLong(),
                                    sourceInfo = "${arResult.source} · v${arResult.version} · ${arResult.downloadDate} · CC BY 3.0 · SHA-256 ${arResult.sha256.take(12)}…"
                                )
                            )
                            translationDao.updateLanguageStatus(
                                code = "ar",
                                installed = true,
                                translator = "Tanzil Uthmani Script (Hafs 'an 'Asim)",
                                source = arResult.source,
                                version = arResult.version
                            )
                        }
                    }
                }
            }

            // 3. Verified Bengali Translation (Maulana Muhiuddin Khan — 6,236 ayahs)
            if (bnCount != QuranDatasetValidator.EXPECTED_AYAH_COUNT) {
                importBundledTranslation(
                    fileName = "translation_bn.json",
                    expectedHash = expectedHashes["translation_bn.json"],
                    meta = downloadMeta["translation_bn.json"],
                    label = "Bengali (Muhiuddin Khan)",
                    fraction = 0.68f
                )
            }

            // 4. Verified English Translation (Saheeh International — 6,236 ayahs)
            if (enCount != QuranDatasetValidator.EXPECTED_AYAH_COUNT) {
                importBundledTranslation(
                    fileName = "translation_en.json",
                    expectedHash = expectedHashes["translation_en.json"],
                    meta = downloadMeta["translation_en.json"],
                    label = "English (Saheeh International)",
                    fraction = 0.86f
                )
            }

            _progress.value = BundledImportProgress(
                isLoading = false,
                statusText = "Complete verified Quran ready offline (6,236 ayahs).",
                progressFraction = 1f
            )
        } catch (e: Exception) {
            _progress.value = BundledImportProgress(
                isLoading = false,
                statusText = "Dataset verification failed",
                progressFraction = 0f,
                errorMessage = e.localizedMessage ?: "Failed to verify bundled Quran dataset."
            )
        }
    }

    private suspend fun importBundledTranslation(
        fileName: String,
        expectedHash: String?,
        meta: JSONObject?,
        label: String,
        fraction: Float
    ) {
        val translationDao = database.translationDao()
        val mediaDao = database.mediaAndContentDao()

        _progress.value = BundledImportProgress(
            isLoading = true,
            statusText = "Validating & installing $label...",
            progressFraction = fraction
        )
        val bytes = readAsset("quran/$fileName")
        val result = QuranDatasetValidator.validateTranslationJson(
            rawBytes = bytes,
            expectedSha256 = expectedHash,
            requireFullDataset = true
        )
        when (result) {
            is ValidationResult.Invalid -> throw IllegalStateException(result.reason)
            is ValidationResult.Valid -> {
                database.withTransaction {
                    translationDao.deleteTranslationsForLanguage(result.languageCode)
                    translationDao.insertTranslations(result.items)
                    translationDao.updateLanguageStatus(
                        code = result.languageCode,
                        installed = true,
                        translator = result.translator,
                        source = result.source,
                        version = result.version
                    )
                    mediaDao.upsertDownload(
                        DownloadEntity(
                            id = "translation:${result.languageCode}",
                            contentType = "TRANSLATION",
                            title = meta?.optString("title") ?: label,
                            status = "INSTALLED",
                            progressPercent = 100,
                            sizeBytes = bytes.size.toLong(),
                            sourceInfo = "${result.translator} · ${result.source} · v${result.version} · ${result.downloadDate} · SHA-256 ${result.sha256.take(12)}…"
                        )
                    )
                }
            }
        }
    }

    private fun readAsset(path: String): ByteArray {
        return context.assets.open(path).use { it.readBytes() }
    }
}
