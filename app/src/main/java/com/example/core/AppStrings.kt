package com.example.core

object AppStrings {
    fun text(lang: AppLanguage, hi: String, en: String): String =
        if (lang == AppLanguage.HINDI) hi else en

    fun appName() = "M7 Sketch"

    fun tagline(lang: AppLanguage) = text(
        lang,
        "Draw Anything, Step by Step • कुछ भी बनाएं, कदम दर कदम",
        "Draw Anything, Step by Step"
    )

    fun navHome(lang: AppLanguage) = text(lang, "होम", "Home")
    fun navExplore(lang: AppLanguage) = text(lang, "खोजें", "Explore")
    fun navDraw(lang: AppLanguage) = text(lang, "बनाएं", "Draw")
    fun navMyDrawings(lang: AppLanguage) = text(lang, "मेरे चित्र", "My Drawings")
    fun navProfile(lang: AppLanguage) = text(lang, "प्रोफ़ाइल", "Profile")

    fun difficultyLabel(lang: AppLanguage, difficulty: String): String = when (difficulty.lowercase()) {
        "beginner" -> text(lang, "शुरुआती (Beginner)", "Beginner")
        "intermediate" -> text(lang, "मध्यम (Intermediate)", "Intermediate")
        "advanced" -> text(lang, "उन्नत (Advanced)", "Advanced")
        else -> difficulty
    }

    fun categoryLabel(lang: AppLanguage, category: String): String = when (category) {
        "All" -> text(lang, "सभी", "All")
        "Indian Cricket" -> text(lang, "भारतीय क्रिकेट", "Indian Cricket")
        "Football" -> text(lang, "फ़ुटबॉल", "Football")
        "Bollywood" -> text(lang, "बॉलीवुड", "Bollywood")
        "Anime & Cartoon" -> text(lang, "एनीमे व कार्टून", "Anime & Cartoon")
        "Animals" -> text(lang, "जानवर", "Animals")
        "Nature" -> text(lang, "प्रकृति", "Nature")
        "Objects" -> text(lang, "वस्तुएं", "Objects")
        "AI Custom" -> text(lang, "AI कस्टम", "AI Custom")
        else -> category
    }
}
