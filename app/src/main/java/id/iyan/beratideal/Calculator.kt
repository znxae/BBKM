package id.iyan.beratideal

import kotlin.math.max

/** Rumus-rumus perhitungan. Semua hasil hanyalah perkiraan umum. */
object Calculator {

    data class Category(val name: String, val color: Int)

    fun bmi(weightKg: Double, heightCm: Double): Double {
        val m = heightCm / 100.0
        return weightKg / (m * m)
    }

    /** Kategori BMI dewasa menurut Kemenkes RI. */
    fun category(bmi: Double): Category = when {
        bmi < 17.0 -> Category("Kurus (kekurangan berat tingkat berat)", 0xFFC62828.toInt())
        bmi < 18.5 -> Category("Kurus (kekurangan berat tingkat ringan)", 0xFFEF6C00.toInt())
        bmi <= 25.0 -> Category("Normal", 0xFF2E7D32.toInt())
        bmi <= 27.0 -> Category("Gemuk (kelebihan berat tingkat ringan)", 0xFFEF6C00.toInt())
        else -> Category("Gemuk (kelebihan berat tingkat berat)", 0xFFC62828.toInt())
    }

    /** Rumus Broca yang disesuaikan (umum dipakai di Indonesia). */
    fun broca(heightCm: Double, male: Boolean): Double {
        val base = heightCm - 100.0
        return if (male) base * 0.90 else base * 0.85
    }

    /** Rumus Devine. */
    fun devine(heightCm: Double, male: Boolean): Double {
        val inchesOver5ft = max(0.0, heightCm / 2.54 - 60.0)
        return (if (male) 50.0 else 45.5) + 2.3 * inchesOver5ft
    }

    /** Rentang berat untuk BMI normal (18,5 sampai 25,0). */
    fun normalRange(heightCm: Double): Pair<Double, Double> {
        val m = heightCm / 100.0
        return Pair(18.5 * m * m, 25.0 * m * m)
    }
}
