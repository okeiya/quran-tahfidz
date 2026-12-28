package com.example.data.tajweed

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle

enum class TajweedRule(
    val titleId: String,
    val shortLabel: String,
    val color: Color,
    val description: String
) {
    GHUNNAH(
        titleId = "Ghunnah",
        shortLabel = "Ghunnah",
        color = Color(0xFFD96512),
        description = "Dengung ditahan 2 harakat (Nun/Mim bertasydid)."
    ),
    IDGHAM(
        titleId = "Idgham",
        shortLabel = "Idgham",
        color = Color(0xFF0E8A64),
        description = "Meleburkan huruf sukun/tanwin ke huruf berikutnya."
    ),
    IDGHAM_NO_GHUNNAH(
        titleId = "Idgham Bilaghunnah",
        shortLabel = "Bilaghunnah",
        color = Color(0xFF2E7D32),
        description = "Melebur tanpa dengung (Lam & Ra)."
    ),
    IKHFA(
        titleId = "Ikhfa",
        shortLabel = "Ikhfa",
        color = Color(0xFF8E24AA),
        description = "Membaca samar disertai dengung."
    ),
    IQLAB(
        titleId = "Iqlab",
        shortLabel = "Iqlab",
        color = Color(0xFF0288D1),
        description = "Mengubah Nun sukun/tanwin menjadi bunyi Mim samar saat bertemu Ba."
    ),
    QALQALAH(
        titleId = "Qalqalah",
        shortLabel = "Qalqalah",
        color = Color(0xFFC62828),
        description = "Pantulan suara pada huruf ق ط ب ج د saat sukun."
    ),
    MAD_NORMAL(
        titleId = "Mad Thabi'i",
        shortLabel = "Mad 2",
        color = Color(0xFF2563EB),
        description = "Bacaan panjang dasar 2 harakat."
    ),
    MAD_LONG(
        titleId = "Mad Wajib / Jaiz / Lazim",
        shortLabel = "Mad 4–6",
        color = Color(0xFF1E3A8A),
        description = "Bacaan panjang lanjutan 4 sampai 6 harakat."
    ),
    SILENT(
        titleId = "Hamzah Wasl / Huruf Diam",
        shortLabel = "Diam",
        color = Color(0xFF8C9691),
        description = "Huruf tidak dilafalkan ketika disambung."
    )
}

object TajweedParser {

    private val coreLegendRules: List<TajweedRule> = listOf(
        TajweedRule.GHUNNAH,
        TajweedRule.IDGHAM,
        TajweedRule.IKHFA,
        TajweedRule.IQLAB,
        TajweedRule.QALQALAH,
        TajweedRule.MAD_LONG
    )

    val legendRules: List<TajweedRule> = coreLegendRules

    fun ruleForCode(code: Char): TajweedRule? = when (code) {
        'g' -> TajweedRule.GHUNNAH
        'a', 'w' -> TajweedRule.IDGHAM // idgham-with-ghunnah, idgham-shafawi
        'u', 'd', 'b' -> TajweedRule.IDGHAM_NO_GHUNNAH // idgham-no-ghunnah, mutajanisayn, mutaqaribayn
        'f', 'c' -> TajweedRule.IKHFA // ikhfa, ikhfa-shafawi
        'i' -> TajweedRule.IQLAB
        'q' -> TajweedRule.QALQALAH
        'n' -> TajweedRule.MAD_NORMAL
        'p', 'o', 'm' -> TajweedRule.MAD_LONG
        'h', 'l', 's' -> TajweedRule.SILENT
        else -> null
    }

    /**
     * Parses Al-Quran Cloud `quran-tajweed` bracket markup such as:
     *   [h:1[ٱ]للَّهِ [q:2[دْ] [g:3[نّ]
     * and returns a clean color-coded AnnotatedString with NO stray brackets.
     */
    fun parseToAnnotatedString(
        tajweedText: String,
        fallbackUthmani: String,
        defaultColor: Color,
        highlightOnlyRule: TajweedRule? = null
    ): AnnotatedString {
        if (tajweedText.isBlank()) {
            return AnnotatedString(fallbackUthmani)
        }

        return buildAnnotatedString {
            var i = 0
            val len = tajweedText.length
            while (i < len) {
                val ch = tajweedText[i]
                if (ch == '[' && i + 2 < len && tajweedText[i + 1].isLetter()) {
                    val code = tajweedText[i + 1]
                    var cursor = i + 2
                    // Skip optional :digits metadata e.g. ":12"
                    if (cursor < len && tajweedText[cursor] == ':') {
                        cursor++
                        while (cursor < len && tajweedText[cursor].isDigit()) {
                            cursor++
                        }
                    }
                    if (cursor < len && tajweedText[cursor] == '[') {
                        val contentStart = cursor + 1
                        val contentEnd = tajweedText.indexOf(']', startIndex = contentStart)
                        if (contentEnd != -1) {
                            val segment = tajweedText.substring(contentStart, contentEnd)
                            val rule = ruleForCode(code)
                            val applyColor = when {
                                rule == null -> defaultColor
                                highlightOnlyRule != null && rule != highlightOnlyRule &&
                                    !(highlightOnlyRule == TajweedRule.IDGHAM && rule == TajweedRule.IDGHAM_NO_GHUNNAH) &&
                                    !(highlightOnlyRule == TajweedRule.MAD_LONG && rule == TajweedRule.MAD_NORMAL) -> defaultColor
                                else -> rule.color
                            }
                            withStyle(SpanStyle(color = applyColor)) {
                                append(segment)
                            }
                            i = contentEnd + 1
                            continue
                        }
                    }
                }
                if (ch != '[' && ch != ']') {
                    append(ch)
                }
                i++
            }
        }
    }

    /**
     * Strips Al-Quran Cloud `quran-tajweed` markup cleanly when plain text is needed.
     */
    fun stripMarkup(tajweedText: String): String =
        parseToAnnotatedString(tajweedText, tajweedText, Color.Black).text
}
