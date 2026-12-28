package com.example.data.tajweed

data class TajweedSubRule(
    val id: String,
    val title: String,
    val groupLabel: String? = null,
    val shortDescription: String,
    val readingGuide: String,
    val exampleArabicTajweed: String,
    val exampleSurah: Int,
    val exampleAyah: Int,
    val highlightRule: TajweedRule? = null
)

data class TajweedChapter(
    val id: String,
    val chapterNumber: Int,
    val title: String,
    val summary: String,
    val subRules: List<TajweedSubRule>
)

object TajweedLessonsCatalog {
    val chapters: List<TajweedChapter> =
        tajweedChapters1To4 + tajweedChapters5To8
}
