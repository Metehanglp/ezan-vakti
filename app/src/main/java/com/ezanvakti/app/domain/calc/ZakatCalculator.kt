package com.ezanvakti.app.domain.calc

data class ZakatInput(
    val goldGrams: Double = 0.0,
    val goldPricePerGramTry: Double = 3100.0,
    val silverGrams: Double = 0.0,
    val silverPricePerGramTry: Double = 38.0,
    val cashTry: Double = 0.0,
    val foreignCurrencyTry: Double = 0.0,
    val tradeGoodsTry: Double = 0.0,
    val receivablesTry: Double = 0.0,
    val debtsTry: Double = 0.0,
    val useGoldNisab: Boolean = true
)

data class ZakatResult(
    val totalAssetsTry: Double,
    val netZakatableTry: Double,
    val nisabThresholdTry: Double,
    val isEligible: Boolean,
    val zakatAmountTry: Double,
    val goldValueTry: Double,
    val silverValueTry: Double
)

object ZakatCalculator {
    private const val GOLD_NISAB_GRAMS = 80.18 // Diyanet 80.18 gr altın ölçütü
    private const val SILVER_NISAB_GRAMS = 561.2 // 561.2 gr gümüş
    private const val ZAKAT_RATE = 0.025 // %2.5 (1/40)

    fun calculate(input: ZakatInput): ZakatResult {
        val goldVal = (input.goldGrams * input.goldPricePerGramTry).coerceAtLeast(0.0)
        val silverVal = (input.silverGrams * input.silverPricePerGramTry).coerceAtLeast(0.0)
        val totalAssets = goldVal + silverVal +
            input.cashTry.coerceAtLeast(0.0) +
            input.foreignCurrencyTry.coerceAtLeast(0.0) +
            input.tradeGoodsTry.coerceAtLeast(0.0) +
            input.receivablesTry.coerceAtLeast(0.0)

        val net = (totalAssets - input.debtsTry.coerceAtLeast(0.0)).coerceAtLeast(0.0)
        val nisab = if (input.useGoldNisab) {
            GOLD_NISAB_GRAMS * input.goldPricePerGramTry
        } else {
            SILVER_NISAB_GRAMS * input.silverPricePerGramTry
        }

        val eligible = net >= nisab && nisab > 0
        val zakat = if (eligible) net * ZAKAT_RATE else 0.0

        return ZakatResult(
            totalAssetsTry = totalAssets,
            netZakatableTry = net,
            nisabThresholdTry = nisab,
            isEligible = eligible,
            zakatAmountTry = zakat,
            goldValueTry = goldVal,
            silverValueTry = silverVal
        )
    }
}
