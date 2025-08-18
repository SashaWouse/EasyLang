package com.alexaded.easylang.core.util

import com.alexaded.easylang.R as AppR

fun flagForCode(code: String): Int? = when (code.lowercase()) {
    "en" -> AppR.drawable.uk
    "fr" -> AppR.drawable.france
    "es" -> AppR.drawable.spain
    "de" -> AppR.drawable.germany
    "it" -> AppR.drawable.italy
    "uk" -> AppR.drawable.ukraine
    "ru" -> AppR.drawable.russia
    "zh" -> AppR.drawable.china
    "ja" -> AppR.drawable.japan
    else -> null
}

