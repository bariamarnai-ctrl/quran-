package com.example.academy.data

/**
 * Schema and strict offset/license validator for verified per-ayah Tajweed color annotations.
 *
 * Religious Accuracy Rule:
 * - Color-coded Tajweed overlays may ONLY be rendered from a verified, licensed dataset
 *   whose source, license, Riwayah, version, and character offsets pass validation.
 * - Never guess rule boundaries with regex or heuristics.
 */
data class TajweedAnnotationSpan(
    val startOffset: Int,
    val endOffsetExclusive: Int,
    val ruleId: String
)

data class AyahTajweedRecord(
    val surahNumber: Int,
    val ayahNumber: Int,
    val spans: List<TajweedAnnotationSpan>
)

data class TajweedDatasetManifest(
    val datasetId: String,
    val riwayah: String,
    val source: String,
    val license: String,
    val version: String,
    val sha256: String,
    val coveredAyahCount: Int,
    val verifiedBy: String? = null
)

data class DatasetValidationResult(
    val isValid: Boolean,
    val errors: List<String> = emptyList()
)

data class VerificationAvailabilityStatus(
    val isAvailable: Boolean,
    val coveredCount: Int,
    val totalTargetCount: Int,
    val summaryBn: String,
    val summaryEn: String
)

object TajweedAnnotationValidator {

    val ALLOWED_RULE_IDS: Set<String> = AcademyCurriculumData.tajweedColorLegend.map { it.id }.toSet()

    /**
     * Current honest runtime availability of per-ayah Tajweed color overlays.
     * No verified licensed per-ayah annotation file is bundled yet.
     */
    val currentOverlayStatus = VerificationAvailabilityStatus(
        isAvailable = false,
        coveredCount = 0,
        totalTargetCount = 6236,
        summaryBn = "যাচাইকৃত প্রতি-আয়াত তাজবীদ অ্যানোটেশন ডেটাসেট এখনো যুক্ত হয়নি (০ / ৬,২৩৬ আয়াত)।",
        summaryEn = "No verified, licensed per-ayah Tajweed annotation dataset is bundled yet (0 / 6,236 ayahs)."
    )

    /**
     * Current honest runtime availability of teacher-recorded pronunciation audio.
     */
    val currentTeacherAudioStatus = VerificationAvailabilityStatus(
        isAvailable = false,
        coveredCount = 0,
        totalTargetCount = ArabicLettersData.allLetters.size + AcademyCurriculumData.lessons.size,
        summaryBn = "লাইসেন্সপ্রাপ্ত শিক্ষকের উচ্চারণ অডিও এখনো যাচাই করা হয়নি (Audio pending verification)।",
        summaryEn = "Audio pending verification — no licensed teacher recordings bundled yet."
    )

    fun validateManifest(manifest: TajweedDatasetManifest): DatasetValidationResult {
        val errors = mutableListOf<String>()
        if (manifest.datasetId.isBlank()) errors.add("datasetId must not be blank")
        if (!manifest.riwayah.contains("Hafs", ignoreCase = true)) {
            errors.add("Expected Hafs 'an 'Asim Riwayah for consistency with bundled Tanzil text")
        }
        if (manifest.source.isBlank()) errors.add("source attribution is required")
        if (manifest.license.isBlank()) errors.add("license metadata is required")
        if (manifest.version.isBlank()) errors.add("version metadata is required")
        if (manifest.sha256.length != 64 || !manifest.sha256.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }) {
            errors.add("sha256 must be a valid 64-character hex digest")
        }
        if (manifest.coveredAyahCount !in 1..6236) {
            errors.add("coveredAyahCount must be between 1 and 6236")
        }
        return DatasetValidationResult(isValid = errors.isEmpty(), errors = errors)
    }

    fun validateAyahSpans(
        ayahText: String,
        record: AyahTajweedRecord,
        allowedRuleIds: Set<String> = ALLOWED_RULE_IDS
    ): DatasetValidationResult {
        val errors = mutableListOf<String>()
        if (record.surahNumber !in 1..114) {
            errors.add("Invalid surahNumber: ${record.surahNumber}")
        }
        if (record.ayahNumber < 1) {
            errors.add("Invalid ayahNumber: ${record.ayahNumber}")
        }
        var lastEnd = 0
        record.spans.sortedBy { it.startOffset }.forEachIndexed { idx, span ->
            if (span.startOffset < 0 || span.endOffsetExclusive > ayahText.length) {
                errors.add("Span[$idx] out of bounds [${span.startOffset}, ${span.endOffsetExclusive}) for len ${ayahText.length}")
            }
            if (span.endOffsetExclusive <= span.startOffset) {
                errors.add("Span[$idx] has invalid range [${span.startOffset}, ${span.endOffsetExclusive})")
            }
            if (span.startOffset < lastEnd) {
                errors.add("Span[$idx] overlaps previous span ending at $lastEnd")
            }
            if (span.ruleId !in allowedRuleIds) {
                errors.add("Span[$idx] references unknown ruleId '${span.ruleId}'")
            }
            lastEnd = maxOf(lastEnd, span.endOffsetExclusive)
        }
        return DatasetValidationResult(isValid = errors.isEmpty(), errors = errors)
    }
}
