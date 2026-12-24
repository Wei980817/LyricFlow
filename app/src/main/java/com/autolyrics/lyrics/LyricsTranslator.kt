package com.autolyrics.lyrics

import com.autolyrics.model.LyricLine
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.languageid.LanguageIdentification
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

data class TranslationResult(
    val translatedLines: List<String>,
    val detectedLanguage: String
)

object LyricsTranslator {
    suspend fun translateLines(lines: List<LyricLine>): TranslationResult? {
        val sample = lines.asSequence().map { it.text }.filter { it.isNotBlank() && it != "♪" }
            .take(8).joinToString("\n")
        if (sample.isBlank()) return null
        val language = detectLanguage(sample) ?: return null
        if (language == "zh" || language == "zh-CN" || language == "zh-TW" || language == "und") {
            return TranslationResult(lines.map { it.text }, language)
        }
        val source = TranslateLanguage.fromLanguageTag(language) ?: return null
        val target = TranslateLanguage.CHINESE
        val translator = Translation.getClient(
            TranslatorOptions.Builder().setSourceLanguage(source).setTargetLanguage(target).build()
        )
        return try {
            val ready = suspendCoroutine<Boolean> { c ->
                translator.downloadModelIfNeeded(DownloadConditions.Builder().build())
                    .addOnSuccessListener { c.resume(true) }
                    .addOnFailureListener { c.resume(false) }
            }
            if (!ready) return null
            val translated = lines.map { line ->
                val value = line.text.trim()
                if (value.isBlank() || value == "♪") value else suspendCoroutine<String> { c ->
                    translator.translate(value).addOnSuccessListener { c.resume(it) }
                        .addOnFailureListener { c.resume(value) }
                }
            }
            TranslationResult(translated, language)
        } finally {
            translator.close()
        }
    }

    private suspend fun detectLanguage(text: String): String? {
        val detector = LanguageIdentification.getClient()
        return try {
            suspendCoroutine { c ->
                detector.identifyLanguage(text).addOnSuccessListener { c.resume(it) }
                    .addOnFailureListener { c.resume(null) }
            }
        } finally { detector.close() }
    }
}
