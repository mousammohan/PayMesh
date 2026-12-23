package com.mousammohan.paymesh.domain

data class Money(val paise: Long) {
    init { require(paise >= 0) { "Amount cannot be negative" } }
    val rupees: Long get() = paise / 100
    val remainderPaise: Long get() = paise % 100
    val isWholeRupees: Boolean get() = remainderPaise == 0L

    /** Indian grouping: ₹1,00,000.50 */
    fun display(): String {
        val grouped = indianGroup(rupees)
        return if (isWholeRupees) "₹$grouped"
        else "₹$grouped.${remainderPaise.toString().padStart(2, '0')}"
    }
    companion object {
        fun ofRupees(rupees: Long): Money = Money(Math.multiplyExact(rupees, 100L))
        fun parse(text: String): Money? {
            val input = text.trim().removePrefix("₹").trim()
            if (input.length > 32 || (',' in input && !input.matches(
                    Regex("""[0-9]{1,3}(?:,[0-9]{2})*,[0-9]{3}(?:[.][0-9]{1,2})?""")))) return null
            val cleaned = input.replace(",", "")
            val match = Regex("""^(\d+)(?:\.(\d{1,2}))?$""").matchEntire(cleaned) ?: return null
            val whole = match.groupValues[1].toLongOrNull() ?: return null
            if (whole > 10_000_000L) return null
            val fraction = match.groupValues[2].padEnd(2, '0').toLongOrNull() ?: 0L
            return Money(whole * 100 + fraction)
        }
        fun indianGroup(value: Long): String {
            val s = value.toString()
            if (s.length <= 3) return s
            val tail = s.takeLast(3)
            var head = s.dropLast(3)
            val parts = mutableListOf<String>()
            while (head.length > 2) { parts.add(0, head.takeLast(2)); head = head.dropLast(2) }
            if (head.isNotEmpty()) parts.add(0, head)
            return (parts + tail).joinToString(",")
        }
    }
}
