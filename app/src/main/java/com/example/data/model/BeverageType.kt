package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.ColorCoffee
import com.example.ui.theme.ColorElectrolytes
import com.example.ui.theme.ColorJuice
import com.example.ui.theme.ColorProtein
import com.example.ui.theme.ColorTea
import com.example.ui.theme.ColorWater

enum class BeverageType(
    val displayName: String,
    val emoji: String,
    val hydrationRatio: Float, // 1.0 = 100% effective hydration
    val color: Color
) {
    WATER("Water", "💧", 1.0f, ColorWater),
    TEA("Herbal Tea", "🍵", 0.95f, ColorTea),
    COFFEE("Coffee", "☕", 0.85f, ColorCoffee),
    ELECTROLYTES("Electrolytes", "⚡", 1.0f, ColorElectrolytes),
    JUICE("Fresh Juice", "🧃", 0.80f, ColorJuice),
    PROTEIN_SHAKE("Protein Shake", "🥤", 0.75f, ColorProtein)
}
